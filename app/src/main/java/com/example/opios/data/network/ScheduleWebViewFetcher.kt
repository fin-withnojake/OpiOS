package com.example.opios.data.network

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.TimeUnit

@SuppressLint("SetJavaScriptEnabled")
class ScheduleWebViewFetcher(private val context: Context) {

    companion object {
        private const val TAG = "WebViewFetcher"
        private const val TIMEOUT_MS = 60000L // увеличен таймаут
        private const val RENDER_DELAY_MS = 2000L // начальная задержка после onPageFinished
    }

    suspend fun fetchHtml(url: String): String = withContext(Dispatchers.Main) {
        Log.d(TAG, "Loading URL via WebView: $url")

        val deferred = CompletableDeferred<String>()
        var webView: WebView? = null

        try {
            webView = WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.builtInZoomControls = false
                settings.displayZoomControls = false
                settings.setSupportZoom(false)
                android.webkit.CookieManager.getInstance().setAcceptCookie(true)
                android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            }

            webView.webViewClient = object : WebViewClient() {
                private var checkCount = 0

                override fun onPageFinished(view: WebView?, url: String?) {
                    Log.d(TAG, "onPageFinished: $url")
                    view?.evaluateJavascript("document.title") { title ->
                        Log.d(TAG, "Page title: $title")
                        if (title.contains("Проверяем, что вы не бот!")) {
                            Log.d(TAG, "Still on bot check page, waiting...")
                            Handler(Looper.getMainLooper()).postDelayed({
                                checkIfPageIsReady(view, deferred)
                            }, 2000)
                        } else {
                            Log.d(TAG, "Page loaded, waiting for schedule element...")
                            // Начинаем проверку наличия элемента расписания
                            checkForScheduleElement(view, deferred)
                        }
                    }
                }

                private fun checkIfPageIsReady(view: WebView?, deferred: CompletableDeferred<String>) {
                    checkCount++
                    if (checkCount > 15) {
                        Log.e(TAG, "Timeout waiting for page to pass bot check")
                        deferred.completeExceptionally(IOException("Timeout waiting for bot check"))
                        return
                    }
                    view?.evaluateJavascript("document.title") { title ->
                        if (title.contains("Проверяем, что вы не бот!")) {
                            Handler(Looper.getMainLooper()).postDelayed({
                                checkIfPageIsReady(view, deferred)
                            }, 2000)
                        } else {
                            Log.d(TAG, "Bot check passed, waiting for schedule element...")
                            checkForScheduleElement(view, deferred)
                        }
                    }
                }

                private fun checkForScheduleElement(view: WebView?, deferred: CompletableDeferred<String>, attempts: Int = 0) {
                    if (attempts > 30) { // максимум 30 секунд (по 1 секунде)
                        Log.w(TAG, "Timeout waiting for schedule element, taking HTML anyway")
                        getHtmlFromWebView(view, deferred)
                        return
                    }
                    view?.evaluateJavascript("document.querySelector('.panel-schedule') !== null") { result ->
                        // result может быть "true" или "false" (строка)
                        val exists = result.trim() == "true"
                        if (exists) {
                            Log.d(TAG, "Schedule panel found!")
                            // Даём небольшую задержку для полной отрисовки
                            Handler(Looper.getMainLooper()).postDelayed({
                                getHtmlFromWebView(view, deferred)
                            }, 1000)
                        } else {
                            Log.d(TAG, "Schedule panel not found yet, waiting...")
                            Handler(Looper.getMainLooper()).postDelayed({
                                checkForScheduleElement(view, deferred, attempts + 1)
                            }, 1000)
                        }
                    }
                }

                private fun getHtmlFromWebView(view: WebView?, deferred: CompletableDeferred<String>) {
                    view?.evaluateJavascript("document.documentElement.outerHTML") { result ->
                        try {
                            // result - это JSON-строка, может быть с кавычками
                            val html = result.trim('"')
                            // Также нужно заменить экранированные символы? Пока оставляем как есть.
                            Log.d(TAG, "Received HTML, length: ${html.length}")
                            // Сохраняем для отладки
                            val file = java.io.File(context.filesDir, "debug_schedule.html")
                            file.writeText(html)
                            Log.d(TAG, "Saved HTML to ${file.absolutePath}")

                            if (html.isNotEmpty()) {
                                deferred.complete(html)
                            } else {
                                deferred.completeExceptionally(IOException("Empty HTML from WebView"))
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to get HTML from WebView", e)
                            deferred.completeExceptionally(e)
                        }
                    }
                }
            }

            webView.loadUrl(url)

            withContext(Dispatchers.IO) {
                val timeout = System.currentTimeMillis() + TIMEOUT_MS
                while (!deferred.isCompleted && System.currentTimeMillis() < timeout) {
                    TimeUnit.MILLISECONDS.sleep(100)
                }
                if (!deferred.isCompleted) {
                    deferred.completeExceptionally(IOException("WebView timeout"))
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error in WebView", e)
            deferred.completeExceptionally(e)
        } finally {
            webView?.destroy()
        }

        deferred.await()
    }
}