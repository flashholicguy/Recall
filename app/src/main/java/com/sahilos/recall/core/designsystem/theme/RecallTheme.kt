package com.sahilos.recall.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.sahilos.recall.core.designsystem.color.RecallDarkColorScheme
import com.sahilos.recall.core.designsystem.color.RecallLightColorScheme
import com.sahilos.recall.core.designsystem.typography.RecallTypography

@Composable
fun RecallTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> RecallDarkColorScheme
        else -> RecallLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RecallTypography,
        content = content
    )
}
