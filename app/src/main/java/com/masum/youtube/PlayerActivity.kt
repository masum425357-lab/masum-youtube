package com.masum.youtube

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class PlayerActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var cover: FrameLayout
    private lateinit var fullscreenContainer: FrameLayout
    private var customView: View? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val videoId = intent.getStringExtra("video_id") ?: VideoId.extract(intent.dataString)
        if (videoId.isNullOrBlank()) {
            finish()
            return
        }
        val isShort = intent.getBooleanExtra("is_short", false)
        RecentStore.add(this, videoId)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.allowFileAccess = false
            webViewClient = WebViewClient()
            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                    customView = view
                    fullscreenContainer.addView(view, FrameLayout.LayoutParams(MATCH, MATCH))
                    fullscreenContainer.visibility = View.VISIBLE
                }

                override fun onHideCustomView() {
                    fullscreenContainer.removeAllViews()
                    fullscreenContainer.visibility = View.GONE
                    customView = null
                }
            }
        }
        root.addView(webView, FrameLayout.LayoutParams(MATCH, MATCH))

        cover = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        val thumbnail = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.BLACK)
        }
        cover.addView(thumbnail, FrameLayout.LayoutParams(MATCH, MATCH))
        Glide.with(this).load("https://img.youtube.com/vi/$videoId/hqdefault.jpg").into(thumbnail)

        val shade = View(this).apply { setBackgroundColor(Color.argb(110, 0, 0, 0)) }
        cover.addView(shade, FrameLayout.LayoutParams(MATCH, MATCH))

        val play = TextView(this).apply {
            text = "\u25B6"
            textSize = 38f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            contentDescription = "Play video"
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(255, 0, 0))
            }
        }
        cover.addView(play, FrameLayout.LayoutParams(dp(84), dp(84), Gravity.CENTER))

        val back = TextView(this).apply {
            text = "\u2039"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(dp(10), 0, dp(10), dp(4))
            setOnClickListener { finish() }
        }
        cover.addView(back, FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP or Gravity.START))

        play.setOnClickListener {
            cover.visibility = View.GONE
            webView.visibility = View.VISIBLE
            loadPlayer(videoId, isShort)
        }
        root.addView(cover, FrameLayout.LayoutParams(MATCH, MATCH))

        fullscreenContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }
        root.addView(fullscreenContainer, FrameLayout.LayoutParams(MATCH, MATCH))

        setContentView(root)
    }

    private fun loadPlayer(videoId: String, isShort: Boolean) {
        val extra = if (isShort) "&loop=1&playlist=$videoId&controls=0" else ""
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>html,body{margin:0;padding:0;background:#000;height:100%;overflow:hidden}iframe{position:absolute;top:0;left:0;width:100%;height:100%;border:0}</style>
            </head>
            <body>
                <iframe src="https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0&modestbranding=1&enablejsapi=1&origin=https://www.youtube.com$extra" allow="autoplay; encrypted-media; fullscreen" allowfullscreen></iframe>
            </body>
            </html>
        """.trimIndent()
        webView.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onBackPressed() {
        if (customView != null) {
            fullscreenContainer.removeAllViews()
            fullscreenContainer.visibility = View.GONE
            customView = null
        } else {
            super.onBackPressed()
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    companion object {
        private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    }
}