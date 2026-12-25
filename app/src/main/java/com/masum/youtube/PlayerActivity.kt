package com.masum.youtube

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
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
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PlayerActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var cover: FrameLayout
    private lateinit var fullscreenContainer: FrameLayout
    private lateinit var header: LinearLayout
    private lateinit var softBar: LinearLayout
    private var customView: View? = null

    private val accent = Color.rgb(255, 92, 0)
    private val bg = Color.rgb(12, 13, 15)
    private val card = Color.rgb(31, 33, 38)
    private val text = Color.rgb(245, 246, 248)
    private val muted = Color.rgb(158, 163, 174)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val videoId = intent.getStringExtra("video_id") ?: VideoId.extract(intent.dataString)
        if (videoId.isNullOrBlank()) { finish(); return }
        val isShort = intent.getBooleanExtra("is_short", false)
        RecentStore.add(this, videoId)

        val root = FrameLayout(this).apply { setBackgroundColor(bg) }

        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(body, FrameLayout.LayoutParams(MATCH, MATCH))

        body.addView(buildStatusBar(), LinearLayout.LayoutParams(MATCH, dp(22)))
        header = buildHeader()
        body.addView(header, LinearLayout.LayoutParams(MATCH, dp(42)))

        val videoArea = FrameLayout(this)
        body.addView(videoArea, LinearLayout.LayoutParams(MATCH, 0, 1f))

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
        videoArea.addView(webView, FrameLayout.LayoutParams(MATCH, MATCH))

        cover = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        val thumbnail = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.BLACK)
        }
        cover.addView(thumbnail, FrameLayout.LayoutParams(MATCH, MATCH))
        Glide.with(this).load("https://img.youtube.com/vi/$videoId/hqdefault.jpg").into(thumbnail)
        cover.addView(View(this).apply { setBackgroundColor(Color.argb(135, 0, 0, 0)) }, FrameLayout.LayoutParams(MATCH, MATCH))

        val playPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        playPanel.addView(TextView(this).apply {
            text = "▶"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(accent)
            background = GradientDrawable().apply {
                cornerRadius = dp(4).toFloat()
                setColor(Color.argb(220, 15, 16, 18))
                setStroke(dp(2), accent)
            }
        }, LinearLayout.LayoutParams(dp(62), dp(50)))
        playPanel.addView(TextView(this).apply {
            text = "PLAY"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(this@PlayerActivity.text)
            setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD))
            letterSpacing = 0.12f
            setPadding(0, dp(7), 0, 0)
        })
        cover.addView(playPanel, FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER))
        playPanel.setOnClickListener { startPlayback(videoId, isShort) }
        videoArea.addView(cover, FrameLayout.LayoutParams(MATCH, MATCH))

        softBar = buildSoftkeys(videoId, isShort)
        body.addView(softBar, LinearLayout.LayoutParams(MATCH, dp(28)))

        fullscreenContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }
        root.addView(fullscreenContainer, FrameLayout.LayoutParams(MATCH, MATCH))

        setContentView(root)
    }

    private fun buildStatusBar(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(dp(7), 0, dp(7), 0)
        }
        bar.addView(TextView(this).apply {
            text = "▂▄▆"
            textSize = 10f
            setTextColor(accent)
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(TextView(this).apply {
            text = "NOW PLAYING"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(this@PlayerActivity.text)
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(TextView(this).apply {
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            textSize = 9f
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            setTextColor(muted)
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        return bar
    }

    private fun buildHeader(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(card)
            setPadding(dp(4), 0, dp(4), 0)
        }
        bar.addView(TextView(this).apply {
            text = "‹"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(this@PlayerActivity.text)
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(dp(40), MATCH))
        bar.addView(TextView(this).apply {
            text = "YOUTUBE PLAYER"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(this@PlayerActivity.text)
            setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD))
            letterSpacing = 0.08f
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(TextView(this).apply {
            text = "▣"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(muted)
        }, LinearLayout.LayoutParams(dp(40), MATCH))
        return bar
    }

    private fun buildSoftkeys(videoId: String, isShort: Boolean): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.rgb(5, 6, 8))
        }
        bar.addView(soft("PLAY") { startPlayback(videoId, isShort) }, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(soft("BACK") { finish() }, LinearLayout.LayoutParams(0, MATCH, 1f))
        return bar
    }

    private fun soft(label: String, action: () -> Unit): TextView = TextView(this).apply {
        text = label
        textSize = 10f
        gravity = Gravity.CENTER
        setTextColor(this@PlayerActivity.text)
        setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD))
        letterSpacing = 0.08f
        setOnClickListener { action() }
    }

    private fun startPlayback(videoId: String, isShort: Boolean) {
        cover.visibility = View.GONE
        header.visibility = View.GONE
        webView.visibility = View.VISIBLE
        loadPlayer(videoId, isShort)
    }

    private fun loadPlayer(videoId: String, isShort: Boolean) {
        val extra = if (isShort) "&loop=1&playlist=$videoId&controls=0" else ""
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    html,body{margin:0;padding:0;background:#000;height:100%;overflow:hidden}
                    iframe{position:absolute;top:0;left:0;width:100%;height:100%;border:0}
                </style>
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
        private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
    }
}
