package com.example.civicissue

import android.content.Intent
import android.os.*
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class ChatbotActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var input: EditText
    private lateinit var sendBtn: Button
    private lateinit var micBtn: ImageView

    private val list = ArrayList<ChatMessage>()
    private lateinit var adapter: ChatAdapter

    private lateinit var tts: TextToSpeech
    private var isTtsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chatbot)

        recycler = findViewById(R.id.chatRecycler)
        input = findViewById(R.id.messageInput)
        sendBtn = findViewById(R.id.sendBtn)
        micBtn = findViewById(R.id.micBtn)

        adapter = ChatAdapter(list)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // 🔊 TTS INIT
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts.setLanguage(Locale.ENGLISH)
                if (result != TextToSpeech.LANG_NOT_SUPPORTED) {
                    isTtsReady = true
                    tts.setSpeechRate(1.3f)
                    tts.setPitch(0.8f)
                }
            }
        }

        // 🎯 INTRO MESSAGE
        val welcome = "Hello 👋. I am Civic Connect chatbot 🤖. I can help you with electricity ⚡, water 💧, road 🛣, garbage 🗑, police 🚓, and medical emergencies 🚑. You can also report your issue directly in the app 📱 for faster resolution. Please tell me your issue."

        list.add(ChatMessage(welcome, false, getTime()))
        adapter.notifyDataSetChanged()
        speakRobotEcho(welcome)

        // 📩 SEND MESSAGE
        sendBtn.setOnClickListener {

            val userMsg = input.text.toString().trim()

            if (userMsg.isNotEmpty()) {

                list.add(ChatMessage(userMsg, true, getTime()))
                adapter.notifyDataSetChanged()
                recycler.scrollToPosition(list.size - 1)

                input.setText("")

                list.add(ChatMessage("Processing...", false, ""))
                adapter.notifyDataSetChanged()

                Handler(Looper.getMainLooper()).postDelayed({

                    if (list.isNotEmpty()) list.removeAt(list.size - 1)

                    val reply = getBotReply(userMsg)

                    list.add(ChatMessage(reply, false, getTime()))
                    adapter.notifyDataSetChanged()
                    recycler.scrollToPosition(list.size - 1)

                    speakRobotEcho(reply)

                }, 1000)
            }
        }

        // 🎤 VOICE INPUT
        micBtn.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            startActivityForResult(intent, 100)
        }
    }

    // 🤖 ROBOT + ECHO VOICE
    private fun speakRobotEcho(text: String) {

        if (!isTtsReady) return

        tts.stop()

        tts.setPitch(0.8f)
        tts.setSpeechRate(1.3f)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)

        Handler(Looper.getMainLooper()).postDelayed({
            tts.setPitch(0.7f)
            tts.setSpeechRate(1.1f)
            tts.speak(text, TextToSpeech.QUEUE_ADD, null, null)
        }, 400)
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)

        if (req == 100 && res == RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            input.setText(result?.getOrNull(0) ?: "")
        }
    }

    private fun getTime(): String {
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
    }

    // 🤖 BOT LOGIC (CLICKABLE NUMBERS)
    private fun getBotReply(msg: String): String {

        val text = msg.lowercase()

        return when {

            text.contains("electric") -> {
                "⚡ Electricity issue detected. If you are facing power cuts or voltage problems, contact the electricity department at 1912 📞. You can also report this issue directly in the app 📱 by uploading image and location for faster resolution."
            }

            text.contains("water") -> {
                "💧 Water issue detected. For leakage or low supply, contact the water department at 1916 📞. You can also report the issue in the app 📱 with proper details for quick response."
            }

            text.contains("road") -> {
                "🛣 Road issue detected. For potholes or damaged roads, contact road department at 1800180 📞. Upload image and location in the app 📱 for faster repair."
            }

            text.contains("garbage") -> {
                "🗑 Garbage issue detected. Contact sanitation department at 155304 📞. You can also report the issue in the app 📱 for faster cleaning."
            }

            text.contains("police") -> {
                "🚓 Emergency detected. Contact police immediately at 100 📞."
            }

            text.contains("ambulance") || text.contains("medical") -> {
                "🚑 Medical emergency detected. Call ambulance service at 102 📞."
            }

            text.contains("hello") || text.contains("hi") -> {
                "Hello 👋. I am Civic Connect chatbot 🤖. Please tell me your issue. You can also report it in the app 📱."
            }

            else -> {
                "I am here to help with electricity ⚡, water 💧, road 🛣, garbage 🗑, police 🚓, or medical 🚑 issues. You can also report your issue directly in the app 📱."
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
    }
}