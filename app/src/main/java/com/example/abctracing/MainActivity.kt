package com.example.abctracing

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.appcompat.app.AppCompatActivity
import com.example.abctracing.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val letters = ('A'..'Z').map { it.toString() }
    private var index = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                ttsReady = true
            }
        }

        binding.btnNext.setOnClickListener {
            index = (index + 1) % letters.size
            showLetter()
        }
        binding.btnPrev.setOnClickListener {
            index = (index - 1 + letters.size) % letters.size
            showLetter()
        }
        binding.btnClear.setOnClickListener { binding.tracingView.clearDrawing() }
        binding.btnPlay.setOnClickListener { playLetter() }

        showLetter()
    }

    private fun showLetter() {
        val letter = letters[index]
        binding.tvLetter.text = letter
        binding.tracingView.setLetter(letter)
        if (binding.chkAuto.isChecked) playLetter()
    }

    private fun playLetter() {
        binding.tracingView.animateLetter()
        if (ttsReady) {
            tts?.speak(letters[index], TextToSpeech.QUEUE_FLUSH, null, "letter")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
