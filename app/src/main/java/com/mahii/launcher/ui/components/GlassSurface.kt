package com.mahii.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahii.launcher.ui.theme.DeepPurple
import com.mahii.launcher.ui.theme.GlassBorder

/**
 * Lightweight glassmorphic container using translucent DeepPurple + 1dp Lavender border.
 * Avoids expensive real-time blur shaders to keep battery consumption minimal.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    alpha: Float = 0.78f,
    borderColor: Color = GlassBorder,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(DeepPurple.copy(alpha = alpha))
            .border(1.dp, borderColor, shape),
        content = content
    )
}
