package com.example.opios.data.network

import android.util.Log
import com.example.opios.presentation.reference.items.CourseItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.util.UUID

private const val TAG = "MoodleParser"

class MoodleCourseParser(private val authManager: AuthManager) {

    suspend fun fetchMoodleCourses(): List<CourseItem> = withContext(Dispatchers.IO) {
        val client = authManager.okHttpClient
        val url = "https://moodle2.petrsu.ru/my/courses.php"
        val request = Request.Builder().url(url).build()

        try {
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e(TAG, "Failed to fetch Moodle courses: ${response.code}")
                return@withContext emptyList()
            }
            val html = response.body?.string() ?: return@withContext emptyList()
            // Логируем первые 500 символов HTML для отладки
            Log.d(TAG, "HTML snippet: ${html.take(500)}")
            parseCourses(html)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching Moodle courses", e)
            emptyList()
        }
    }

    private fun parseCourses(html: String): List<CourseItem> {
        val doc = Jsoup.parse(html)
        // Пробуем разные селекторы для карточек курсов
        val selectors = listOf(
            ".coursebox",
            ".course-list-item",
            ".course-item",
            ".course-info-container",
            ".course-summary-item",
            "li.course"
        )

        var courseElements = emptyList<Element>()
        for (selector in selectors) {
            val elements = doc.select(selector)
            if (elements.isNotEmpty()) {
                Log.d(TAG, "Found ${elements.size} elements with selector: $selector")
                courseElements = elements
                break
            }
        }

        // Если ничего не нашли, ищем ссылки на курсы
        if (courseElements.isEmpty()) {
            Log.d(TAG, "No course containers found, searching for links")
            val links = doc.select("a[href*=/course/view.php]")
            if (links.isNotEmpty()) {
                Log.d(TAG, "Found ${links.size} course links")
                return parseCourseLinks(links)
            }
            return emptyList()
        }

        return parseCourseContainers(courseElements)
    }

    private fun parseCourseContainers(elements: List<Element>): List<CourseItem> {
        return elements.mapNotNull { container ->
            try {
                val link = container.selectFirst("a[href*=/course/view.php]")
                    ?: container.selectFirst("a.coursename")
                    ?: container.selectFirst("a.course-link")
                if (link == null) return@mapNotNull null

                val title = link.text().trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val url = link.attr("abs:href")
                val moodleId = url.substringAfter("/course/view.php?id=").substringBefore("&").takeIf { it.isNotEmpty() }

                // Прогресс
                val progressElement = container.selectFirst(".progress-bar, .completion-progress-bar, .course-progress-bar, .progress-indicator, .completionprogress")
                val progress = when {
                    progressElement != null -> {
                        progressElement.attr("aria-valuenow").toIntOrNull()
                            ?: progressElement.text().replace("%", "").trim().toIntOrNull()
                            ?: 0
                    }
                    else -> 0
                }

                // Предмет (категория)
                val subjectElement = container.selectFirst(".course-category, .category, .coursecategory, .course_category")
                val subject = subjectElement?.text()?.trim() ?: "Moodle"

                CourseItem(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    subject = subject,
                    url = url,
                    progress = progress.coerceIn(0, 100),
                    isFromMoodle = true,
                    moodleId = moodleId
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing course container", e)
                null
            }
        }
    }

    private fun parseCourseLinks(links: List<Element>): List<CourseItem> {
        return links.mapNotNull { link ->
            try {
                val title = link.text().trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val url = link.attr("abs:href")
                val moodleId = url.substringAfter("/course/view.php?id=").substringBefore("&").takeIf { it.isNotEmpty() }

                // Ищем прогресс в родительских элементах
                val parent = link.parents().firstOrNull()
                val progressElement = parent?.selectFirst(".progress-bar, .completion-progress-bar, .course-progress-bar, .progress-indicator")
                val progress = progressElement?.attr("aria-valuenow")?.toIntOrNull()
                    ?: progressElement?.text()?.replace("%", "")?.trim()?.toIntOrNull()
                    ?: 0

                val subject = parent?.selectFirst(".course-category, .category, .coursecategory")?.text()?.trim() ?: "Moodle"

                CourseItem(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    subject = subject,
                    url = url,
                    progress = progress.coerceIn(0, 100),
                    isFromMoodle = true,
                    moodleId = moodleId
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing course link", e)
                null
            }
        }
    }
}