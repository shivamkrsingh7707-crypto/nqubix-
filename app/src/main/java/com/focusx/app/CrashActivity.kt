package com.focusx.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class CrashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val trace = intent.getStringExtra("crash_trace") ?: "Unknown error"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 80, 40, 40)
            setBackgroundColor(0xFF0E1013.toInt())
        }

        val title = TextView(this).apply {
            text = "FocusX encountered an error"
            textSize = 20f
            setTextColor(0xFFFB7185.toInt())
        }

        val copyBtn = Button(this).apply {
            text = "Copy Error Log"
            setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("FocusX Crash", trace))
                Toast.makeText(this@CrashActivity, "Copied!", Toast.LENGTH_SHORT).show()
            }
        }

        val scroll = ScrollView(this).apply {
            addView(TextView(this@CrashActivity).apply {
                text = trace
                textSize = 12f
                setTextColor(0xFFF3F5F8.toInt())
            })
        }

        root.addView(title)
        root.addView(copyBtn)
        root.addView(scroll)
        setContentView(root)
    }
}
