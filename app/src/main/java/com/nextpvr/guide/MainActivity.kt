package com.nextpvr.guide

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Hosts the bundled NextPVR web UI in a WebView.
 *
 * The UI calls  /service?method=...  exactly as it did as a PWA. Those requests are
 * intercepted here and forwarded natively to  http://<server-ip>:<port>/service?...
 * so there are no CORS or mixed-content problems and plain-HTTP LAN servers just work.
 */
class MainActivity : ComponentActivity() {

    companion object {
        const val HOST = "appassets.androidplatform.net"
        const val DEFAULT_PORT = 8866
        const val PREF_SERVER = "server"
        const val DEFAULT_SERVER = "192.168.0.218"
    }

    private lateinit var web: WebView
    private lateinit var prefs: SharedPreferences

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("nextpvr", Context.MODE_PRIVATE)

        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#0f1115"))
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.parseColor("#0f1115"))
        root.addView(
            web,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        setContentView(root)

        // Android 15+/targetSdk 35+ draws edge-to-edge: keep the page clear of system bars,
        // display cutouts and the on-screen keyboard.
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val b = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            v.setPadding(b.left, b.top, b.right, b.bottom)
            WindowInsetsCompat.CONSUMED
        }

        // Close an open bottom sheet first; otherwise leave the app.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                web.evaluateJavascript(
                    "(function(){var o=document.querySelector('.backdrop.open');" +
                        "if(o){o.classList.remove('open');return true;}return false;})()"
                ) { result -> if (result != "true") finish() }
            }
        })

        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false

        val assetLoader = WebViewAssetLoader.Builder()
            .setDomain(HOST)
            .addPathHandler("/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                val uri = request.url
                if (uri.host == HOST && uri.path == "/service") return proxyToServer(uri)
                return assetLoader.shouldInterceptRequest(uri)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean = request.url.host != HOST
        }

        web.addJavascriptInterface(Bridge(), "Android")
        web.loadUrl("https://$HOST/index.html")
    }

    /** Returns e.g. "http://192.168.1.50:8866", or null when nothing is configured. */
    private fun baseUrl(): String? {
        var s = prefs.getString(PREF_SERVER, DEFAULT_SERVER)?.trim().orEmpty()
        if (s.isEmpty()) return null
        if (!s.contains("://")) s = "http://$s"
        s = s.trimEnd('/')
        val parsed = Uri.parse(s)
        if (parsed.host.isNullOrEmpty()) return null
        if (parsed.port == -1 && parsed.scheme == "http") s = "$s:$DEFAULT_PORT"
        return s
    }

    private fun proxyToServer(uri: Uri): WebResourceResponse {
        val base = baseUrl() ?: return errorResponse(503, "No server set. Open Setup and enter the NextPVR IP.")
        val query = uri.encodedQuery
        val target = URL(base + "/service" + (if (query != null) "?$query" else ""))
        return try {
            val conn = target.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 30000
            val code = conn.responseCode
            val stream: InputStream =
                if (code in 200..399) conn.inputStream
                else (conn.errorStream ?: ByteArrayInputStream(ByteArray(0)))
            val contentType = conn.contentType ?: "application/octet-stream"
            val mime = contentType.substringBefore(';').trim()
            val charset = Regex("charset=([^;]+)", RegexOption.IGNORE_CASE)
                .find(contentType)?.groupValues?.get(1)?.trim()
            val reason = conn.responseMessage?.takeIf { it.isNotBlank() } ?: "OK"
            val status = if (code in 300..399) 200 else code
            WebResourceResponse(
                mime, charset, status, reason,
                mapOf("Cache-Control" to "no-store"), stream
            )
        } catch (e: Exception) {
            errorResponse(502, "Cannot reach NextPVR at $base (${e.message ?: e.javaClass.simpleName})")
        }
    }

    private fun errorResponse(status: Int, message: String): WebResourceResponse {
        val safe = message
            .replace("\\", "/")
            .replace("\"", "'")
            .replace("\r", " ")
            .replace("\n", " ")
            .replace("\t", " ")
        val body = "{\"stat\":\"fail\",\"msg\":\"$safe\"}"
        return WebResourceResponse(
            "application/json", "UTF-8", status, "Error",
            mapOf("Cache-Control" to "no-store"),
            ByteArrayInputStream(body.toByteArray(Charsets.UTF_8))
        )
    }

    inner class Bridge {
        @JavascriptInterface
        fun getServer(): String = prefs.getString(PREF_SERVER, DEFAULT_SERVER) ?: DEFAULT_SERVER

        @JavascriptInterface
        fun setServer(value: String) {
            prefs.edit().putString(PREF_SERVER, value.trim()).apply()
        }
    }
}
