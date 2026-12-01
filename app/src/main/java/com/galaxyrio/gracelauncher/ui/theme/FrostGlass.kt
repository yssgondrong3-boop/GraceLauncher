package com.galaxyrio.gracelauncher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/** Titik-titik noise statis, dibuat sekali supaya tidak membebani saat menggambar. */
private val frostGrainDots: List<Offset> by lazy {
    val random = Random(42)
    List(800) { Offset(random.nextFloat(), random.nextFloat()) }
}

/**
 * Gaya kaca frosted: isi putih transparan, tekstur noise halus,
 * dan garis tepi yang lebih terang di sisi atas.
 * Blur wallpaper tetap dari WallpaperBlur di window.
 */
fun Modifier.frostGlass(shape: Shape): Modifier = this
    .clip(shape)
    .background(Color.White.copy(alpha = 0.10f), shape)
    .drawWithContent {
        drawContent()
        val dot = 1.dp.toPx()
        frostGrainDots.forEach { p ->
            drawRect(
                color = Color.White.copy(alpha = 0.025f),
                topLeft = Offset(p.x * size.width, p.y * size.height),
                size = Size(dot, dot),
            )
        }
    }
    .border(
        1.dp,
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.15f))),
        shape,
    )
