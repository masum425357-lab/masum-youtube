package com.masum.youtube

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private val PREFS = "yt_prefs"
    private lateinit var chatText: TextView
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText
    private lateinit var sendButton: Button
    private lateinit var statusText: TextView
    private var tts: TextToSpeech? = null
    private var isSending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildInterface()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("bn", "BD"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.US)
            }
        }
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(18))
            setBackgroundColor(Color.rgb(10, 12, 18))
        }

        val title = TextView(this).apply {
            text = "Gemini বাংলা"
            setTextColor(Color.WHITE)
            textSize = 27f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        root.addView(title)

        statusText = TextView(this).apply {
            text = "Gemini-এর সঙ্গে কথা বলুন"
            setTextColor(Color.rgb(157, 180, 255))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, dp(3), 0, dp(12))
        }
        root.addView(statusText)

        scroll = ScrollView(this).apply { isFillViewport = true }
        chatText = TextView(this).apply {
            text = "লিখে বা মাইকে বলে প্রশ্ন করুন।\n\n"
            setTextColor(Color.rgb(232, 234, 242))
            textSize = 16f
            setTextIsSelectable(true)
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(dp(6), dp(8), dp(6), dp(8))
        }
        scroll.addView(chatText)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        input = EditText(this).apply {
            hint = "Gemini-কে কিছু লিখুন…"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.rgb(130, 137, 155))
            textSize = 16f
            setSingleLine(false)
            maxLines = 4
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.rgb(27, 31, 44))
                setStroke(dp(1), Color.rgb(58, 66, 90))
            }
        }

        sendButton = Button(this).apply {
            text = "পাঠান"
            isAllCaps = false
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.rgb(76, 110, 245))
            }
            setOnClickListener { sendPrompt(input.text.toString()) }
        }

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        inputRow.addView(input, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { rightMargin = dp(8) })
        inputRow.addView(sendButton, LinearLayout.LayoutParams(dp(88), dp(52)))
        root.addView(inputRow)

        val voiceButton = Button(this).apply {
            text = "🎙 কথা বলুন"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.rgb(45, 51, 70))
            }
            setOnClickListener { startVoiceInput() }
        }
        root.addView(voiceButton, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(50)))

        val proxyButton = Button(this).apply {
            text = "⚙ Proxy সেটিংস"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.rgb(35, 40, 56))
            }
            setOnClickListener { showProxySettings() }
        }
        root.addView(proxyButton, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(46)))

        setContentView(root)
    }

    private fun showProxySettings() {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), 0)
        }
        val urlInput = EditText(this).apply {
            hint = "https://your-worker.workers.dev"
            setText(prefs.getString("proxy_url", "").orEmpty())
            setSingleLine(true)
        }
        val tokenInput = EditText(this).apply {
            hint = "App token (ঐচ্ছিক)"
            setText(prefs.getString("proxy_token", "").orEmpty())
            setSingleLine(true)
        }
        box.addView(TextView(this).apply { text = "Worker URL"; setTextColor(Color.DKGRAY) })
        box.addView(urlInput)
        box.addView(TextView(this).apply { text = "App token"; setTextColor(Color.DKGRAY); setPadding(0, dp(10), 0, 0) })
        box.addView(tokenInput)

        AlertDialog.Builder(this)
            .setTitle("Proxy সেটিংস")
            .setView(box)
            .setPositiveButton("সেভ") { _, _ ->
                var url = urlInput.text.toString().trim()
                if (url.isNotEmpty() && !url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://$url"
                }
                prefs.edit()
                    .putString("proxy_url", url.trimEnd('/'))
                    .putString("proxy_token", tokenInput.text.toString().trim())
                    .apply()
                Toast.makeText(this, "Proxy সেটিংস সেভ হয়েছে", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun configuredProxyUrl(): String {
        val saved = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString("proxy_url", "").orEmpty().trim()
        return saved.ifBlank { BuildConfig.PROXY_URL.trim() }
    }

    private fun configuredProxyToken(): String {
        val saved = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getString("proxy_token", "").orEmpty().trim()
        return saved.ifBlank { BuildConfig.PROXY_TOKEN.trim() }
    }

    private fun sendPrompt(raw: String) {
        val prompt = raw.trim()
        if (prompt.isEmpty() || isSending) return
        if (configuredProxyUrl().isBlank()) {
            Toast.makeText(this, "আগে Proxy URL সেট করুন", Toast.LENGTH_LONG).show()
            showProxySettings()
            return
        }

        appendLine("আপনি: $prompt")
        input.setText("")
        isSending = true
        sendButton.isEnabled = false
        statusText.text = "Gemini ভাবছে…"

        Thread {
            try {
                val reply = callGemini(prompt)
                runOnUiThread {
                    appendLine("Gemini: $reply")
                    statusText.text = "উত্তর পাওয়া গেছে"
                    isSending = false
                    sendButton.isEnabled = true
                    tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "gemini_reply")
                }
            } catch (error: Exception) {
                runOnUiThread {
                    appendLine("ত্রুটি: ${error.message ?: "সংযোগ করা যায়নি"}")
                    statusText.text = "সংযোগ ব্যর্থ হয়েছে"
                    isSending = false
                    sendButton.isEnabled = true
                }
            }
        }.start()
    }

    private fun callGemini(prompt: String): String {
        val proxyUrl = configuredProxyUrl()
        if (proxyUrl.isBlank()) {
            throw IllegalStateException("Proxy URL সেট করা হয়নি। Proxy সেটিংসে Worker URL দিন।")
        }

        val connection = URL(proxyUrl).openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.connectTimeout = 30000
        connection.readTimeout = 60000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        val proxyToken = configuredProxyToken()
        if (proxyToken.isNotBlank()) {
            connection.setRequestProperty("X-App-Token", proxyToken)
        }

        val payload = JSONObject().put("prompt", prompt)
        connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }

        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

        if (code !in 200..299) {
            val message = try {
                JSONObject(raw).optString("error", "HTTP $code")
            } catch (_: Exception) {
                "HTTP $code"
            }
            throw IllegalStateException(message)
        }

        val reply = try {
            JSONObject(raw).optString("reply").trim()
        } catch (_: Exception) {
            ""
        }
        return reply.ifBlank { "Gemini থেকে কোনো উত্তর পাওয়া যায়নি।" }
    }

    private fun startVoiceInput() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 91)
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Gemini-কে কী বলবেন?")
        }
        try {
            startActivityForResult(intent, 77)
        } catch (_: Exception) {
            Toast.makeText(this, "এই ডিভাইসে ভয়েস ইনপুট পাওয়া যায়নি", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 77 && resultCode == RESULT_OK) {
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!text.isNullOrBlank()) sendPrompt(text)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 91 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startVoiceInput()
        }
    }

    private fun appendLine(line: String) {
        chatText.append(line + "\n\n")
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
