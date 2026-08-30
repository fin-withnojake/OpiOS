package com.example.opios.data.network

import android.content.Context
import android.util.Log
import android.webkit.CookieManager
import com.example.opios.data.models.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "AuthManager"

class AuthManager(private val context: Context) {

    private val cookieStore = ConcurrentHashMap<String, List<Cookie>>()

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cookieJar(object : CookieJar {
                override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
                    cookieStore[url.host] = cookies
                    saveCookiesForHost(url.host, cookies)
                    Log.d(TAG, "✅ Cookies saved from response: ${cookies.size} for ${url.host}")
                }
                override fun loadForRequest(url: HttpUrl): List<Cookie> {
                    val cookies = cookieStore[url.host] ?: loadCookiesForHost(url.host) ?: emptyList()
                    Log.d(TAG, "📤 Loading cookies for ${url.host}: ${cookies.size}")
                    return cookies
                }
            })
            .build()
    }

    companion object {
        private const val PREFS_NAME = "auth_prefs"
        // Хосты для разных сервисов (при необходимости уточните домены)
        private const val HOST_VUZ = "student.petrsu.ru"
        private const val HOST_MOODLE = "moodle.petrsu.ru"   // Замените на актуальный домен Moodle
    }

    private fun getCookiesKey(host: String) = "cookies_$host"

    private fun saveCookiesForHost(host: String, cookies: List<Cookie>) {
        val cookieString = cookies.joinToString(";") { "${it.name}=${it.value}" }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(getCookiesKey(host), cookieString)
            .apply()
        Log.d(TAG, "💾 Cookies saved for $host: $cookieString")
    }

    private fun loadCookiesForHost(host: String): List<Cookie>? {
        val cookieString = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(getCookiesKey(host), null)
        Log.d(TAG, "📖 Loading cookies for $host: $cookieString")
        return cookieString?.let {
            try {
                it.split(";").mapNotNull { pair ->
                    val parts = pair.split("=", limit = 2)
                    if (parts.size == 2) {
                        Cookie.Builder()
                            .name(parts[0].trim())
                            .value(parts[1].trim())
                            .domain(host)
                            .build()
                    } else null
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error parsing cookies", e)
                null
            }
        }
    }

    fun isLoggedIn(host: String): Boolean {
        val hasCookies = loadCookiesForHost(host)?.isNotEmpty() == true
        Log.d(TAG, "🔑 isLoggedIn for $host: $hasCookies")
        return hasCookies
    }

    fun setCookies(cookies: List<Cookie>, host: String) {
        Log.d(TAG, "🔧 Setting cookies for $host: ${cookies.size}")
        cookieStore[host] = cookies
        saveCookiesForHost(host, cookies)
    }

    fun parseCookieString(cookieString: String, host: String): List<Cookie> {
        Log.d(TAG, "🔄 Parsing cookie string for $host: $cookieString")
        return cookieString.split(";").mapNotNull { pair ->
            val parts = pair.split("=", limit = 2)
            if (parts.size == 2) {
                try {
                    Cookie.Builder()
                        .name(parts[0].trim())
                        .value(parts[1].trim())
                        .domain(host)
                        .build()
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Error parsing cookie pair", e)
                    null
                }
            } else null
        }
    }

    suspend fun fetchGroupId(): Int? = withContext(Dispatchers.IO) {
        val client = okHttpClient
        val request = Request.Builder().url("https://student.petrsu.ru/profile/index").build()
        return@withContext try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val html = response.body?.string()
                html?.let { parseGroupId(it) }
            } else null
        } catch (e: Exception) {
            Log.e(TAG, "❌ fetchGroupId error", e)
            null
        }
    }

    private fun parseGroupId(html: String): Int? {
        val doc = Jsoup.parse(html)
        // Ищем элемент <p>, содержащий <strong>Группа</strong>
        val p = doc.select("p:has(strong:containsOwn(Группа))").firstOrNull()
        if (p != null) {
            // Извлекаем текст после удаления содержимого strong
            // Получаем собственный текст (узлы текста, не включая strong)
            val ownText = p.ownText() // это будет "22101" (или пробелы + цифры)
            val trimmed = ownText.trim()
            if (trimmed.isNotEmpty()) {
                // Ищем число из 4+ цифр
                val match = Regex("\\b\\d{4,}\\b").find(trimmed)
                return match?.value?.toIntOrNull()
            }
            // Fallback: если ownText пустой, берём весь текст и ищем цифры
            val fullText = p.text()
            val match = Regex("\\b\\d{4,}\\b").find(fullText)
            return match?.value?.toIntOrNull()
        }
        return null
    }

    fun logout(host: String) {
        Log.d(TAG, "🚪 Logout for $host")
        cookieStore.remove(host)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(getCookiesKey(host))
            .apply()
        // Удаляем куки WebView для этого хоста (если есть)
        CookieManager.getInstance().removeAllCookies(null)
    }

    // ----- Методы для очистки конкретных аккаунтов (куки) -----

    fun clearVuzCookies() {
        logout(HOST_VUZ)
    }

    fun clearMoodleCookies() {
        logout(HOST_MOODLE)
    }

    fun logCookies(host: String) {
        val cookies = loadCookiesForHost(host)
        Log.d(TAG, "🍪 Cookies for $host: $cookies")
    }

    // Добавляем в конец класса AuthManager (перед companion object, но можно в любом месте)

    suspend fun fetchUserProfile(): UserProfile? = withContext(Dispatchers.IO) {
        val client = okHttpClient
        val request = Request.Builder().url("https://student.petrsu.ru/profile/index").build()
        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val html = response.body?.string()
                html?.let { parseUserProfile(it) }
            } else null
        } catch (e: Exception) {
            Log.e(TAG, "❌ fetchUserProfile error", e)
            null
        }
    }

    private fun parseUserProfile(html: String): UserProfile? {
        val doc = Jsoup.parse(html)
        // Ищем все <li>, внутри которых есть <p><strong>...</strong>
        val items = doc.select("li:has(p > strong)")
        val map = mutableMapOf<String, String>()

        for (item in items) {
            val p = item.selectFirst("p")
            if (p != null) {
                val strong = p.selectFirst("strong")
                if (strong != null) {
                    val key = strong.text().trim()
                    // Значение — собственный текст параграфа (после strong)
                    var value = p.ownText().trim()
                    // Если ownText пуст (иногда значение может быть внутри другого тега),
                    // берём весь текст без содержимого strong
                    if (value.isEmpty()) {
                        value = p.text().replace(strong.text(), "").trim()
                    }
                    map[key] = value
                }
            }
        }

        return try {
            UserProfile(
                firstName = map["Имя"] ?: "",
                lastName = map["Фамилия"] ?: "",
                patronymic = map["Отчество"] ?: "",
                gender = map["Пол"] ?: "",
                birthDate = map["Дата рождения"] ?: "",
                militaryStatus = map["Отношение к ВС"] ?: "",
                recordBookNumber = map["Номер зачетной книжки"] ?: "",
                group = map["Группа"] ?: "",
                status = map["Статус"] ?: "",
                enrollmentCategory = map["Категория зачисления"] ?: "",
                institute = map["Институт"] ?: "",
                educationalProgram = map["Образовательная программа"] ?: "",
                studyForm = map["Форма обучения"] ?: "",
                admissionYear = map["Год поступления"] ?: "",
                currentYearOfStudy = map["Год обучения в настоящий момент"] ?: ""
            )
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error building UserProfile", e)
            null
        }
    }

    // Очистка токенов Google Drive должна быть реализована в PreferencesManager,
    // так как они хранятся отдельно от кук.

    // В конец класса AuthManager

    suspend fun fetchSemesters(): Map<Int, List<String>> = withContext(Dispatchers.IO) {
        val client = okHttpClient
        val request = Request.Builder().url("https://student.petrsu.ru/profile/results-eduprogram").build()
        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val html = response.body?.string()
                html?.let { parseSemesters(it) } ?: emptyMap()
            } else emptyMap()
        } catch (e: Exception) {
            Log.e(TAG, "❌ fetchSemesters error", e)
            emptyMap()
        }
    }

    private fun parseSemesters(html: String): Map<Int, List<String>> {
        val doc = Jsoup.parse(html)
        val table = doc.select("table.table-striped.table-hover").first()
        if (table == null) {
            Log.d("AuthManager", "Table not found")
            return emptyMap()
        }
        Log.d("AuthManager", "Table found, processing rows")
        val rows = table.select("tbody tr")
        Log.d("AuthManager", "Total rows: ${rows.size}")
        val semesters = mutableMapOf<Int, MutableSet<String>>()
        var currentSemester: Int? = null

        for (row in rows) {
            val cells = row.select("td")
            if (cells.isEmpty()) continue

            // Проверяем первую ячейку на номер семестра
            val firstText = cells.first().text().trim()
            if (firstText.matches(Regex("\\d+"))) {
                currentSemester = firstText.toInt()
                Log.d("AuthManager", "Row: semester = $currentSemester")
            }

            // Если семестр не определён, пропускаем строку
            if (currentSemester == null) continue

            // Берём последнюю ячейку как название дисциплины
            val discipline = cells.last().text().trim()
            if (discipline.isNotEmpty()) {
                Log.d("AuthManager", "Row: discipline = '$discipline'")
                semesters.getOrPut(currentSemester) { mutableSetOf() }.add(discipline)
            }
        }

        val result = semesters.mapValues { it.value.toList() }
        Log.d("AuthManager", "Parsed semesters: ${result.keys} with sizes: ${result.mapValues { it.value.size }}")
        return result
    }
}