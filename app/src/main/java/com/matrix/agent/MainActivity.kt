package com.matrix.agent

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusView: TextView
    private lateinit var permissionBar: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }

        permissionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(32, 24, 24, 24)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FFF4E5"))
                cornerRadius = 24f
            }
        }

        val barText = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            text = "Accessibility permission is needed to read and control the screen."
            textSize = 14f
            setTextColor(Color.parseColor("#332200"))
        }

        val closeBtn = TextView(this).apply {
            text = "✕"
            textSize = 20f
            setPadding(24, 8, 12, 8)
            setTextColor(Color.parseColor("#332200"))
            setOnClickListener {
                permissionBar.visibility = View.GONE
            }
        }

        permissionBar.addView(barText)
        permissionBar.addView(closeBtn)

        val title = TextView(this).apply {
            text = "Matrix Agent"
            textSize = 24f
            setPadding(0, 32, 0, 0)
        }

        statusView = TextView(this).apply {
            textSize = 16f
            setPadding(0, 24, 0, 32)
        }

        val btn = Button(this).apply {
            text = "Open Accessibility Settings"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        root.addView(permissionBar)
        root.addView(title)
        root.addView(statusView)
        root.addView(btn)
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        val enabled = isAccessibilityEnabled()
        statusView.text = if (enabled) {
            "Status: ACTIVE — Matrix can read screen events."
        } else {
            "Status: OFF — Enable Matrix in Accessibility Settings."
        }
        if (enabled) {
            permissionBar.visibility = View.GONE
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val expectedService = "$packageName/.AgentService"
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)

        while (splitter.hasNext()) {
            if (splitter.next().equals(expectedService, ignoreCase = true)) {
                return true
            }
        }
        return false
    }
}
