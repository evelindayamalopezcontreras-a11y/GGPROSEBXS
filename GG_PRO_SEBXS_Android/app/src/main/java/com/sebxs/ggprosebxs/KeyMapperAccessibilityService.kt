package com.sebxs.ggprosebxs

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import org.json.JSONArray

class KeyMapperAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN) return false
        val prefs = getSharedPreferences("ggpro", MODE_PRIVATE)
        val raw = prefs.getString("mappings", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                val key = item.optString("key", "")
                if (key.isNotEmpty() && key.equals(eventKeyName(event), ignoreCase = true)) {
                    val xRatio = item.optString("left", "0").removeSuffix("px").toFloatOrNull() ?: 0f
                    val yRatio = item.optString("top", "0").removeSuffix("px").toFloatOrNull() ?: 0f
                    // Prototype coordinates are scaled to the current display. Fine-tuning/calibration is still required.
                    val dm = resources.displayMetrics
                    val x = (xRatio / 300f * dm.widthPixels).coerceIn(1f, (dm.widthPixels - 1).toFloat())
                    val y = (yRatio / 300f * dm.heightPixels).coerceIn(1f, (dm.heightPixels - 1).toFloat())
                    val path = Path().apply { moveTo(x, y) }
                    val gesture = GestureDescription.Builder()
                        .addStroke(GestureDescription.StrokeDescription(path, 0, 60))
                        .build()
                    dispatchGesture(gesture, null, null)
                    return true
                }
            }
            false
        } catch (_: Exception) { false }
    }

    private fun eventKeyName(event: KeyEvent): String {
        val unicode = event.unicodeChar
        return if (unicode != 0) unicode.toChar().uppercaseChar().toString()
               else KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
    }
}
