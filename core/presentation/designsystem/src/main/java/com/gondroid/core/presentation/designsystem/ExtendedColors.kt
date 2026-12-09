package com.gondroid.core.presentation.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** [success] is for text and icons on the surface (≥ 4.5:1); the container pair is for fills. */
data class ExtendedColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        success = successLight,
        successContainer = successContainerLight,
        onSuccessContainer = onSuccessContainerLight
    )
}

val MaterialTheme.extendedColors: ExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtendedColors.current
