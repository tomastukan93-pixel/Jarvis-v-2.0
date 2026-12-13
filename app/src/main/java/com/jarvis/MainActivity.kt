package com.jarvis

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.RecognizerIntent
import android.content.Intent
import android.widget.*
import android.graphics.Color
import java.util.Locale

class MainActivity : Activity() {

    private var tts: TextToSpeech? = null
    private lateinit var output: TextView
    private val requestCode = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) {
            tts?.language = Locale("sk", "SK")
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(25, 50, 25, 25)
        layout.setBackgroundColor(Color.rgb(5, 12, 30))

        val title = TextView(this)
        title.text = "J.A.R.V.I.S. 2.0"
        title.textSize = 30f
        title.setTextColor(Color.CYAN)
        layout.addView(title)

        output = TextView(this)
        output.text = "Systém pripravený."
        output.textSize = 18f
        output.setTextColor(Color.WHITE)
        layout.addView(output)

        val input = EditText(this)
        input.hint = "Napíš správu..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.GRAY)
        layout.addView(input)

        val send = Button(this)
        send.text = "ODOSLAŤ"
        layout.addView(send)

        send.setOnClickListener {
            val message = input.text.toString()
            output.text = "Používateľ: $message\nJARVIS: Systém prijal správu."
            tts?.speak("Systém prijal správu.", TextToSpeech.QUEUE_FLUSH, null, "jarvis")
            input.text.clear()
        }

        val voice = Button(this)
        voice.text = "🎤 HLASOVÉ OVLÁDANIE"
        layout.addView(voice)

        voice.setOnClickListener {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "sk-SK")
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            startActivityForResult(intent, requestCode)
        }

        setContentView(layout)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == this.requestCode && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )
            output.text = "Používateľ: ${result?.firstOrNull() ?: ""}"
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}