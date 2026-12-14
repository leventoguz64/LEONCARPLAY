package com.leoplay.carplay

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.graphics.Color

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Araç ekranında uykuya geçmeyi ve tam ekranı ayarla
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUI()

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#121212"))
        }

        // Sol Araç Menüsü (CarPlay Tarzı)
        val sideMenu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(16, 24, 16, 24)
            layoutParams = LinearLayout.LayoutParams(220, LinearLayout.LayoutParams.MATCH_PARENT)
        }

        val titleText = TextView(this).apply {
            text = "LeoPlay"
            setTextColor(Color.parseColor("#00E676"))
            textSize = 22f
            setPadding(8, 0, 8, 24)
        }
        sideMenu.addView(titleText)

        sideMenu.addView(createMenuButton("YouTube") {
            webView.loadUrl("https://youtube.com")
        })
        sideMenu.addView(createMenuButton("Haritalar") {
            webView.loadUrl("https://google.com")
        })
        sideMenu.addView(createMenuButton("Canlı TV") {
            webView.loadUrl("https://canlitv.vin")
        })
        sideMenu.addView(createMenuButton("Link / IPTV Gir") {
            showUrlDialog()
        })

        // Sağ Video & Web Ekranı
        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadWithOverviewMode = true
                useWideViewPort = true
                setGeolocationEnabled(true)
            }
            webViewClient = WebViewClient()
            webChromeClient = object : WebChromeClient() {
                override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
                    callback.invoke(origin, true, false)
                }
            }
            loadUrl("https://youtube.com")
        }

        rootLayout.addView(sideMenu)
        rootLayout.addView(webView)
        setContentView(rootLayout)
    }

    private fun createMenuButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2C2C2C"))
            textSize = 14f
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 8, 0, 8)
            }
            layoutParams = params
            setOnClickListener { onClick() }
        }
    }

    private fun showUrlDialog() {
        val input = EditText(this).apply {
            hint = "https://... veya .m3u8 linki"
        }
        AlertDialog.Builder(this)
            .setTitle("Yayın veya Site Linki")
            .setView(input)
            .setPositiveButton("Aç") { _, _ ->
                var url = input.text.toString().trim()
                if (url.isNotEmpty()) {
                    if (!url.startsWith("http")) url = "https://$url"
                    webView.loadUrl(url)
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun hideSystemUI() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        )
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
