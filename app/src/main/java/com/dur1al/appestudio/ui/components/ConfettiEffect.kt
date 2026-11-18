/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

private data class Particle(
    val xRatio: Float,
    var yRatio: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val rotationSpeed: Float,
)

@Composable
fun ConfettiEffect(modifier: Modifier = Modifier, particleCount: Int = 50) {
    val particles = remember {
        val colors = listOf(
            Color(0xFF7C4DFF),
            Color(0xFF4DB6AC),
            Color(0xFFFFB300),
            Color(0xFFE57373),
            Color(0xFF64B5F6),
        )
        List(particleCount) {
            Particle(
                xRatio = Random.nextFloat(),
                yRatio = -0.1f - Random.nextFloat() * 0.5f,
                speed = 0.3f + Random.nextFloat() * 0.7f,
                size = 12f + Random.nextFloat() * 16f,
                color = colors[Random.nextInt(colors.size)],
                rotationSpeed = Random.nextFloat() * 360f,
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ConfettiTransition")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ConfettiProgress",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        particles.forEach { particle ->
            val yPos = ((particle.yRatio + progress * particle.speed) % 1.2f) * height
            val xPos = particle.xRatio * width
            drawRect(
                color = particle.color,
                topLeft = Offset(xPos, yPos),
                size = Size(particle.size, particle.size),
            )
        }
    }
}
