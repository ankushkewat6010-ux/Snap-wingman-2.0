package com.example.snapwingman

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("wingman", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 24)
        }
        root.addView(TextView(this).apply { text = "Connect an AI"; textSize = 25f })
        root.addView(TextView(this).apply {
            text = "\\nUse an OpenAI-compatible API provider. Examples include OpenAI-compatible gateways such as OpenRouter or other providers that document a chat-completions endpoint. API usage may cost money; check the provider's pricing and free quota."
            textSize = 14f
        })
        fun field(hintText: String, value: String = "", secret: Boolean = false): EditText =
            EditText(this).apply {
                hint = hintText
                setText(value)
                if (secret) inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                isSingleLine = true
            }
        val endpoint = field("Endpoint URL (e.g. https://openrouter.ai/api/v1/chat/completions)", prefs.getString("endpoint", "") ?: "")
        val model = field("Model name (as specified by provider)", prefs.getString("model", "") ?: "")
        val key = field("API key", prefs.getString("api_key", "") ?: "", true)
        root.addView(TextView(this).apply { text = "\\nEndpoint URL" }); root.addView(endpoint)
        root.addView(TextView(this).apply { text = "Model" }); root.addView(model)
        root.addView(TextView(this).apply { text = "API key (kept in app preferences on this device)" }); root.addView(key)
        root.addView(Button(this).apply {
            text = "Save AI connection"
            setOnClickListener {
                if (endpoint.text.isBlank() || model.text.isBlank() || key.text.isBlank()) {
                    Toast.makeText(this@SettingsActivity, "Endpoint, model aur API key fill karo.", Toast.LENGTH_LONG).show()
                } else {
                    prefs.edit().putString("endpoint", endpoint.text.toString().trim())
                        .putString("model", model.text.toString().trim())
                        .putString("api_key", key.text.toString()).apply()
                    Toast.makeText(this@SettingsActivity, "AI settings saved on this phone.", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        })
        root.addView(Button(this).apply {
            text = "Use offline suggestions"
            setOnClickListener {
                prefs.edit().remove("endpoint").remove("model").remove("api_key").apply()
                Toast.makeText(this@SettingsActivity, "Offline mode enabled.", Toast.LENGTH_SHORT).show()
                finish()
            }
        })
        root.addView(TextView(this).apply {
            text = "\\nPrivacy note: when AI mode is enabled, visible profile/chat text is sent to the provider you configure. Do not submit private, intimate, or sensitive information. Never share your API key with anyone."
            textSize = 12f
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
