package com.masum.youtube

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsActivity : AppCompatActivity() {

    private val PREFS = "yt_prefs"
    private val accent = Color.rgb(255, 92, 0)
    private val bg = Color.rgb(12, 13, 15)
    private val card = Color.rgb(31, 33, 38)
    private val cardAlt = Color.rgb(42, 45, 52)
    private val text = Color.rgb(245, 246, 248)
    private val muted = Color.rgb(158, 163, 174)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        root.addView(statusBar(), LinearLayout.LayoutParams(MATCH, dp(22)))
        root.addView(header(), LinearLayout.LayoutParams(MATCH, dp(42)))

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))
        }
        body.addView(label("PLAYBACK"))
        body.addView(toggleRow(prefs, "autoplay", "Autoplay", true))
        body.addView(toggleRow(prefs, "autonext", "Autoplay next", true))
        body.addView(toggleRow(prefs, "datasaver", "Data saver", false))
        body.addView(label("STORAGE").apply { setPadding(0, dp(14), 0, dp(5)) })

        val clear = actionRow("Clear history and cache") {
            cacheDir?.deleteRecursively()
            prefs.edit().remove("history").apply()
            Toast.makeText(this, "History and cache cleared", Toast.LENGTH_SHORT).show()
        }
        body.addView(clear, LinearLayout.LayoutParams(MATCH, dp(46)))

        val scroll = ScrollView(this).apply { addView(body) }
        root.addView(scroll, LinearLayout.LayoutParams(MATCH, 0, 1f))
        root.addView(softBar(), LinearLayout.LayoutParams(MATCH, dp(28)))
        setContentView(root)
    }

    private fun statusBar(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(dp(7), 0, dp(7), 0)
        }
        bar.addView(TextView(this).apply {
            text = "▂▄▆"; textSize = 10f; setTextColor(accent)
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(TextView(this).apply {
            text = "SETTINGS"; textSize = 10f; gravity = Gravity.CENTER; setTextColor(this@SettingsActivity.text)
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(TextView(this).apply {
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            textSize = 9f; gravity = Gravity.END or Gravity.CENTER_VERTICAL; setTextColor(muted)
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        return bar
    }

    private fun header(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(card)
            setPadding(dp(4), 0, dp(4), 0)
        }
        bar.addView(TextView(this).apply {
            text = "‹"; textSize = 28f; gravity = Gravity.CENTER; setTextColor(this@SettingsActivity.text)
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(dp(40), MATCH))
        bar.addView(TextView(this).apply {
            text = "SETTINGS"; textSize = 14f; gravity = Gravity.CENTER; setTextColor(this@SettingsActivity.text)
            setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD)); letterSpacing = 0.08f
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(View(this), LinearLayout.LayoutParams(dp(40), MATCH))
        return bar
    }

    private fun label(s: String): TextView = TextView(this).apply {
        text = s; textSize = 9f; setTextColor(muted)
        setTypeface(null, Typeface.BOLD); letterSpacing = 0.15f
        setPadding(dp(2), 0, 0, dp(5))
    }

    private fun toggleRow(prefs: android.content.SharedPreferences, key: String, title: String, def: Boolean): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(card)
            setPadding(dp(9), 0, dp(8), 0)
            isFocusable = true
        }
        row.addView(TextView(this).apply {
            text = title; textSize = 12f; setTextColor(this@SettingsActivity.text)
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        val cb = CheckBox(this).apply {
            isChecked = prefs.getBoolean(key, def)
            buttonTintList = android.content.res.ColorStateList.valueOf(accent)
            setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean(key, v).apply() }
        }
        row.addView(cb, LinearLayout.LayoutParams(WRAP, MATCH))
        row.setOnClickListener { cb.isChecked = !cb.isChecked }
        row.onFocusChangeListener = View.OnFocusChangeListener { v, focused ->
            v.background = rounded(if (focused) accent else card)
        }
        return row.also {
            it.layoutParams = LinearLayout.LayoutParams(MATCH, dp(46)).apply { bottomMargin = dp(4) }
        }
    }

    private fun actionRow(title: String, action: () -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(card)
            setPadding(dp(9), 0, dp(8), 0)
            isFocusable = true
            isClickable = true
            setOnClickListener { action() }
            addView(TextView(this@SettingsActivity).apply {
                text = title; textSize = 12f; setTextColor(this@SettingsActivity.text)
            }, LinearLayout.LayoutParams(0, MATCH, 1f))
            addView(TextView(this@SettingsActivity).apply {
                text = "›"; textSize = 21f; setTextColor(muted); gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(WRAP, MATCH))
        }
    }

    private fun softBar(): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.rgb(5, 6, 8))
        }
        bar.addView(TextView(this).apply {
            text = "SELECT"; textSize = 10f; gravity = Gravity.CENTER; setTextColor(this@SettingsActivity.text)
            setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD))
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        bar.addView(TextView(this).apply {
            text = "BACK"; textSize = 10f; gravity = Gravity.CENTER; setTextColor(this@SettingsActivity.text)
            setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD))
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(0, MATCH, 1f))
        return bar
    }

    private fun rounded(color: Int): GradientDrawable = GradientDrawable().apply {
        cornerRadius = dp(4).toFloat(); setColor(color)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    companion object {
        private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
    }
}
