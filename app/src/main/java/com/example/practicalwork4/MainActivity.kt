package com.example.practicalwork4

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private var submittedName: String? = null
    private var submittedMood = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.screen)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, keyboard.bottom))
            insets
        }
        ViewCompat.requestApplyInsets(root)

        val nameInput = findViewById<EditText>(R.id.editTextName)
        val moodInput = findViewById<EditText>(R.id.editTextMood)
        submittedName = savedInstanceState?.getString("submittedName")
        submittedMood = savedInstanceState?.getString("submittedMood").orEmpty()
        renderGreeting()
        findViewById<ImageButton>(R.id.imageButton).setOnClickListener {
            submittedName = nameInput.text.toString().trim()
            submittedMood = moodInput.text.toString().trim()
            renderGreeting()
            getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(root.windowToken, 0)
            root.requestFocus()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("submittedName", submittedName)
        outState.putString("submittedMood", submittedMood)
        super.onSaveInstanceState(outState)
    }

    private fun renderGreeting() {
        val name = submittedName ?: return
        val mood = submittedMood.lowercase()
        val (illustration, description) = when {
            mood.contains("неплох") -> R.drawable.mood_good to R.string.mood_good_description
            listOf("плох", "груст", "устал", "bad", "sad", "not good").any(mood::contains) ->
                R.drawable.mood_bad to R.string.mood_bad_description
            listOf("хорош", "отлич", "рад", "good", "happy", "great").any(mood::contains) ->
                R.drawable.mood_good to R.string.mood_good_description
            else -> R.drawable.mood_ok to R.string.mood_image_description
        }
        findViewById<TextView>(R.id.textView).text = if (name.isBlank()) {
            getString(R.string.hello_friend)
        } else {
            getString(R.string.hello_name, name)
        }
        findViewById<ImageView>(R.id.imageViewMood).apply {
            setImageResource(illustration)
            contentDescription = getString(description)
        }
    }
}
