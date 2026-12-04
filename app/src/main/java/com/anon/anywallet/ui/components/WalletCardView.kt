package com.anon.anywallet.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.anon.anywallet.data.WalletCardEntity
import com.anon.anywallet.model.CardPresets
import com.anon.anywallet.model.CardTextColor
import com.anon.anywallet.model.TextPosition
import java.io.File

private const val CARD_ASPECT_RATIO = 1.586f

@Composable
fun WalletCardView(
    card: WalletCardEntity,
    modifier: Modifier = Modifier,
    interactiveTilt: Boolean = false
) {
    var targetTiltX by remember { mutableFloatStateOf(0f) }
    var targetTiltY by remember { mutableFloatStateOf(0f) }

    val tiltX by animateFloatAsState(
        targetValue = if (card.enableTiltAndGloss && interactiveTilt) targetTiltX else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "tiltX"
    )
    val tiltY by animateFloatAsState(
        targetValue = if (card.enableTiltAndGloss && interactiveTilt) targetTiltY else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "tiltY"
    )

    val shape = RoundedCornerShape(22.dp)
    val gradient = CardPresets.findGradient(card.gradientPresetId)
    val primaryTextColor = if (card.textColor == CardTextColor.LIGHT) Color.White else Color(0xFF141418)
    val secondaryTextColor = primaryTextColor.copy(alpha = 0.8f)

    val tiltModifier = if (card.enableTiltAndGloss && interactiveTilt) {
        Modifier.pointerInput(card.id) {
            detectDragGestures(
                onDragEnd = {
                    targetTiltX = 0f
                    targetTiltY = 0f
                },
                onDragCancel = {
                    targetTiltX = 0f
                    targetTiltY = 0f
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    targetTiltY = (targetTiltY + dragAmount.x * 0.08f).coerceIn(-10f, 10f)
                    targetTiltX = (targetTiltX - dragAmount.y * 0.08f).coerceIn(-10f, 10f)
                }
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(CARD_ASPECT_RATIO)
            .graphicsLayer {
                rotationX = tiltX
                rotationY = tiltY
                cameraDistance = 14f * density
            }
            .shadow(elevation = 10.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(gradient.startColor), Color(gradient.endColor)),
                    start = Offset.Zero,
                    end = Offset(900f, 600f)
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.18f),
                shape = shape
            )
            .then(tiltModifier)
    ) {
        // Custom background image if present
        if (!card.backgroundImagePath.isNullOrBlank()) {
            AsyncImage(
                model = File(card.backgroundImagePath),
                contentDescription = card.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Subtle gloss sheen when enabled
        if (card.enableTiltAndGloss) {
            val glossOffset = (tiltY / 10f) * 240f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.06f)
                            ),
                            start = Offset(glossOffset, 0f),
                            end = Offset(800f + glossOffset, 600f)
                        )
                    )
            )
        }

        // Contrast scrim when text is visible over custom photos
        if (card.textPosition != TextPosition.HIDDEN && !card.backgroundImagePath.isNullOrBlank()) {
            val scrimBrush = when (card.textPosition) {
                TextPosition.TOP_LEFT, TextPosition.TOP_RIGHT -> Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent)
                )
                else -> Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.48f))
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBrush)
            )
        }

        // Top-right or opposite corner subtle contactless / target pill
        val badgeAlignment = when (card.textPosition) {
            TextPosition.TOP_RIGHT -> Alignment.TopStart
            else -> Alignment.TopEnd
        }
        Row(
            modifier = Modifier
                .align(badgeAlignment)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.28f),
                shape = RoundedCornerShape(999.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Contactless,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(end = 2.dp)
                    )
                    Text(
                        text = card.targetLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Card text overlay
        if (card.textPosition != TextPosition.HIDDEN) {
            val textAlignment = when (card.textPosition) {
                TextPosition.TOP_LEFT -> Alignment.TopStart
                TextPosition.TOP_RIGHT -> Alignment.TopEnd
                TextPosition.BOTTOM_RIGHT -> Alignment.BottomEnd
                TextPosition.BOTTOM_LEFT -> Alignment.BottomStart
                TextPosition.HIDDEN -> Alignment.BottomStart
            }
            val horizontalAlign = when (card.textPosition) {
                TextPosition.TOP_RIGHT, TextPosition.BOTTOM_RIGHT -> Alignment.End
                else -> Alignment.Start
            }

            Column(
                modifier = Modifier
                    .align(textAlignment)
                    .padding(20.dp),
                horizontalAlignment = horizontalAlign,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = primaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (card.subtitle.isNotBlank()) {
                    Text(
                        text = card.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
