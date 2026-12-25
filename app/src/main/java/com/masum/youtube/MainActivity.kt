package com.masum.youtube

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var homeView: ScrollView
    private lateinit var contentFrame: FrameLayout
    private lateinit var headerTitle: TextView
    private lateinit var statusTime: TextView
    private lateinit var searchBar: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var recentRow: LinearLayout
    private lateinit var recentSection: LinearLayout
    private lateinit var softLeft: TextView
    private lateinit var softCenter: TextView
    private lateinit var softRight: TextView
    private lateinit var backButton: TextView
    private var firstRow: View? = null
    private var browsing = false

    private val accent = Color.rgb(255, 92, 0)
    private val bg = Color.rgb(12, 13, 15)
    private val card = Color.rgb(31, 33, 38)
    private val cardAlt = Color.rgb(42, 45, 52)
    private val text = Color.rgb(245, 246, 248)
    private val muted = Color.rgb(158, 163, 174)
    private val softBg = Color.rgb(5, 6, 8)

    private val categories = listOf(
        Triple("HOME", "⌂", "https://m.youtube.com"),
        Triple("TRENDING", "↗", "https://m.youtube.com/feed/trending"),
        Triple("MUSIC", "♫", "https://m.youtube.com/feed/trending?bp=4gINGgt5dG1hX2NoYXJ0cw%3D%3D"),
        Triple("GAMING", "◆", "https://m.youtube.com/gaming"),
        Triple("SUBSCRIPTIONS", "▤", "https://m.youtube.com/feed/subscriptions"),
        Triple("LIBRARY", "▦", "https://m.youtube.com/feed/you")
    )

    private val VOICE_REQUEST = 101
    private val PREFS = "yt_prefs"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.statusBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        root.addView(buildStatusBar(), LinearLayout.LayoutParams(MATCH, dp(22)))
        root.addView(buildHeader(), LinearLayout.LayoutParams(MATCH, dp(42)))

        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = ColorStateList.valueOf(accent)
            visibility = View.GONE
        }
        root.addView(progressBar, LinearLayout.LayoutParams(MATCH, dp(2)))

        contentFrame = FrameLayout(this)
        root.addView(contentFrame, LinearLayout.LayoutParams(MATCH, 0, 1f))

        homeView = buildHome()
        contentFrame.addView(homeView, FrameLayout.LayoutParams(MATCH, MATCH))

        webView = buildWebView()
        webView.visibility = View.GONE
        contentFrame.addView(webView, FrameLayout.LayoutParams(MATCH, MATCH))

        root.addView(buildSoftkeys(), LinearLayout.LayoutParams(MATCH, dp(28)))
        setContentView(root)

        refreshRecents()
        updateClock()
        firstRow?.requestFocus()

        if (!handleIncoming(intent)) {
            showHome()
        }
    }

    private fun buildStatusBar(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(dp(7), 0, dp(7), 0)
        }
        bar.addView(tv("▂▄▆", 10f, accent).apply { letterSpacing = 0.05f }, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(tv("YouTube", 10f, text).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(0, MATCH, 1f))
        val right = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
        }
        val battery = try {
            val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).toString() + "%"
        } catch (e: Exception) { "▮" }
        statusTime = tv("", 9f, muted)
        right.addView(tv(battery + "  ", 9f, muted).apply { gravity = Gravity.CENTER_VERTICAL })
        right.addView(statusTime, LinearLayout.LayoutParams(WRAP, MATCH))
        bar.addView(right, LinearLayout.LayoutParams(0, MATCH, 1f))
        return bar
    }

    private fun buildHeader(): LinearLayout {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(card)
            setPadding(dp(4), 0, dp(4), 0)
        }
        backButton = tv("‹", 28f, text).apply {
            gravity = Gravity.CENTER
            visibility = View.GONE
            setOnClickListener { showHome() }
        }
        header.addView(backButton, LinearLayout.LayoutParams(dp(40), MATCH))
        headerTitle = tv("YOUTUBE", 15f, text).apply {
            gravity = Gravity.CENTER
            setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD))
            letterSpacing = 0.08f
        }
        header.addView(headerTitle, LinearLayout.LayoutParams(0, MATCH, 1f))
        header.addView(tv("⌕", 24f, text).apply {
            gravity = Gravity.CENTER
            setOnClickListener { focusSearch() }
        }, LinearLayout.LayoutParams(dp(40), MATCH))
        return header
    }

    private fun buildHome(): ScrollView {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(12))
        }

        val logoRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        logoRow.addView(tv("▶", 25f, Color.rgb(255, 35, 35)).apply {
            gravity = Gravity.CENTER
            background = rounded(cardAlt, 5)
        }, LinearLayout.LayoutParams(dp(42), dp(34)))
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }
        brand.addView(tv("YouTube", 20f, text).apply { setTypeface(null, Typeface.BOLD) })
        brand.addView(tv("KaiOS edition", 9f, muted))
        logoRow.addView(brand, LinearLayout.LayoutParams(0, WRAP, 1f))
        body.addView(logoRow, LinearLayout.LayoutParams(MATCH, WRAP).apply { bottomMargin = dp(12) })

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(card, 5)
            setPadding(dp(10), 0, dp(5), 0)
        }
        searchBar = EditText(this).apply {
            hint = "Search YouTube"
            setHintTextColor(muted)
            setTextColor(this@MainActivity.text)
            textSize = 13f
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            background = null
            setPadding(0, 0, dp(6), 0)
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    doSearch(text.toString())
                    true
                } else false
            }
        }
        searchRow.addView(tv("⌕", 18f, muted).apply { setPadding(0, 0, dp(7), 0) }, LinearLayout.LayoutParams(WRAP, MATCH))
        searchRow.addView(searchBar, LinearLayout.LayoutParams(0, MATCH, 1f))
        searchRow.addView(tv("🎙", 16f, accent).apply {
            gravity = Gravity.CENTER
            setOnClickListener { startVoiceSearch() }
        }, LinearLayout.LayoutParams(dp(34), MATCH))
        body.addView(searchRow, LinearLayout.LayoutParams(MATCH, dp(44)).apply { bottomMargin = dp(14) })

        body.addView(sectionLabel("BROWSE"))

        categories.forEach { (name, icon, url) ->
            val row = menuRow(name, icon) { openBrowser(name, url) }
            if (firstRow == null) firstRow = row
            body.addView(row, LinearLayout.LayoutParams(MATCH, dp(46)).apply { bottomMargin = dp(3) })
        }

        body.addView(sectionLabel("APP"))
        body.addView(menuRow("SETTINGS", "⚙") {
            startActivity(Intent(this, SettingsActivity::class.java))
        }, LinearLayout.LayoutParams(MATCH, dp(46)))

        recentSection = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(14), 0, 0)
        }
        recentSection.addView(sectionLabel("RECENTLY WATCHED"))
        recentRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val recentScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(recentRow)
        }
        recentSection.addView(recentScroll, LinearLayout.LayoutParams(MATCH, WRAP))
        body.addView(recentSection, LinearLayout.LayoutParams(MATCH, WRAP))

        scroll.addView(body)
        return scroll
    }

    private fun sectionLabel(s: String): TextView = tv(s, 9f, muted).apply {
        setTypeface(null, Typeface.BOLD)
        letterSpacing = 0.15f
        setPadding(dp(2), 0, 0, dp(5))
    }

    private fun menuRow(name: String, icon: String, onClick: () -> Unit): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(card, 4)
            setPadding(dp(8), 0, dp(8), 0)
            isFocusable = true
            isClickable = true
            setOnClickListener { onClick() }
        }
        val iconView = tv(icon, 17f, accent).apply {
            gravity = Gravity.CENTER
            background = rounded(cardAlt, 3)
        }
        row.addView(iconView, LinearLayout.LayoutParams(dp(30), dp(30)))
        val title = tv(name, 12f, text).apply {
            setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD))
            letterSpacing = 0.04f
            setPadding(dp(10), 0, 0, 0)
        }
        row.addView(title, LinearLayout.LayoutParams(0, MATCH, 1f))
        row.addView(tv("›", 21f, muted), LinearLayout.LayoutParams(WRAP, MATCH))
        row.onFocusChangeListener = View.OnFocusChangeListener { v, focused ->
            v.background = rounded(if (focused) accent else card, 4)
            title.setTextColor(if (focused) Color.BLACK else text)
            iconView.setTextColor(if (focused) Color.BLACK else accent)
        }
        return row
    }

    private fun buildSoftkeys(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(softBg)
            setPadding(dp(4), 0, dp(4), 0)
        }
        softLeft = softKey("MENU", Gravity.START) { showHome() }
        softCenter = softKey("SELECT", Gravity.CENTER) {
            val focused = currentFocus
            if (focused != null && focused !== softCenter) focused.performClick() else focusSearch()
        }
        softRight = softKey("BACK", Gravity.END) { onBackPressed() }
        bar.addView(softLeft, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(softCenter, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(softRight, LinearLayout.LayoutParams(0, MATCH, 1f))
        return bar
    }

    private fun softKey(label: String, gravity: Int, onClick: () -> Unit): TextView =
        tv(label, 10f, text).apply {
            this.gravity = gravity or Gravity.CENTER_VERTICAL
            setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD))
            letterSpacing = 0.08f
            setPadding(dp(6), 0, dp(6), 0)
            isClickable = true
            setOnClickListener { onClick() }
        }

    @SuppressLint("SetJavaScriptEnabled")
    private fun buildWebView(): WebView = WebView(this).apply {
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
                    } catch (e: Exception) { }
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

    private fun showHome() {
        browsing = false
        webView.visibility = View.GONE
        homeView.visibility = View.VISIBLE
        headerTitle.text = "YOUTUBE"
        backButton.visibility = View.GONE
        softCenter.text = "SELECT"
        refreshRecents()
        firstRow?.requestFocus()
    }

    private fun openBrowser(title: String, url: String) {
        browsing = true
        hideKeyboard()
        homeView.visibility = View.GONE
        webView.visibility = View.VISIBLE
        headerTitle.text = title.uppercase(Locale.getDefault())
        backButton.visibility = View.VISIBLE
        softCenter.text = "OPEN"
        webView.loadUrl(url)
    }

    private fun focusSearch() {
        showHome()
        searchBar.requestFocus()
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(searchBar, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun updateClock() {
        statusTime.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    private fun refreshRecents() {
        if (!::recentRow.isInitialized) return
        recentRow.removeAllViews()
        val items = RecentStore.list(this)
        recentSection.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
        items.forEach { id ->
            val thumbCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(2), 0, dp(4), 0)
                isFocusable = true
                isClickable = true
                setOnClickListener { openPlayer(id) }
            }
            val thumb = ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(cardAlt)
            }
            Glide.with(this).load("https://img.youtube.com/vi/$id/hqdefault.jpg").into(thumb)
            thumbCard.addView(thumb, LinearLayout.LayoutParams(dp(104), dp(58)))
            thumbCard.addView(tv(id, 8f, muted).apply { maxLines = 1 }, LinearLayout.LayoutParams(dp(104), WRAP))
            recentRow.addView(thumbCard)
        }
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
        searchBar.setText(query)
        openBrowser("SEARCH", "https://m.youtube.com/results?search_query=" + Uri.encode(query))
    }

    private fun openPlayer(videoId: String, isShort: Boolean = false) {
        RecentStore.add(this, videoId)
        refreshRecents()
        startActivity(Intent(this, PlayerActivity::class.java).apply {
            putExtra("video_id", videoId)
            putExtra("is_short", isShort)
        })
    }

    private fun handleIncoming(incoming: Intent?): Boolean {
        if (incoming == null) return false
        val input = incoming.dataString ?: incoming.getStringExtra(Intent.EXTRA_TEXT)
        val query = incoming.getStringExtra("query")?.takeIf { it.isNotBlank() }
        val id = VideoId.extract(input)
        if (id != null) {
            openPlayer(id, input?.contains("/shorts/") == true)
            return true
        }
        if (query != null) {
            searchBar.setText(query)
            doSearch(query)
            return true
        }
        if (!input.isNullOrBlank()) {
            searchBar.setText(input)
            doSearch(input)
            return true
        }
        return false
    }

    private fun startVoiceSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Search YouTube")
        }
        try {
            startActivityForResult(intent, VOICE_REQUEST)
        } catch (e: Exception) {
            Toast.makeText(this, "Voice search unavailable", Toast.LENGTH_SHORT).show()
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
        updateClock()
        refreshRecents()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!handleIncoming(intent)) showHome()
    }

    override fun onBackPressed() {
        if (browsing) {
            if (webView.canGoBack()) webView.goBack() else showHome()
        } else {
            super.onBackPressed()
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchBar.windowToken, 0)
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            cornerRadius = dp(radius).toFloat()
            setColor(color)
        }

    private fun tv(s: String, size: Float, color: Int): TextView = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        includeFontPadding = false
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    companion object {
        private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
    }
}
