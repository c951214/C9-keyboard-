package com.c9keyboard.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.media.MediaPlayer
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences(C9KeyboardService.PREFS, Context.MODE_PRIVATE) }
    private var video: VideoView? = null
    private var muted = true
    private var mediaPlayer: MediaPlayer? = null
    private var panel: LinearLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        video = VideoView(this).apply {
            setVideoURI(Uri.parse("android.resource://$packageName/${R.raw.c9_panel_video}"))
            setOnPreparedListener { mp -> mediaPlayer = mp; mp.isLooping = true; mp.setVolume(0f, 0f); start() }
        }
        root.addView(video, FrameLayout.LayoutParams(-1, -1))

        val shade = View(this).apply { setBackgroundColor(0x77051020.toInt()) }
        root.addView(shade, FrameLayout.LayoutParams(-1, -1))

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(24))
        }
        scroll.addView(content)
        root.addView(scroll, FrameLayout.LayoutParams(-1, -1))

        val title = TextView(this).apply {
            text = "C9 KEYBOARD"; textSize = 28f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); setShadowLayer(8f, 0f, 2f, Color.BLACK)
        }
        content.addView(title, fullWrap())
        val subtitle = TextView(this).apply {
            text = "SMART TYPING PANEL"; textSize = 13f; gravity = Gravity.CENTER
            setTextColor(Color.rgb(100, 190, 255)); setPadding(0, dp(4), 0, dp(18))
        }
        content.addView(subtitle, fullWrap())

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xD9102035.toInt()); cornerRadius = dp(18).toFloat()
                setStroke(dp(1), Color.rgb(40, 145, 240))
            }
        }
        content.addView(card, fullWrap())
        panel = card

        card.addView(label("VIDEO PANEL • LOOPING BACKGROUND", 14f, true))
        card.addView(label("Your supplied video plays behind this C9 control panel.", 12f, false))
        card.addView(actionButton("Sound: OFF  •  Tap to turn ON") { toggleSound(it) })
        card.addView(actionButton("Enable C9 Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        card.addView(actionButton("Choose C9 Keyboard") {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })
        card.addView(label("QUICK MESSAGE", 16f, true))
        val message = EditText(this).apply {
            setText(prefs.getString(C9KeyboardService.KEY_MESSAGE, "Hello!"))
            hint = "Write your quick message"; minLines = 2; setTextColor(Color.WHITE)
            setHintTextColor(0xFFB8C7D8.toInt()); setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(0xFF203A56.toInt())
        }
        card.addView(message, fullWrap())
        card.addView(actionButton("Save Quick Message") {
            prefs.edit().putString(C9KeyboardService.KEY_MESSAGE, message.text.toString()).apply()
            Toast.makeText(this, "Quick message saved", Toast.LENGTH_SHORT).show()
        })
        card.addView(label("AUTO NUMBER COMPLETION LIMIT", 15f, true))
        val limit = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(prefs.getInt("number_limit", 4).toString()); hint = "Digits before completion"
            setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(0xFF203A56.toInt())
        }
        card.addView(limit, fullWrap())
        card.addView(actionButton("Save Number Limit") {
            val v = limit.text.toString().toIntOrNull()?.coerceIn(1, 18) ?: 4
            prefs.edit().putInt("number_limit", v).apply(); limit.setText(v.toString())
            Toast.makeText(this, "Number limit saved: $v", Toast.LENGTH_SHORT).show()
        })
        card.addView(label("TYPING DELAY (MILLISECONDS)", 15f, true))
        val delay = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(prefs.getInt(C9KeyboardService.KEY_DELAY, 250).toString())
            setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(0xFF203A56.toInt())
        }
        card.addView(delay, fullWrap())
        card.addView(actionButton("Save Typing Delay") {
            val v = delay.text.toString().toIntOrNull()?.coerceIn(50, 3000) ?: 250
            prefs.edit().putInt(C9KeyboardService.KEY_DELAY, v).apply(); delay.setText(v.toString())
        })
        card.addView(label("AUTO WORDS / AUTO NUMBERS", 16f, true))
        card.addView(label("The keyboard can insert text into the focused field. A number limit is saved here for the keyboard logic. The target app's Send button must still be tapped by the user; Android does not permit a third-party keyboard to silently send chat messages in every app.", 12f, false))
        card.addView(actionButton("Open Keyboard Preview") {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })
        card.addView(label("C9 Keyboard • User-controlled typing", 11f, false))
        setContentView(root)
    }

    private fun toggleSound(button: Button) {
        muted = !muted
        mediaPlayer?.setVolume(if (muted) 0f else 1f, if (muted) 0f else 1f)
        button.text = if (muted) "Sound: OFF  •  Tap to turn ON" else "Sound: ON  •  Tap to mute"
    }

    private fun label(value: String, size: Float, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(Color.WHITE); setPadding(0, dp(9), 0, dp(7))
        if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
    }
    private fun actionButton(value: String, action: (Button) -> Unit) = Button(this).apply {
        text = value; isAllCaps = false; setTextColor(Color.WHITE)
        setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(18, 91, 157)))
        setOnClickListener { action(this) }
    }
    private fun fullWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
        bottomMargin = dp(7)
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
