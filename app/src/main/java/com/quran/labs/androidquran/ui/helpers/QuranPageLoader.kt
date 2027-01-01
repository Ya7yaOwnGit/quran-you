package com.quran.labs.androidquran.ui.helpers

import android.content.Context
import com.quran.data.di.ActivityScope
import com.quran.labs.androidquran.common.Response
import com.quran.labs.androidquran.util.QuranFileUtils
import com.quran.labs.androidquran.util.QuranScreenInfo
import com.quran.mobile.di.qualifier.ApplicationContext
import dev.zacsweers.metro.Inject
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.schedulers.Schedulers
import okhttp3.OkHttpClient
import timber.log.Timber

@ActivityScope
class QuranPageLoader @Inject internal constructor(
  @ApplicationContext private val appContext: Context,
  private val okHttpClient: OkHttpClient,
  private val imageWidth: String,
  private val quranScreenInfo: QuranScreenInfo,
  private val quranFileUtils: QuranFileUtils
) : QuranPageLoaderInterface {

  private fun loadImage(pageNumber: Int): Response {
    var response: Response? = null
    var ranOutOfMemory = false
    try {
      response = QuranDisplayHelper.getQuranPage(
        okHttpClient, appContext, imageWidth, pageNumber, quranFileUtils
      )
    } catch (oom: OutOfMemoryError) {
      // A large page decode should not terminate the entire reader. Try the
      // alternate tablet width when available, then surface a normal page error.
      Timber.w(oom, "out of memory loading page %d at width %s", pageNumber, imageWidth)
      ranOutOfMemory = true
    }

    if ((response == null || response.bitmap == null) &&
      response?.errorCode != Response.ERROR_SD_CARD_NOT_FOUND
    ) {
      if (quranScreenInfo.isDualPageMode) {
        Timber.w("tablet got bitmap null, trying alternate width...")

        val param = quranScreenInfo.widthParam.let { widthParam ->
          if (widthParam == imageWidth) {
            quranScreenInfo.tabletWidthParam
          } else {
            widthParam
          }
        }

        try {
          response = QuranDisplayHelper.getQuranPage(
            okHttpClient, appContext, param, pageNumber, quranFileUtils
          )
        } catch (oom: OutOfMemoryError) {
          Timber.w(oom, "out of memory loading page %d at alternate width %s", pageNumber, param)
          ranOutOfMemory = true
          response = null
        }

        if (response?.bitmap == null) {
          Timber.w("bitmap still null, giving up... [%d]", response?.errorCode ?: 0)
        }
      }
    }

    // getQuranPage normally returns a Response, but a bitmap allocation failure
    // can leave it null. Convert that case into the same recoverable UI error
    // used for other page-loading failures instead of force-unwrapping it.
    val result = response ?: Response(Response.ERROR_DOWNLOADING_ERROR)
    if (ranOutOfMemory && result.bitmap == null) {
      Timber.w("unable to decode page %d after memory fallback", pageNumber)
    }
    result.setPageData(pageNumber)
    return result
  }

  override fun loadPages(pages: Array<Int>): Observable<Response> {
    return Observable.fromArray(*pages)
        .flatMap { page: Int ->
          Observable.fromCallable { loadImage(page) }
        }
        .subscribeOn(Schedulers.io())
  }
}
