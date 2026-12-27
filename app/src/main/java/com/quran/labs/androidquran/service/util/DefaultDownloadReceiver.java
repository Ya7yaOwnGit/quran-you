package com.quran.labs.androidquran.service.util;

import android.view.LayoutInflater;
import android.widget.TextView;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;

import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.quran.labs.androidquran.R;
import com.quran.labs.androidquran.service.QuranDownloadService;

import java.lang.ref.WeakReference;
import java.text.DecimalFormat;

public class DefaultDownloadReceiver extends BroadcastReceiver {

  private final int mDownloadType;
  private SimpleDownloadListener mListener;
  private AlertDialog mProgressDialog;
  private TextView mProgressMessage;
  private LinearProgressIndicator mProgressIndicator;
  private final Context mContext;
  private boolean mDidReceiveBroadcast;
  private boolean mCanCancelDownload;

  private static class DownloadReceiverHandler extends Handler {
    private final WeakReference<DefaultDownloadReceiver> mReceiverRef;

    public DownloadReceiverHandler(DefaultDownloadReceiver receiver) {
      mReceiverRef = new WeakReference<>(receiver);
    }

    @Override
    public void handleMessage(Message msg) {
      final DefaultDownloadReceiver receiver = mReceiverRef.get();
      if (receiver == null || receiver.mListener == null) {
        return;
      }

      Intent intent = (Intent) msg.obj;
      String state = intent.getStringExtra(
          QuranDownloadNotifier.ProgressIntent.STATE);
      switch (state) {
        case QuranDownloadNotifier.ProgressIntent.STATE_SUCCESS:
          receiver.dismissDialog();
          receiver.mListener.handleDownloadSuccess();
          break;
        case QuranDownloadNotifier.ProgressIntent.STATE_ERROR: {
          int msgId = ServiceIntentHelper.
              getErrorResourceFromDownloadIntent(intent, true);
          receiver.dismissDialog();
          receiver.mListener.handleDownloadFailure(msgId);
          break;
        }
        case QuranDownloadNotifier.ProgressIntent.STATE_DOWNLOADING: {
          int progress = intent.getIntExtra(
              QuranDownloadNotifier.ProgressIntent.PROGRESS, -1);
          long downloadedSize = intent.getLongExtra(
              QuranDownloadNotifier.ProgressIntent.DOWNLOADED_SIZE, -1);
          long totalSize = intent.getLongExtra(
              QuranDownloadNotifier.ProgressIntent.TOTAL_SIZE, -1);
          int sura = intent.getIntExtra(QuranDownloadNotifier.ProgressIntent.SURA, -1);
          int ayah = intent.getIntExtra(QuranDownloadNotifier.ProgressIntent.AYAH, -1);
          if (receiver.mListener instanceof DownloadListener) {
            ((DownloadListener) receiver.mListener).updateDownloadProgress(progress,
                downloadedSize, totalSize);
          } else {
            receiver.updateDownloadProgress(progress, downloadedSize, totalSize, sura, ayah);
          }
          break;
        }
        case QuranDownloadNotifier.ProgressIntent.STATE_PROCESSING: {
          int progress = intent.getIntExtra(
              QuranDownloadNotifier.ProgressIntent.PROGRESS, -1);
          int processedFiles = intent.getIntExtra(
              QuranDownloadNotifier.ProgressIntent.PROCESSED_FILES, 0);
          int totalFiles = intent.getIntExtra(
              QuranDownloadNotifier.ProgressIntent.TOTAL_FILES, 0);
          if (receiver.mListener instanceof DownloadListener) {
            ((DownloadListener) receiver.mListener).updateProcessingProgress(progress,
                processedFiles, totalFiles);
          } else {
            receiver.updateProcessingProgress(progress, processedFiles, totalFiles);
          }
          break;
        }
        case QuranDownloadNotifier.ProgressIntent
            .STATE_ERROR_WILL_RETRY: {
          int msgId = ServiceIntentHelper.
              getErrorResourceFromDownloadIntent(intent, true);
          if (receiver.mListener instanceof DownloadListener) {
            ((DownloadListener) receiver.mListener)
                .handleDownloadTemporaryError(msgId);
          } else {
            receiver.handleNonFatalError(msgId);
          }
          break;
        }
      }
    }
  }

  private final Handler mHandler;

  public DefaultDownloadReceiver(Context context, int downloadType) {
    mContext = context;
    mDownloadType = downloadType;
    mHandler = new DownloadReceiverHandler(this);
  }

  public void setCanCancelDownload(boolean canCancel) {
    mCanCancelDownload = canCancel;
  }

  @Override
  public void onReceive(Context context, Intent intent) {
    if (intent == null) {
      return;
    }
    int type = intent.getIntExtra(
        QuranDownloadNotifier.ProgressIntent.DOWNLOAD_TYPE,
        QuranDownloadService.DOWNLOAD_TYPE_UNDEF);
    String state = intent.getStringExtra(
        QuranDownloadNotifier.ProgressIntent.STATE);

    if (mDownloadType != type || state == null) {
      return;
    }

    mDidReceiveBroadcast = true;
    Message msg = mHandler.obtainMessage();
    msg.obj = intent;

    // only care about the latest download progress
    mHandler.removeCallbacksAndMessages(null);

    // send the message at the front of the queue
    mHandler.sendMessageAtFrontOfQueue(msg);
  }

