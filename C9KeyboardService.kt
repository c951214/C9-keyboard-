package com.c9keyboard.app

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class C9KeyboardService : InputMethodService() {
    companion object {
        const val PREFS = "c9_keyboard_prefs"
        const val KEY_MESSAGE = "quick_message"
        const val KEY_DELAY = "typing_delay"
    }
    private val handler = Handler(Looper.getMainLooper())
    private var typing = false
    private var position = 0
    private var message = ""
    private var status: TextView? = null
    private var startButton: Button? = null
    private val typeTask = object : Runnable {
        override fun run() {
            if (!typing) return
            val ic: InputConnection = currentInputConnection ?: run { stopTyping("No active text field"); return }
            if (position >= message.length) { stopTyping("Finished"); return }
            ic.commitText(message[position].toString(), 1)
            position++
            val delay = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(KEY_DELAY, 250).coerceIn(50, 3000)
            handler.postDelayed(this, delay.toLong())
        }
    }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 8, 8, 8)
            setBackgroundColor(Color.rgb(7, 20, 38))
        }
        val header = TextView(this).apply {
            text = "C9 KEYBOARD"; textSize = 18f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(40, 155, 255)); setPadding(8, 8, 8, 8)
        }
        root.addView(header)
        status = TextView(this).apply { text = "Ready"; setTextColor(Color.WHITE); setPadding(8, 4, 8, 8) }
        root.addView(status)
        val row1 = LinearLayout(this)
        listOf("QWERTY", "123", "⌫", "↵").forEach { label ->
            row1.addView(key(label) {
                when (label) {
                    "123" -> status?.text = "Use number row below or your device layout"
                    "⌫" -> currentInputConnection?.deleteSurroundingText(1, 0)
                    "↵" -> currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER))
                    else -> status?.text = "C9 Keyboard is ready"
                }
            }, weight())
        }
        root.addView(row1)
        val rows = listOf("1234567890", "qwertyuiop", "asdfghjkl", "zxcvbnm")
        rows.forEach { chars ->
            val row = LinearLayout(this)
            chars.forEach { ch -> row.addView(key(ch.toString()) { currentInputConnection?.commitText(ch.toString(), 1) }, weight()) }
            root.addView(row)
        }
        val bottom = LinearLayout(this)
        bottom.addView(key("Space") { currentInputConnection?.commitText(" ", 1) }, LinearLayout.LayoutParams(0, dp(48), 2f))
        bottom.addView(key("Auto Type") { startTyping() }, LinearLayout.LayoutParams(0, dp(48), 1.5f).also { })
        bottom.addView(key("Stop") { stopTyping("Stopped") }, LinearLayout.LayoutParams(0, dp(48), 1f))
        root.addView(bottom)
        return root
    }

    private fun weight() = LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(2, 2, 2, 2) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun key(label: String, action: () -> Unit) = Button(this).apply {
        text = label; textSize = 13f; isAllCaps = false
        setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(23, 55, 88))
        setPadding(2, 0, 2, 0); setOnClickListener { action() }
    }
    private fun startTyping() {
        message = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_MESSAGE, "") ?: ""
        if (message.isBlank()) { status?.text = "Save a message in C9 Keyboard app first"; return }
        if (currentInputConnection == null) { status?.text = "Tap a text field first"; return }
        typing = true; position = 0; status?.text = "Typing…"
        handler.removeCallbacks(typeTask); handler.post(typeTask)
    }
    private fun stopTyping(label: String) {
        typing = false; handler.removeCallbacks(typeTask); status?.text = label
    }
    override fun onFinishInput() { stopTyping("Ready"); super.onFinishInput() }
    override fun onDestroy() { stopTyping("Closed"); super.onDestroy() }
}
