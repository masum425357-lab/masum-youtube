package com.masum.youtube

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class PlayerActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var fullscreenContainer: FrameLayout
    private var customView: View? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val videoId = intent.getStringExtra("video_id") ?: VideoId.extract(intent.dataString)
        if (videoId.isNullOrBlank()) {
            finish()
            return
        }
        RecentStore.add(this, videoId)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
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

        fullscreenContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }
        root.addView(fullscreenContainer, FrameLayout.LayoutParams(MATCH, MATCH))

        val playButton = Button(this).apply {
            text = "ভিডিও চালান"
            setOnClickListener {
                webView.evaluateJavascript("if(window.player)player.playVideo();", null)
            }
        }
        root.addView(playButton, FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER))

        setContentView(root)
        loadPlayer(videoId)
    }

    private fun loadPlayer(videoId: String) {
        val html = """
            <!DOCTYPE html><html><head>
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>html,body{margin:0;padding:0;background:#000;height:100%;} #player{width:100%;height:100%;}</style>
            </head><body>
            <div id="player"></div>
            <script>
              var tag = document.createElement('script');
              tag.src = "https://www.youtube.com/iframe_api";
              document.head.appendChild(tag);
              function onYouTubeIframeAPIReady() {
                window.player = new YT.Player('player', {
                  videoId: '$videoId',
                  playerVars: { autoplay: 1, playsinline: 1, rel: 0 },
                  events: {
                    'onReady': function(e){ e.target.playVideo(); },
                    'onError': function(e){ }
                  }
                });
              }
            </script>
            </body></html>
        """.trimIndent()
        webView.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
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

    companion object {
        private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
    }
}
