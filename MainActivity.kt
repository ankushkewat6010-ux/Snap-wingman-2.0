package com.example.snapwingman

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 56, 40, 32)
        }
        layout.addView(TextView(this).apply {
            text = "Snap Wingman"
            textSize = 28f
        })
        layout.addView(TextView(this).apply {
            text = "\nHinglish opener + reply assistant\n\n1. Optional: connect an AI provider in settings.\n2. Enable the accessibility service below.\n3. Open a public profile or chat in Snapchat.\n4. Tap the floating W button and choose first message or chat reply.\n\nPrivacy: in offline mode, suggestions stay on-device. In connected AI mode, visible text is sent to the provider you configure. The app never sends messages."
            textSize = 16f
        })
        layout.addView(Button(this).apply {
            text = "AI provider settings"
            setOnClickListener { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) }
        })
        layout.addView(Button(this).apply {
            text = "Enable Wingman service"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        layout.addView(TextView(this).apply {
            text = "\nFind “Snap Wingman screen assistant” in Accessibility settings and switch it on. Android will show a system warning because accessibility access can inspect screen content. Only enable it if you trust this app."
            textSize = 13f
        })
        setContentView(layout)
    }
}
