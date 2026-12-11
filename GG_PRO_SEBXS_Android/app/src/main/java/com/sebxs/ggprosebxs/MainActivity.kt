package com.sebxs.ggprosebxs

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import org.json.JSONArray

class MainActivity : Activity() {
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        // Permite que la intro MP4 se reproduzca al abrir la app sin exigir otro toque.
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.settings.allowFileAccess = true
        web.webChromeClient = WebChromeClient()
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(AndroidBridge(this), "AndroidBridge")
        setContentView(web)
        web.loadUrl("file:///android_asset/www/index.html")
    }

    inner class AndroidBridge(private val ctx: Context) {
        @JavascriptInterface fun saveMappings(json: String) {
            getSharedPreferences("ggpro", Context.MODE_PRIVATE).edit().putString("mappings", json).apply()
        }
        @JavascriptInterface fun requestOverlay() {
            runOnUiThread {
                if (!Settings.canDrawOverlays(ctx)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else {
                    startService(Intent(ctx, FloatingOverlayService::class.java))
                }
            }
        }
        @JavascriptInterface fun enableKeyMapper() {
            runOnUiThread { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        @JavascriptInterface fun showMessage(message: String) {
            runOnUiThread { Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show() }
        }
    }

    override fun onResume() {
        super.onResume()
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, FloatingOverlayService::class.java))
        }
        if (::web.isInitialized) web.evaluateJavascript(
            "if(window.AndroidBridge){document.documentElement.dataset.nativeAndroid='true'}", null
        )
    }
}
