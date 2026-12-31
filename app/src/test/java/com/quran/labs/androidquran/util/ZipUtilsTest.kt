package com.quran.labs.androidquran.util

import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.File

class ZipUtilsTest {

  companion object {
    private const val TEST_MAX_UNZIPPED_SIZE = 5 * 1024 * 1024 // 5 mb
    private const val DEFAULT_MAX_UNZIPPED_SIZE = 0x1f400000 // 500MB
    private const val CLI_ROOT_DIRECTORY = "src/test/resources"
  }

  private lateinit var destinationDirectory: File
  private val listener =
    ZipUtils.ZipListener { _: Any?, _: Int, _: Int -> }

  @Before
  fun setup() {
    destinationDirectory = File(CLI_ROOT_DIRECTORY, "tmp")
    destinationDirectory.mkdir()
  }

  @After
  fun cleanup() {
    ZipUtils.MAX_UNZIPPED_SIZE = DEFAULT_MAX_UNZIPPED_SIZE
    removeDirectory(destinationDirectory)
  }

  private fun removeDirectory(file: File) {
    if (file.isDirectory) {
      file.listFiles()?.let { files ->
        for (directoryFile in files) {
          removeDirectory(directoryFile)
        }
      }
    }
    require(file.delete()) { "failed to delete: $file" }
  }

  @Test
  fun testFileWithSmallMaxUnzipSize() {
    // The extractor reports rejected archives with false instead of leaking an exception.
    ZipUtils.MAX_UNZIPPED_SIZE = TEST_MAX_UNZIPPED_SIZE
    val success = ZipUtils.unzipFile(
      File(CLI_ROOT_DIRECTORY, "zip_file_100mb.zip"),
      destinationDirectory,
      null,
      listener
    )

    assertThat(success).isFalse()
  }

  @Test
  fun testNormalFile() {
    val success = ZipUtils.unzipFile(
      File(CLI_ROOT_DIRECTORY, "zip_file_100mb.zip"),
      destinationDirectory,
      null,
      listener
    )

    assertThat(success).isTrue()
  }

  @Test
  fun testZipFileWritesOutside() {
    val success = ZipUtils.unzipFile(
      File(CLI_ROOT_DIRECTORY, "zip_file_writes_outside.zip"),
      destinationDirectory,
      null,
      listener
    )

    assertThat(success).isFalse()
  }
}
