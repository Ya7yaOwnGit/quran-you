package com.quran.labs.androidquran.util;

import androidx.annotation.VisibleForTesting;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import timber.log.Timber;

public class ZipUtils {

  private static final int BUFFER_SIZE = 512;
  private static final int MAX_FILES = 12000;

  @VisibleForTesting
  static int MAX_UNZIPPED_SIZE = 0x1f400000; // 500MB

  /**
   * Unzip a file while rejecting unsafe paths and archives that exceed extraction limits.
   */
  public static <T> boolean unzipFile(
      File zipFile, File destDirectory, T item, ZipListener<T> listener) {
    try {
      Timber.d("unzipping %s, size: %d", zipFile, zipFile.length());

      if (!destDirectory.exists() && !destDirectory.mkdirs()) {
        throw new IOException("Unable to create extraction directory");
      }

      String canonicalDirectory = destDirectory.getCanonicalPath();
      String canonicalPrefix = canonicalDirectory.endsWith(File.separator)
          ? canonicalDirectory : canonicalDirectory + File.separator;

      try (ZipFile zip = new ZipFile(zipFile, ZipFile.OPEN_READ)) {
        int numberOfFiles = zip.size();
        Enumeration<? extends ZipEntry> entries = zip.entries();
        long totalBytes = 0;
        int processedFiles = 0;

        while (entries.hasMoreElements()) {
          ZipEntry entry = entries.nextElement();
          processedFiles++;
          if (processedFiles > MAX_FILES) {
            throw new IllegalStateException("Archive contains too many entries");
          }

          File output = new File(destDirectory, entry.getName());
          String canonicalOutput = output.getCanonicalPath();
          if (!canonicalOutput.startsWith(canonicalPrefix)) {
            throw new IllegalStateException("Archive entry escapes extraction directory");
          }

          if (entry.isDirectory()) {
            if (!output.exists() && !output.mkdirs()) {
              throw new IOException("Unable to create extraction directory: " + output);
            }
          } else {
            File parent = output.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
              throw new IOException("Unable to create extraction directory: " + parent);
            }

            try (InputStream input = zip.getInputStream(entry);
                 FileOutputStream outputStream = new FileOutputStream(output)) {
              byte[] buffer = new byte[BUFFER_SIZE];
              int size;
              while ((size = input.read(buffer)) != -1) {
                if (size == 0) {
                  continue;
                }
                if (size > MAX_UNZIPPED_SIZE - totalBytes) {
                  throw new IllegalStateException("Archive exceeds extraction size limit");
                }
                outputStream.write(buffer, 0, size);
                totalBytes += size;
              }
            }
          }

          if (listener != null) {
            listener.onProcessingProgress(item, processedFiles, numberOfFiles);
          }
        }
      }

      return true;
    } catch (IOException | IllegalStateException | SecurityException exception) {
      Timber.e(exception, "Error unzipping file");
      return false;
    }
  }

  public interface ZipListener<T> {
    void onProcessingProgress(T obj, int processed, int total);
  }
}
