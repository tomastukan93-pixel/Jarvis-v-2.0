package sk.jarvis.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var output: TextView
    private lateinit var input: EditText
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(5, 12, 28)
        window.navigationBarColor = android.graphics.Color.rgb(5, 12, 28)
        tts = TextToSpeech(this, this)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 20)
            setBackgroundColor(android.graphics.Color.rgb(5, 12, 28))
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S. 2.0"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.rgb(70, 190, 255))
        }
        root.addView(title, LinearLayout.LayoutParams(-1, 64))

        val eye = TextView(this).apply {
            text = "◉"
            textSize = 76f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.rgb(40, 170, 255))
        }
        root.addView(eye, LinearLayout.LayoutParams(-1, 125))

        output = TextView(this).apply {
            text = "Systém pripravený. Dobrý deň.\n\nHlasové ovládanie funguje iba po stlačení tlačidla a počas otvorenej aplikácie."
            textSize = 16f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(14, 14, 14, 14)
        }
        val scroll = ScrollView(this).apply {
            addView(output)
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        input = EditText(this).apply {
            hint = "Napíš správu pre JARVIS..."
            setHintTextColor(android.graphics.Color.LTGRAY)
            setTextColor(android.graphics.Color.WHITE)
            setSingleLine(true)
        }
        root.addView(input, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))

        val send = Button(this).apply {
            text = "ODOSLAŤ"
            setOnClickListener {
                val message = input.text.toString().trim()
                if (message.isNotEmpty()) {
                    addLine("TY: $message")
                    respond(message)
                    input.text.clear()
                }
            }
        }
        root.addView(send, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))

        val listen = Button(this).apply {
            text = "🎙 HOVORIŤ S JARVISOM"
            setOnClickListener { startListening() }
        }
        root.addView(listen, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))

        setContentView(root)
    }

    private fun addLine(line: String) {
        output.append("\n\n$line")
    }

    private fun respond(message: String) {
        val lower = message.lowercase(Locale.ROOT)
        val answer = when {
            "ahoj" in lower || "čau" in lower -> "Dobrý deň. Som JARVIS 2.0. Ako vám môžem pomôcť?"
            "ako sa máš" in lower -> "Ďakujem za opýtanie. Všetky systémy sú pripravené."
            "čas" in lower -> "Presný aktuálny čas zatiaľ nemám pripojený."
            "pomoc" in lower -> "Môžete mi napísať správu alebo stlačiť tlačidlo hlasového ovládania."
            else -> "Rozumiem. Zatiaľ používam základný lokálny režim. Online AI odpovede ešte nie sú pripojené."
        }
        addLine("JARVIS: $answer")
        speak(answer)
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            addLine("JARVIS: Rozpoznávanie hlasu nie je v tomto zariadení dostupné.")
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            return
        }
        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            speechRecognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { addLine("JARVIS: Počúvam...") }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) { addLine("JARVIS: Hlas sa nepodarilo rozpoznať. Skúste znova.") }
                override fun onResults(results: Bundle?) {
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        addLine("TY (hlas): $spoken")
                        respond(spoken)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "sk-SK")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Hovor na JARVIS")
        }
        speechRecognizer?.startListening(intent)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("sk", "SK")
        }
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
