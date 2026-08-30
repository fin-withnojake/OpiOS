package com.example.opios.presentation.auth
/**
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.opios.data.local.PreferencesManager// создайте layout по необходимости

class AuthWebViewActivity : AppCompatActivity() {

    private lateinit var prefs: PreferencesManager
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = PreferencesManager(this)

        setupWebView()
        restoreSession()
    }

    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            setSupportMultipleWindows(false)
            // Включаем сохранение данных (необязательно)
            saveFormData = true
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                // Проверяем, авторизован ли пользователь (есть ли элементы, характерные для ЛК)
                checkIfLoggedIn()
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                // Можно перехватывать переходы, если нужно
                return false
            }
        }
    }

    private fun restoreSession() {
        // Восстанавливаем cookies, если есть
        val cookies = prefs.getCookies()
        if (!cookies.isNullOrEmpty()) {
            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            // Для Android 5.0+ нужно указывать домен, но можно просто установить для основного URL
            // Однако если мы точно знаем домен, лучше установить явно:
            // cookieManager.setCookie("https://portal.petrsu.ru", cookies)
            // Но чтобы не зависеть от домена, можно просто установить все cookies для текущего URL при загрузке.
            // Лучше сохранять полную строку и устанавливать при загрузке страницы через setCookie.
            // Пока используем простой вариант: при загрузке страницы в onPageStarted установим cookies.
            // Для этого создадим custom WebViewClient и переопределим onPageStarted.
            // Пока оставим так, но в onPageStarted добавим восстановление.
        }

        // Загружаем страницу входа (или главную страницу ЛК)
        webView.loadUrl("https://portal.petrsu.ru/") // замените на реальный URL
    }

    // Восстанавливаем cookies перед загрузкой каждой страницы
    private fun restoreCookiesForUrl(url: String) {
        val cookies = prefs.getCookies()
        if (!cookies.isNullOrEmpty()) {
            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            // Устанавливаем cookies для данного URL
            cookieManager.setCookie(url, cookies)
            // В Android >= 5.0 нужно применить изменения
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                cookieManager.flush()
            }
        }
    }

    // Переопределим WebViewClient с учётом восстановления cookies
    private inner class AuthWebViewClient : WebViewClient() {
        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
            super.onPageStarted(view, url, favicon)
            if (url != null) {
                restoreCookiesForUrl(url)
            }
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            checkIfLoggedIn()
        }
    }

    init {
        // Заменяем клиент на наш
        webView.webViewClient = AuthWebViewClient()
    }

    private fun checkIfLoggedIn() {
        // Проверяем наличие элемента, который есть только у авторизованного пользователя.
        // Например, кнопка выхода, имя пользователя и т.п.
        // Пока просто проверяем наличие слова "Выйти" или селектора, который вы знаете.
        val js = """
            (function() {
                var el = document.querySelector('a.logout-link, button.logout, .user-name, #logout');
                return el !== null;
            })();
        """.trimIndent()

        webView.evaluateJavascript(js) { result ->
            val isLoggedIn = result.toBoolean()
            if (isLoggedIn) {
                // Пользователь авторизован – сохраняем cookies и закрываем
                saveCurrentCookies()
                // Пока парсер группы не трогаем – просто отмечаем аккаунт как подключённый
                prefs.setVuzAccountConnected(true)
                // Можно сохранить заглушку группы, но пока оставим пустую
                setResult(RESULT_OK)
                finish()
            } else {
                // Не авторизован – пробуем автоматический вход, если есть логин/пароль
                autoLogin()
            }
        }
    }

    private fun saveCurrentCookies() {
        val url = webView.url ?: return
        val cookieManager = CookieManager.getInstance()
        val cookies = cookieManager.getCookie(url)
        if (!cookies.isNullOrEmpty()) {
            prefs.saveCookies(cookies)
        }
    }

    private fun autoLogin() {
        val login = prefs.getSavedLogin()
        val password = prefs.getSavedPassword()
        if (!login.isNullOrEmpty() && !password.isNullOrEmpty()) {
            // Заполняем поля формы и отправляем
            val js = """
                (function() {
                    var loginField = document.querySelector('input[name="login"], input[name="username"], input[type="text"]');
                    var passField = document.querySelector('input[name="password"], input[type="password"]');
                    var submitBtn = document.querySelector('button[type="submit"], input[type="submit"]');
                    if (loginField && passField && submitBtn) {
                        loginField.value = '$login';
                        passField.value = '$password';
                        submitBtn.click();
                        return true;
                    }
                    return false;
                })();
            """.trimIndent()
            webView.evaluateJavascript(js) { result ->
                val success = result.toBoolean()
                if (!success) {
                    // Если автоматический вход не удался, пусть пользователь вводит вручную
                }
            }
        }
    }

    // Метод для сохранения логина/пароля, если пользователь ввёл их вручную.
    // Можно перехватывать отправку формы и сохранять.
    // Но для простоты мы сохраним логин/пароль при успешном входе через onPageFinished,
    // извлекая их из полей (или попросим пользователя ввести их отдельно?).
    // Упростим: при успешном входе вызовем метод, который запросит у пользователя сохранить логин/пароль.
    // Но в рамках задачи можно просто сохранить их, если они были введены.
    // Для этого добавим перехват в onPageFinished: если страница – это ЛК, и мы ранее не сохранили, можно запросить.
    // Пока оставим автоматический вход, а ручной вход будет сохранять логин/пароль при нажатии "Сохранить" (можно добавить диалог).
    // Упростим: если пользователь ввел данные и нажал войти, страница перезагрузится и мы попадем в условие isLoggedIn,
    // там можно будет сохранить логин/пароль, извлекая их из полей (но после перезагрузки поля пусты).
    // Поэтому лучше использовать JavaScript для получения значений перед отправкой.
    // Для простоты пока не будем автоматически сохранять логин/пароль, а только сессию.
    // Позже можно добавить кнопку "Сохранить логин и пароль".
}

 **/