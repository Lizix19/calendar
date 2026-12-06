package ru.university.calendar

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.materialswitch.MaterialSwitch

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                bars.left + v.paddingLeft.coerceAtMost(v.paddingLeft),
                bars.top,
                bars.right,
                bars.bottom
            )
            insets
        }

        val darkSwitch = findViewById<MaterialSwitch>(R.id.darkThemeSwitch)

        // Показываем реальное состояние: сейчас экран тёмный или нет
        val nightMask = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        darkSwitch.isChecked = nightMask == Configuration.UI_MODE_NIGHT_YES

        // Слушатель ставим ПОСЛЕ начального значения, чтобы он не сработал зря
        darkSwitch.setOnCheckedChangeListener { _, checked ->
            // Сохраняем выбор и сразу применяем: экран пересоздастся уже в новой теме
            SettingsManager.setDarkTheme(this, checked)
        }
    }
}