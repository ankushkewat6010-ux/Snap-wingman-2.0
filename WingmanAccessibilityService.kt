package com.example.snapwingman

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class WingmanAccessibilityService : AccessibilityService() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showBubble()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Deliberately do not read or retain chat text in the background.
        // Visible text is traversed only after the user taps the floating button.
    }

    override fun onInterrupt() {}

    private fun showBubble() {
        if (bubble != null) return
        val b = Button(this).apply {
            text = "W"
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(92, 67, 190))
            setOnClickListener { showSuggestions(readVisibleText()) }
        }
        bubble = b
        val params = WindowManager.LayoutParams(
            dp(54), dp(54), WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL; x = dp(10) }
        wm.addView(b, params)
    }

    private fun readVisibleText(): String {
        val root = rootInActiveWindow ?: return ""
        val out = StringBuilder()
        fun walk(node: android.view.accessibility.AccessibilityNodeInfo?, depth: Int) {
            if (node == null || depth > 24 || out.length > 5000) return
            val t = node.text?.toString()?.trim().orEmpty()
            if (t.isNotBlank()) out.append(t).append('\n')
            for (i in 0 until node.childCount) walk(node.getChild(i), depth + 1)
        }
        walk(root, 0)
        root.recycle()
        return out.toString()
    }

    private fun showSuggestions(screenText: String) {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(12))
            setBackgroundColor(Color.rgb(27, 25, 37))
        }
        val heading = TextView(this).apply {
            text = "AI Wingman · Choose a mode"
            textSize = 17f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
        }
        container.addView(heading)
        container.addView(TextView(this).apply {
            text = if (screenText.isBlank()) "Visible text nahi mila. Profile bio ya chat kholkar dobara tap karo." else "Screen text locally read hua. Mode choose karo:"
            textSize = 12f; setTextColor(Color.LTGRAY)
        })
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        container.addView(Button(this).apply {
            text = "Suggest first message"
            isAllCaps = false
            setOnClickListener { loadSuggestions(screenText, "opener", results, heading) }
        })
        container.addView(Button(this).apply {
            text = "Suggest chat reply"
            isAllCaps = false
            setOnClickListener { loadSuggestions(screenText, "reply", results, heading) }
        })
        container.addView(results)
        container.addView(Button(this).apply { text = "Close"; setOnClickListener { closePanel() } })
        val scroll = ScrollView(this).apply { addView(container) }
        panel = scroll
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, dp(390),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.BOTTOM }
        wm.addView(scroll, params)
    }

    private fun loadSuggestions(
        screenText: String, mode: String, results: LinearLayout, heading: TextView
    ) {
        results.removeAllViews()
        results.addView(TextView(this).apply {
            text = "Suggestions bana rahe hain…"; setTextColor(Color.WHITE)
        })
        AiClient.generate(this, mode, screenText) { aiReplies, error ->
            results.removeAllViews()
            val replies = aiReplies ?: if (mode == "opener") ReplyEngine.openers(screenText) else ReplyEngine.suggest(screenText)
            if (error != null) results.addView(TextView(this).apply {
                text = error; setTextColor(Color.LTGRAY); textSize = 12f
            })
            replies.forEachIndexed { index, reply ->
                results.addView(Button(this).apply {
                    text = "${index + 1}. $reply"
                    isAllCaps = false
                    setOnClickListener {
                        val clip = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clip.setPrimaryClip(android.content.ClipData.newPlainText("Suggested message", reply))
                        text = "Copied ✓"
                    }
                })
            }
        }
    }

    private fun closePanel() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        closePanel()
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble = null
        super.onDestroy()
    }
}
