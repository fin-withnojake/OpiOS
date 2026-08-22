package com.example.opios.data.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException
import java.util.concurrent.TimeUnit

class HtmlFetcher {

    companion object {
        private const val TAG = "HtmlFetcher"
        private const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        private const val ACCEPT = "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7"
        private const val ACCEPT_LANGUAGE = "ru-RU,ru;q=0.9,en-US;q=0.8,en;q=0.7"
        private const val REFERER = "https://petrsu.ru/"
    }

    private val cookieJar = object : CookieJar {
        private val cookieStore = mutableMapOf<String, MutableList<Cookie>>()

        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            val host = url.host
            val existing = cookieStore.getOrPut(host) { mutableListOf() }
            cookies.forEach { newCookie ->
                existing.removeAll { it.name == newCookie.name }
                existing.add(newCookie)
            }
            Log.d(TAG, "Cookies saved for $host: ${cookies.map { it.name }}")
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            val cookies = cookieStore[url.host] ?: emptyList()
            if (cookies.isNotEmpty()) {
                Log.d(TAG, "Cookies loaded for ${url.host}: ${cookies.map { it.name }}")
            }
            return cookies
        }
    }

    private val client: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.HEADERS
        }

        OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    /**
     * Загружает HTML по указанному URL с заголовками браузера и поддержкой сессии.
     * @throws IOException если запрос не удался.
     */
    suspend fun fetch(url: String): String = withContext(Dispatchers.IO) {
        Log.d(TAG, "Fetching: $url")

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", ACCEPT)
            .header("Accept-Language", ACCEPT_LANGUAGE)
            .header("Referer", REFERER)
            .header("Connection", "keep-alive")
            .header("Upgrade-Insecure-Requests", "1")
            .get()
            .build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            val errorBody = response.body?.string() ?: "No error body"
            Log.e(TAG, "HTTP error ${response.code}: $errorBody")
            throw IOException("Unexpected code ${response.code}")
        }

        val html = response.body?.string() ?: throw IOException("Empty response")
        Log.d(TAG, "Fetched ${html.length} chars")

        if (html.contains("Anubis") || html.contains("access denied") || html.contains("blocked")) {
            Log.w(TAG, "Page seems blocked, session may be required")
        }

        return@withContext html
    }
}