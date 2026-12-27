package com.masum.youtube

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class LiveActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var statusText: TextView
    private lateinit var chatText: TextView
    private lateinit var scroll: ScrollView
    private lateinit var talkButton: Button
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var isBusy = false

    private val history = JSONArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildInterface()
        requestMicrophone()
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            Toast.makeText(this, "বাংলা ভয়েস ইঞ্জিন চালু করা যায়নি", Toast.LENGTH_LONG).show()
            return
        }
        val engine = tts ?: return
        var result = engine.setLanguage(Locale("bn", "BD"))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            result = engine.setLanguage(Locale("bn", "IN"))
        }
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.US)
        }
        engine.setSpeechRate(0.95f)
        engine.setPitch(1.08f)
        ttsReady = true
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(28), dp(18), dp(18))
            setBackgroundColor(Color.rgb(10, 12, 18))
        }

        val title = TextView(this).apply {
            text = "Masum Voice"
            setTextColor(Color.WHITE)
            textSize = 28f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        root.addView(title)

        statusText = TextView(this).apply {
            text = if (BuildConfig.PROXY_URL.isBlank()) "Proxy URL সেট করা নেই" else "প্রস্তুত—বাটনে চাপুন"
            setTextColor(Color.rgb(157, 180, 255))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(12))
        }
        root.addView(statusText)

        scroll = ScrollView(this).apply { isFillViewport = true }
        chatText = TextView(this).apply {
            text = "কোনো API key লাগবে না। মাইক পারমিশন দিন, তারপর কথা বলুন।\n\n"
            setTextColor(Color.rgb(232, 234, 242))
            textSize = 16f
            setTextIsSelectable(true)
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        scroll.addView(chatText)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        talkButton = Button(this).apply {
            text = "🎙 কথা বলা শুরু করুন"
            isAllCaps = false
            textSize = 16f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setBackgroundColor(Color.rgb(76, 110, 245))
            setOnClickListener { startListening() }
        }
        root.addView(talkButton, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(56)))

        setContentView(root)
    }

    private fun requestMicrophone() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 201)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 201 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            statusText.text = "প্রস্তুত—বাটনে চাপুন"
        } else if (requestCode == 201) {
            statusText.text = "মাইক পারমিশন ছাড়া কথা বলা যাবে না"
        }
    }

    private fun startListening() {
        if (isBusy) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestMicrophone()
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "বাংলায় বলুন…")
        }
        try {
            startActivityForResult(intent, 77)
        } catch (_: Exception) {
            Toast.makeText(this, "এই ডিভাইসে ভয়েস রেকগনিশন পাওয়া যায়নি", Toast.LENGTH_LONG).show()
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

    private fun sendPrompt(prompt: String) {
        if (isBusy) return
        if (BuildConfig.PROXY_URL.isBlank()) {
            appendLine("সিস্টেম: Proxy URL সেট করা নেই।")
            return
        }
        appendLine("আপনি: $prompt")
        statusText.text = "উত্তর তৈরি হচ্ছে…"
        isBusy = true
        talkButton.isEnabled = false
        history.put(JSONObject().put("role", "user").put("content", prompt))

        Thread {
            try {
                val reply = callGemini()
                history.put(JSONObject().put("role", "assistant").put("content", reply))
                runOnUiThread {
                    appendLine("সহকারী: $reply")
                    statusText.text = "উত্তর দিচ্ছি…"
                    speakFemale(reply)
                    isBusy = false
                    talkButton.isEnabled = true
                }
            } catch (error: Exception) {
                runOnUiThread {
                    appendLine("ত্রুটি: ${error.message ?: "উত্তর তৈরি করা যায়নি"}")
                    statusText.text = "উত্তর তৈরি ব্যর্থ হয়েছে"
                    isBusy = false
                    talkButton.isEnabled = true
                }
            }
        }.start()
    }

    private fun callGemini(): String {
        val connection = URL(BuildConfig.PROXY_URL).openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.connectTimeout = 15000
        connection.readTimeout = 60000
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        if (BuildConfig.PROXY_TOKEN.isNotBlank()) {
            connection.setRequestProperty("X-App-Token", BuildConfig.PROXY_TOKEN)
        }
        return try {
            val body = JSONObject().put("prompt", buildPrompt()).toString()
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = JSONObject(raw)
            if (code !in 200..299) {
                throw IllegalStateException(json.optString("error", "Proxy HTTP $code"))
            }
            val reply = json.optString("reply").trim()
            if (reply.isBlank()) throw IllegalStateException("Gemini থেকে উত্তর পাওয়া যায়নি")
            reply
        } finally {
            connection.disconnect()
        }
    }

    private fun buildPrompt(): String {
        val prompt = StringBuilder()
        prompt.append("তুমি মাসুম, একটি বাংলা ভয়েস সহকারী। সহজ, সংক্ষিপ্ত ও স্বাভাবিক বাংলায় উত্তর দাও। ")
        prompt.append("যদি জিজ্ঞেস করা হয় তোমার নাম কী, বলবে: আমার নাম মাসুম।\n\n")
        val start = maxOf(0, history.length() - 8)
        for (i in start until history.length()) {
            val item = history.getJSONObject(i)
            val role = if (item.optString("role") == "user") "ব্যবহারকারী" else "সহকারী"
            prompt.append(role).append(": ").append(item.optString("content")).append("\n")
        }
        prompt.append("সহকারী:")
        return prompt.toString()
    }

    private fun speakFemale(text: String) {
        val engine = tts
        if (engine == null || !ttsReady) {
            statusText.text = "ভয়েস ইঞ্জিন এখনো প্রস্তুত নয়"
            Toast.makeText(this, "একটু পরে আবার চেষ্টা করুন", Toast.LENGTH_SHORT).show()
            return
        }
        val clean = text.trim()
        if (clean.isBlank()) return
        statusText.text = "উত্তর শোনানো হচ্ছে…"
        engine.speak(clean.take(3500), TextToSpeech.QUEUE_FLUSH, null, "masum_bn_reply")
    }

    private fun appendLine(line: String) {
        chatText.append(line + "\n\n")
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
