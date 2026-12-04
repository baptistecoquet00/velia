package com.velia.velia.card.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.card.domain.model.Card
import com.velia.velia.core.format.maskedTail
import com.velia.velia.core.theme.Manrope
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import java.time.format.DateTimeFormatter

private val CardShape = RoundedCornerShape(22.dp)
private val CardBackground = Color(0xFF2A1035)
private val CardChip = Color(0xFFD9B8E8)
private val CardSecondaryText = Color(0xFFD9C6E2)
private val BlockedBackground = Color(0xFF4A4550)
private val BlockedAccent = Color(0xFF6E6875)
private val BlockedChip = Color(0xFFB9B4BE)
private val BlockedSecondaryText = Color(0xFFCFCBD3)
private val ExpirationFormatter = DateTimeFormatter.ofPattern("MM/yy")

private data class CardPalette(val background: Color, val accent: Color, val chip: Color, val secondaryText: Color)

private fun paletteFor(blocked: Boolean) =
    if (blocked) CardPalette(BlockedBackground, BlockedAccent, BlockedChip, BlockedSecondaryText)
    else CardPalette(CardBackground, PurpleVelia, CardChip, CardSecondaryText)

fun Card.maskedNumber(): String = "•••• •••• " + number.maskedTail()

fun Card.holderName(): String = "$firstName $lastName".uppercase()

fun Card.expirationLabel(): String = expirationDate.format(ExpirationFormatter)

@Composable
fun CardVisual(card: Card, modifier: Modifier = Modifier) {
    val palette = paletteFor(card.blocked)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(206.dp)
            .shadow(elevation = 14.dp, shape = CardShape, ambientColor = CardBackground, spotColor = CardBackground)
            .clip(CardShape)
            .background(palette.background)
            .semantics(mergeDescendants = true) {
                contentDescription = buildString {
                    append("Carte Velia ${card.tier}, se terminant par ${card.number.takeLast(4)}")
                    if (card.blocked) append(", bloquée")
                }
            },
    ) {
        DecorativeCircles(
            color = palette.accent,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 70.dp, y = (-60).dp)
                .size(240.dp),
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Velia", modifier = Modifier.weight(1f), color = Color.White, style = cardText(18, FontWeight.ExtraBold))
                Text(
                    text = card.tier,
                    color = Color.White,
                    style = cardText(12, FontWeight.Bold),
                    modifier = Modifier
                        .background(palette.accent, RoundedCornerShape(99.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .width(42.dp)
                        .height(30.dp)
                        .background(palette.chip, RoundedCornerShape(6.dp)),
                )
                if (card.blocked) BlockedBadge()
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(card.maskedNumber(), color = Color.White, style = cardText(19, FontWeight.Bold).copy(letterSpacing = 3.sp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(card.holderName(), modifier = Modifier.weight(1f), color = palette.secondaryText, style = cardText(13, FontWeight.Normal))
                    Text(card.expirationLabel(), color = palette.secondaryText, style = cardText(13, FontWeight.Normal))
                }
            }
        }
    }
}

@Composable
private fun BlockedBadge() {
    Row(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(99.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        Text("Carte bloquée", color = Color.White, style = cardText(12, FontWeight.Bold))
    }
}

@Composable
private fun DecorativeCircles(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val unit = size.minDimension / 240f
        val center = Offset(size.width / 2f, size.height / 2f)
        listOf(110f, 80f, 50f).forEach { radius ->
            drawCircle(color = color, radius = radius * unit, center = center, style = Stroke(width = 2.dp.toPx()))
        }
    }
}

private fun cardText(size: Int, weight: FontWeight) = TextStyle(fontFamily = Manrope, fontSize = size.sp, fontWeight = weight)

@Preview
@Composable
private fun CardVisualPreview() {
    VeliaTheme {
        CardVisual(previewCard(), Modifier.padding(24.dp))
    }
}

@Preview
@Composable
private fun CardVisualBlockedPreview() {
    VeliaTheme {
        CardVisual(previewCard().copy(blocked = true), Modifier.padding(24.dp))
    }
}