  private void dismissDialog() {
    if (mProgressDialog != null) {
      try {
        mProgressDialog.dismiss();
      } catch (Exception e) {
        // no op
      }
      mProgressDialog = null;
      mProgressMessage = null;
      mProgressIndicator = null;
    }
  }

  public boolean didReceiveBroadcast() {
    return mDidReceiveBroadcast;
  }

  private void makeAndShowProgressDialog() {
    makeProgressDialog();
    if (mProgressDialog != null) {
      mProgressDialog.show();
    }
  }

  private void makeProgressDialog() {
    if (mProgressDialog == null) {
      android.view.View content = LayoutInflater.from(mContext)
          .inflate(R.layout.dialog_download_progress_m3, null);
      mProgressMessage = content.findViewById(R.id.download_progress_message);
      mProgressIndicator = content.findViewById(R.id.download_progress_indicator);
      mProgressMessage.setText(R.string.downloading_message);

      MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(mContext)
          .setTitle(com.quran.mobile.common.download.R.string.downloading)
          .setView(content)
          .setCancelable(mCanCancelDownload);

      if (mCanCancelDownload) {
        builder.setNegativeButton(
            com.quran.mobile.common.ui.core.R.string.cancel,
            (dialog, which) -> cancelDownload());
      }

      mProgressDialog = builder.create();
      mProgressDialog.setCanceledOnTouchOutside(false);
      mProgressDialog.setOnCancelListener(dialog -> {
        if (mCanCancelDownload) {
          cancelDownload();
        }
      });
    }
  }

  private void cancelDownload() {
    Intent i = new Intent(mContext, QuranDownloadService.class);
    i.setAction(QuranDownloadService.ACTION_CANCEL_DOWNLOADS);
    mContext.startService(i);
  }

  private void updateDownloadProgress(int progress,
      long downloadedSize, long totalSize, int currentSura, int currentAyah) {
    if (mProgressDialog == null) {
      makeAndShowProgressDialog();
    }
    if (mProgressDialog != null) {
      if (!mProgressDialog.isShowing()) {
        mProgressDialog.show();
      }
      if (progress == -1) {
        mProgressIndicator.setIndeterminate(true);
        mProgressMessage.setText(
            com.quran.mobile.common.download.R.string.downloading);
        return;
      }

      mProgressIndicator.setIndeterminate(false);
      mProgressIndicator.setProgressCompat(progress, true);

      DecimalFormat df = new DecimalFormat("###.00");
      int mb = 1024 * 1024;
      String downloaded = mContext.getString(R.string.prefs_megabytes_str,
          df.format((1.0 * downloadedSize / mb)));
      String total = mContext.getString(R.string.prefs_megabytes_str,
          df.format((1.0 * totalSize / mb)));

      String message;
      if (currentSura < 1) {
        message = String.format(
            mContext.getString(com.quran.mobile.feature.downloadmanager.R.string.download_progress),
            downloaded, total);
      } else if (currentAyah <= 0) {
        message = String.format(
            mContext.getString(com.quran.mobile.feature.downloadmanager.R.string.download_sura_progress),
            downloaded, total, currentSura);
      } else {
        message = String.format(mContext.getString(com.quran.mobile.feature.downloadmanager.R.string.download_sura_ayah_progress),
            currentSura, currentAyah);
      }
      mProgressMessage.setText(message);
    }
  }

  private void updateProcessingProgress(int progress,
      int processedFiles, int totalFiles) {
    if (mProgressDialog == null) {
      makeAndShowProgressDialog();
    }
    if (mProgressDialog != null) {
      if (!mProgressDialog.isShowing()) {
        mProgressDialog.show();
      }
      if (progress == -1) {
        mProgressIndicator.setIndeterminate(true);
        mProgressMessage.setText(R.string.extracting_title);
        return;
      }

      mProgressIndicator.setIndeterminate(false);
      mProgressIndicator.setProgressCompat(progress, true);

      String message = String.format(
          mContext.getString(R.string.process_progress),
          processedFiles, totalFiles);
      mProgressMessage.setText(message);
    }
  }

  private void handleNonFatalError(int msgId) {
    if (mProgressDialog == null) {
      makeAndShowProgressDialog();
    }
    if (mProgressDialog != null) {
      if (!mProgressDialog.isShowing()) {
        mProgressDialog.show();
      }
      mProgressMessage.setText(msgId);
    }
  }

  public void setListener(SimpleDownloadListener listener) {
    mListener = listener;
    if (mListener == null && mProgressDialog != null) {
      mProgressDialog.dismiss();
      mProgressDialog = null;
      mProgressMessage = null;
      mProgressIndicator = null;
    } else if (mListener != null) {
      makeProgressDialog();
    }
  }

  public interface SimpleDownloadListener {

    void handleDownloadSuccess();

    void handleDownloadFailure(int errId);
  }

  public interface DownloadListener extends SimpleDownloadListener {

    void updateDownloadProgress(int progress,
        long downloadedSize, long totalSize);

    void updateProcessingProgress(int progress,
        int processFiles, int totalFiles);

    void handleDownloadTemporaryError(int errorId);
  }
}
