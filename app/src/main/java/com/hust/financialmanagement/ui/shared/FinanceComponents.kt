package com.hust.financialmanagement.ui.shared

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hust.financialmanagement.R
import com.hust.financialmanagement.ui.theme.FinancialTheme

/**
 * Refined squircle category medallion with subtle jewel-tone tint.
 */
@Composable
fun CategoryMedallion(
    iconKey: String,
    colorArgb: Long,
    modifier: Modifier = Modifier,
    containerSize: Dp = 40.dp,
    iconSize: Dp = 20.dp
) {
    val tint = Color(colorArgb.toInt())
    Box(
        modifier = modifier
            .size(containerSize)
            .clip(RoundedCornerShape(13.dp))
            .background(tint.copy(alpha = 0.13f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = CategoryIcons.iconFor(iconKey),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Tactile ceramic card with soft warm ambient shadow & whisper-thin hairline border.
 */
@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    elevation: Dp = 3.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    Surface(
        modifier = modifier.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = financeColors.cardShadow,
            spotColor = financeColors.cardShadow
        ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(0.6.dp, financeColors.subtleBorder)
    ) {
        Column(content = content)
    }
}

/**
 * Signature Private-Banking Card Container with subtle architectural gold/white arc accents.
 * Used consistently across Input, Calendar, Analytics, and More for unmistakable brand unity.
 */
@Composable
fun SignatureHeroSurface(
    startColor: Color,
    endColor: Color,
    accentGlow: Color,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val financeColors = FinancialTheme.financeColors
    Box(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = financeColors.cardShadow,
                spotColor = startColor.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(startColor, endColor)))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val topRight = Offset(size.width * 0.94f, size.height * 0.08f)
            drawCircle(
                color = Color.White.copy(alpha = 0.055f),
                radius = size.minDimension * 0.68f,
                center = topRight,
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.04f),
                radius = size.minDimension * 0.44f,
                center = topRight,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = accentGlow.copy(alpha = 0.08f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.06f, size.height * 0.96f)
            )
        }
        content()
    }
}

@Composable
fun ExpenseIncomeSegmentedToggle(
    isExpense: Boolean,
    onSelectExpense: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    SegmentedPillControl(
        leftLabel = stringResource(R.string.expense),
        rightLabel = stringResource(R.string.income),
        isLeftSelected = isExpense,
        onSelectLeft = onSelectExpense,
        modifier = modifier
    )
}

@Composable
fun BinaryPillToggle(
    leftLabel: String,
    rightLabel: String,
    isLeftSelected: Boolean,
    onSelectLeft: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    SegmentedPillControl(
        leftLabel = leftLabel,
        rightLabel = rightLabel,
        isLeftSelected = isLeftSelected,
        onSelectLeft = onSelectLeft,
        modifier = modifier
    )
}

@Composable
fun SegmentedPillControl(
    leftLabel: String,
    rightLabel: String,
    isLeftSelected: Boolean,
    onSelectLeft: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            SegmentedThumb(
                label = leftLabel,
                selected = isLeftSelected,
                onClick = { onSelectLeft(true) },
                height = height - 6.dp,
                modifier = Modifier.weight(1f)
            )
            SegmentedThumb(
                label = rightLabel,
                selected = !isLeftSelected,
                onClick = { onSelectLeft(false) },
                height = height - 6.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Translucent glass segmented pill designed specifically to live inside SignatureHeroSurface cards.
 */
@Composable
fun GlassSegmentedControl(
    leftLabel: String,
    rightLabel: String,
    isLeftSelected: Boolean,
    onSelectLeft: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            GlassThumb(
                label = leftLabel,
                selected = isLeftSelected,
                onClick = { onSelectLeft(true) },
                modifier = Modifier.weight(1f)
            )
            GlassThumb(
                label = rightLabel,
                selected = !isLeftSelected,
                onClick = { onSelectLeft(false) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GlassThumb(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.Transparent,
        animationSpec = tween(180),
        label = "glassThumbBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color(0xFF0E2922) else Color.White.copy(alpha = 0.78f),
        animationSpec = tween(180),
        label = "glassThumbText"
    )
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
private fun SegmentedThumb(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    height: Dp,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        animationSpec = tween(160),
        label = "thumbBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(160),
        label = "thumbText"
    )

    Surface(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}

@Composable
fun PeriodNavigatorBar(
    label: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    previousContentDescription: String,
    nextContentDescription: String,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onPrevious,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = previousContentDescription,
                tint = contentColor
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
            trailingAction?.invoke()
        }

        IconButton(
            onClick = onNext,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = nextContentDescription,
                tint = contentColor
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    LuxuryCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(25.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
