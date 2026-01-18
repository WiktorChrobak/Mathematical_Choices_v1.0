package com.example.final1.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Yellow
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.final1.CustomTheme

data class AppThemeColors(
    val fontColor: Color,
    val buttonColor: Color,
    val boxColor: Color,
    val selectColor: Color,
    val cardColor: Color,
)

fun getThemeColors(theme: CustomTheme): AppThemeColors {
    return when (theme) {
        CustomTheme.BLUE -> AppThemeColors(
            fontColor = Color(0xFFFFFFFF),
            buttonColor = Color(0xFFA6D6EA),
            selectColor = Color(0xFF579BB0),
            cardColor = Color(0xFFC9E4F3),
            boxColor = Yellow.copy(alpha = 0.2f),
        )
        CustomTheme.GREEN -> AppThemeColors(
            fontColor = Color(0xFFFFFFFF),
            buttonColor = Color(0xFF6bd882),
            selectColor = Color(0xFF3B934C),
            boxColor = Color(0xFF6bd882).copy(alpha = 0.2f),
            cardColor = Color(0xFF7ED98F),
        )
        CustomTheme.PINK -> AppThemeColors(
            fontColor = Color(0xFFFFFFFF),
            buttonColor = Color(0xFFf39dcb),
            selectColor = Color(0xFFBB6890),
            boxColor = Color(0xFFf39dcb).copy(alpha = 0.2f),
            cardColor = Color(0xFFF6D0E2),
        )
    }
}

@Composable
fun Final1Theme(
    themeType: CustomTheme = CustomTheme.BLUE,
    content: @Composable () -> Unit
) {
    val appColors = getThemeColors(themeType)

    val colorScheme = lightColorScheme(
        primary = appColors.buttonColor,
        onPrimary = appColors.fontColor,
        background = appColors.boxColor,
        secondary = appColors.selectColor,
        onSecondaryContainer = appColors.cardColor

    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = appColors.fontColor.toArgb()
            window.navigationBarColor = colorScheme.onSecondaryContainer.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}