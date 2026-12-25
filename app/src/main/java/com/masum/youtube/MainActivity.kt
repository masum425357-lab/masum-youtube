package com.masum.youtube

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var searchBar: EditText
    private lateinit var recentBar: HorizontalScrollView
    private lateinit var recentRow: LinearLayout
    private lateinit var progressBar: ProgressBar
    private val bottomIcons = mutableListOf<TextView>()
    private val bottomLabels = mutableListOf<TextView>()
    private var fgColor = Color.WHITE
    private var subtleColor = Color.rgb(170, 170, 170)
    private val accent = Color.rgb(255, 0, 0)

    private val tabNames = listOf("হোম", "শর্টস", "ক্রিয়েট", "সাবস্ক্রাইব", "আপনি")
    private val tabIcons = listOf("\u2302", "\u25B6", "+", "\u2630", "\u25C9")
    private val tabUrls = listOf(
        "https://m.youtube.com",
        "https://m.youtube.com/shorts",
        "https://m.youtube.com/upload",
        "https://m.youtube.com/feed/subscriptions",
        "https://m.youtube.com/feed/you"
    )
    private val VOICE_REQUEST = 101
    private val PREFS = "yt_prefs"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val bg = if (dark) Color.BLACK else Color.WHITE
        val barBg = if (dark) Color.rgb(15, 15, 15) else Color.rgb(245, 245, 245)
        fgColor = if (dark) Color.WHITE else Color.BLACK
        subtleColor = if (dark) Color.rgb(170, 170, 170) else Color.rgb(80, 80, 80)
        val fieldBg = if (dark) Color.rgb(35, 35, 35) else Color.rgb(225, 225, 225)
        val fieldStroke = if (dark) Color.rgb(60, 60, 60) else Color.rgb(200, 200, 200)

        window.statusBarColor = barBg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(barBg)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.ic_youtube_logo)
            setPadding(0, 0, dp(8), 0)
        }
        topBar.addView(logo, LinearLayout.LayoutParams(dp(36), dp(26)))

        searchBar = EditText(this).apply {
            hint = "লিংক, ID বা ভিডিওর নাম লিখুন"
            setHintTextColor(subtleColor)
            setTextColor(fgColor)
            textSize = 15f
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            background = GradientDrawable().apply {
                cornerRadius = dp(24).toFloat()
                setColor(fieldBg)
                setStroke(dp(1), fieldStroke)
            }
            setPadding(dp(16), dp(8), dp(16), dp(8))
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    doSearch(text.toString())
                    true
                } else false
            }
        }
        topBar.addView(searchBar, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        topBar.addView(iconButton("\u25B6") { doSearch(searchBar.text.toString()) })
        topBar.addView(iconButton("\uD83C\uDFA4") { startVoiceSearch() })
        topBar.addView(iconButton("\u2699") {
            startActivity(Intent(this, SettingsActivity::class.java))
        })

        root.addView(topBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = ColorStateList.valueOf(accent)
            visibility = View.GONE
        }
        root.addView(progressBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(2)))

        recentBar = HorizontalScrollView(this).apply {
            setBackgroundColor(barBg)
            visibility = if (RecentStore.list(this@MainActivity).isEmpty()) ViewGroup.GONE else ViewGroup.VISIBLE
        }
        recentRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(8), dp(6), dp(8), dp(6))
        }
        recentBar.addView(recentRow)
        root.addView(recentBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        webView = WebView(this).apply {
            setBackgroundColor(bg)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.blockNetworkImage = false
            settings.blockNetworkLoads = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.setSupportZoom(false)
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val url = request.url.toString()
                    if (url.contains("accounts.google.com") || url.contains("accounts.youtube.com")) {
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            return true
                        } catch (e: Exception) {
                        }
                    }
                    val id = VideoId.extract(url)
                    if (id != null) {
                        openPlayer(id, url.contains("/shorts/"))
                        return true
                    }
                    return !url.startsWith("http")
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progressBar.progress = newProgress
                    progressBar.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
                }
            }
        }
        root.addView(webView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(barBg)
            setPadding(0, dp(6), 0, dp(4))
        }
        tabNames.forEachIndexed { index, name ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, dp(2), 0, dp(2))
                setOnClickListener { selectTab(index) }
            }
            val icon = TextView(this).apply {
                text = tabIcons[index]
                textSize = 20f
                gravity = Gravity.CENTER
                setTextColor(subtleColor)
            }
            val label = TextView(this).apply {
                text = name
                textSize = 10f
                gravity = Gravity.CENTER
                setTextColor(subtleColor)
                setPadding(0, dp(2), 0, 0)
            }
            item.addView(icon, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            item.addView(label, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            bottomIcons.add(icon)
            bottomLabels.add(label)
            nav.addView(item, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        root.addView(nav, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        setContentView(root)

        applyPrefs()
        refreshRecents()

        if (!handleIncoming(intent)) {
            val start = initialUrl()
            when {
                start == null || start == tabUrls[0] -> selectTab(0)
                tabUrls.contains(start) -> selectTab(tabUrls.indexOf(start))
                else -> {
                    highlightTab(0)
                    webView.loadUrl(start)
                }
            }
        }
    }

    private fun prefs() = getSharedPreferences(PREFS, MODE_PRIVATE)

    private fun applyPrefs() {
        if (!::webView.isInitialized) return
        val autoplay = prefs().getBoolean("autoplay", true)
        val dataSaver = prefs().getBoolean("datasaver", false)
        webView.settings.mediaPlaybackRequiresUserGesture = !autoplay
        webView.settings.loadsImagesAutomatically = true
        webView.settings.blockNetworkImage = dataSaver
        webView.settings.blockNetworkLoads = false
    }

    private fun initialUrl(): String? {
        if (intent?.action == Intent.ACTION_VIEW) {
            return intent.dataString
        }
        return null
    }

    private fun handleIncoming(incoming: Intent?): Boolean {
        if (incoming == null) return false
        val text = incoming.getStringExtra(Intent.EXTRA_TEXT)
        val query = incoming.getStringExtra("query")?.takeIf { it.isNotBlank() }
        val candidate = incoming.dataString ?: text
        val id = VideoId.extract(candidate)
        if (id != null) {
            openPlayer(id, candidate?.contains("/shorts/") == true)
            return true
        }
        if (query != null) {
            searchBar.setText(query)
            doSearch(query)
            return true
        }
        if (!text.isNullOrBlank()) {
            searchBar.setText(text)
            doSearch(text)
            return true
        }
        return false
    }

    private fun selectTab(index: Int) {
        highlightTab(index)
        if (index == 0) refreshRecents()
        if (index == 1) {
            webView.settings.mediaPlaybackRequiresUserGesture = false
        }
        recentBar.visibility = if (index == 0 && RecentStore.list(this).isNotEmpty()) ViewGroup.VISIBLE else ViewGroup.GONE
        webView.loadUrl(tabUrls[index])
    }

    private fun highlightTab(index: Int) {
        bottomIcons.forEachIndexed { i, icon ->
            val active = i == index
            icon.setTextColor(if (active) accent else subtleColor)
            bottomLabels[i].setTextColor(if (active) accent else subtleColor)
            bottomLabels[i].setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)
        }
    }

    private fun refreshRecents() {
        recentRow.removeAllViews()
        val items = RecentStore.list(this)
        if (items.isEmpty()) {
            recentBar.visibility = ViewGroup.GONE
            return
        }
        items.forEach { id ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(4), 0, dp(4), 0)
                setOnClickListener { openPlayer(id) }
            }
            val thumb = ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(Color.rgb(40, 40, 40))
            }
            card.addView(thumb, LinearLayout.LayoutParams(dp(120), dp(68)))
            Glide.with(this).load("https://img.youtube.com/vi/$id/hqdefault.jpg").into(thumb)
            val label = TextView(this).apply {
                text = id
                textSize = 10f
                setTextColor(subtleColor)
                maxLines = 1
            }
            card.addView(label, LinearLayout.LayoutParams(dp(120), ViewGroup.LayoutParams.WRAP_CONTENT))
            recentRow.addView(card)
        }
        recentBar.visibility = ViewGroup.VISIBLE
    }

    private fun openPlayer(videoId: String, isShort: Boolean = false) {
        RecentStore.add(this, videoId)
        refreshRecents()
        startActivity(Intent(this, PlayerActivity::class.java).apply {
            putExtra("video_id", videoId)
            putExtra("is_short", isShort)
        })
    }

    private fun doSearch(q: String) {
        val query = q.trim()
        if (query.isEmpty()) return
        val directId = VideoId.extract(query)
        if (directId != null) {
            hideKeyboard()
            openPlayer(directId, query.contains("/shorts/"))
            return
        }
        hideKeyboard()
        highlightTab(0)
        webView.loadUrl("https://m.youtube.com/results?search_query=" + Uri.encode(query))
    }

    private fun startVoiceSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "বলুন কী খুঁজতে চান")
        }
        try {
            startActivityForResult(intent, VOICE_REQUEST)
        } catch (e: Exception) {
            Toast.makeText(this, "এই ফোনে ভয়েস সার্চ নেই", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == VOICE_REQUEST && resultCode == Activity.RESULT_OK) {
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!results.isNullOrEmpty()) {
                searchBar.setText(results[0])
                doSearch(results[0])
            }
        }
    }

    override fun onResume() {
        super.onResume()
        applyPrefs()
        refreshRecents()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!handleIncoming(intent)) {
            val url = intent.dataString
            if (url != null) {
                highlightTab(0)
                webView.loadUrl(url)
            }
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchBar.windowToken, 0)
    }

    private fun iconButton(text: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 20f
            setTextColor(fgColor)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setOnClickListener { onClick() }
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}