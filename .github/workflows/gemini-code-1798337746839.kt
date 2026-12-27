package com.example.pixelbrightness

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings

class BrightnessActionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 権限未付与の場合は設定画面へ誘導
        if (!Settings.System.canWrite(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            finish()
            return
        }

        val target = intent.getIntExtra("extra_brightness", BrightnessWidgetProvider.LEVEL_MID)
            .coerceIn(10, 255)

        val resolver = contentResolver

        // Pixelの自動輝度による上書きを防ぐため手動モードへ切り替え
        Settings.System.putInt(
            resolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )

        // システム全体の輝度を更新
        Settings.System.putInt(
            resolver,
            Settings.System.SCREEN_BRIGHTNESS,
            target
        )

        // ウィジェット上の「現在の輝度: ○○%」を即座に更新
        BrightnessWidgetProvider.updateAllWidgets(this)

        finish()
        overridePendingTransition(0, 0)
    }
}