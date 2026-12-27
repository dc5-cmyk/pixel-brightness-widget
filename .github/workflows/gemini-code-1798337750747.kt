package com.example.pixelbrightness

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 120, 64, 64)
        }

        val infoText = TextView(this).apply {
            text = "ホーム画面からウィジェットを追加して使います。\n下のボタンから「システム設定の変更」を許可してください。"
            textSize = 16f
        }

        val btnPermission = Button(this).apply {
            text = "権限設定を開く"
            setOnClickListener {
                val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
        }

        layout.addView(infoText)
        layout.addView(btnPermission)
        setContentView(layout)
    }
}