package org.sketchware.daygreen.main.dialogs

import android.graphics.Color
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import org.sketchware.daygreen.settings.isAppDarkTheme

@Composable
internal fun ApplyBottomSheetNavScrim() {
    val view = LocalView.current
    val dark = isAppDarkTheme()
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        val scrimColor = if (dark) {
            Color.argb(0x80, 0x1b, 0x1b, 0x1b)
        } else {
            Color.argb(0xe6, 0xff, 0xff, 0xff)
        }
        window.navigationBarColor = scrimColor
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = true
        }
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !dark
    }
}
