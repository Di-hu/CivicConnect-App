package com.example.civicissue

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.*

class AIActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private val list = ArrayList<AIModel>()
    private lateinit var adapter: AIAdapter
    private lateinit var tts: TextToSpeech
    private val REQ_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_aiactivity)

        val recycler = findViewById<RecyclerView>(R.id.recycler)
        val input = findViewById<EditText>(R.id.input)
        val sendBtn = findViewById<Button>(R.id.sendBtn)
        val voiceBtn = findViewById<Button>(R.id.voiceBtn)

        recycler.layoutManager = LinearLayoutManager(this)
        adapter = AIAdapter(list)
        recycler.adapter = adapter

        // 🔊 INIT TEXT TO SPEECH
        tts = TextToSpeech(this, this)

        // 🔥 SEND BUTTON
        sendBtn.setOnClickListener {

            val text = input.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            // USER MESSAGE
            list.add(AIModel(text, true))

            val sentiment = analyzeSentiment(text)
            val priority = detectPriority(text)

            val reply = generateSmartReply(text, sentiment, priority)

            // AI MESSAGE
            list.add(AIModel(reply, false))

            adapter.notifyDataSetChanged()
            recycler.scrollToPosition(list.size - 1)

            input.text.clear()

            // 🔊 SPEAK AI RESPONSE
            speakReply(reply)
        }

        // 🎤 VOICE INPUT
        voiceBtn.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...")

            startActivityForResult(intent, REQ_CODE)
        }
    }

    // 🔊 TTS INITIALIZATION
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {

            val result = tts.setLanguage(Locale.US)

            // 🔥 IMPROVED AI VOICE SETTINGS
            tts.setPitch(1.0f)        // natural tone
            tts.setSpeechRate(0.85f)  // slower & clearer

            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // fallback if needed
            }
        }
    }

    // 🔊 SPEAK FUNCTION
    private fun speakReply(text: String) {

        val cleanText = text
            .replace("\n", ". ")
            .replace("•", "")
            .replace("  ", " ")

        tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "AI_SPEECH")
    }

    // 🎤 VOICE RESULT
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQ_CODE && resultCode == Activity.RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            findViewById<EditText>(R.id.input).setText(result?.get(0))
        }
    }

    // 🔥 SMART AI RESPONSE (ADMIN LEVEL)
    private fun generateSmartReply(text: String, sentiment: String, priority: String): String {

        val suggestion = getSuggestion(priority)

        return """
Hello Admin,

The system has successfully analyzed the submitted complaint.

Complaint Summary:
"$text"

AI Analysis Report:

• Sentiment Detected: $sentiment  
This reflects the emotional tone of the user’s complaint.

• Priority Level: $priority  
This indicates the urgency and required response time.

Recommended Administrative Action:
$suggestion

Please ensure that appropriate actions are taken based on the priority classification to maintain service quality and public safety.

Thank you.
""".trimIndent()
    }

    // 🔥 SENTIMENT ANALYSIS
    private fun analyzeSentiment(text: String): String {
        val t = text.lowercase()
        return when {
            t.contains("bad") || t.contains("angry") || t.contains("worst") -> "Negative 😡"
            t.contains("good") || t.contains("thanks") -> "Positive 🙂"
            else -> "Neutral 😐"
        }
    }

    // 🔥 PRIORITY DETECTION
    private fun detectPriority(text: String): String {
        val t = text.lowercase()
        return when {
            t.contains("fire") || t.contains("danger") -> "HIGH 🔴"
            t.contains("urgent") -> "HIGH 🔴"
            t.contains("problem") -> "MEDIUM 🟡"
            else -> "LOW 🟢"
        }
    }

    // 🔥 ACTION SUGGESTION
    private fun getSuggestion(priority: String): String {
        return when {
            priority.contains("HIGH") ->
                "Immediate attention is required. Please dispatch emergency services or field staff as soon as possible."

            priority.contains("MEDIUM") ->
                "This issue should be scheduled and resolved within the next 24 hours."

            else ->
                "This issue can be handled based on availability and standard workflow."
        }
    }


    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}