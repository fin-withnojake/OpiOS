package com.example.opios.presentation.auth

import android.annotation.SuppressLint
import android.util.Log
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.opios.data.network.AuthManager

private const val TAG = "AuthWebView"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AuthWebViewScreen(
    authManager: AuthManager,
    loginUrl: String,
    successUrlPattern: String,
    host: String,
    onLoginSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var isLoading by remember { mutableStateOf(true) }
    var loginHandled by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler {
        webViewRef?.let { webView ->
            if (webView.canGoBack()) {
                webView.goBack()
            } else {
                onBack()
            }
        } ?: onBack()
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true

                        val cookieManager = CookieManager.getInstance()
                        cookieManager.setAcceptCookie(true)
                        cookieManager.setAcceptThirdPartyCookies(this, true)

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                Log.d(TAG, "onPageFinished: $url")

                                if (!loginHandled && url != null) {
                                    // Успешный вход, если мы на странице вуза (student.petrsu.ru) и не на странице логина или логаута
                                    val isSuccess = when {
                                        url.contains(successUrlPattern) -> true
                                        url.startsWith("https://moodle2.petrsu.ru") && !url.contains("login") -> true
                                        url.startsWith("https://student.petrsu.ru")
                                                && !url.contains("/auth/login")
                                                && !url.contains("/logout") -> true
                                        else -> false
                                    }
                                    if (isSuccess) {
                                        loginHandled = true
                                        val cookieString = cookieManager.getCookie(url)
                                        Log.d(TAG, "Cookies for $url: $cookieString")
                                        if (!cookieString.isNullOrEmpty()) {
                                            val cookies = authManager.parseCookieString(cookieString, host)
                                            authManager.setCookies(cookies, host)
                                        } else {
                                            // Если куки не получили для этого URL, попробуем получить для основного домена
                                            val baseUrl = "https://$host"
                                            val fallbackCookies = cookieManager.getCookie(baseUrl)
                                            Log.d(TAG, "Fallback cookies for $baseUrl: $fallbackCookies")
                                            if (!fallbackCookies.isNullOrEmpty()) {
                                                val cookies = authManager.parseCookieString(fallbackCookies, host)
                                                authManager.setCookies(cookies, host)
                                            }
                                        }
                                        onLoginSuccess()
                                    }
                                }
                            }
                        }

                        loadUrl(loginUrl)
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}