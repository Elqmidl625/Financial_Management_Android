package com.hust.financialmanagement.ui.report

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hust.financialmanagement.R
import com.hust.financialmanagement.model.Currency
import com.hust.financialmanagement.ui.theme.tabular
import com.hust.financialmanagement.util.AmountFormatter
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

data class DonutSliceModel(
    val id: String,
    val label: String,
    val amount: Double,
    val percentage: Double,
    val colorArgb: Long,
    val isOtherBucket: Boolean = false,
    val bucketCount: Int = 1
)

private data class SliceArc(
    val model: DonutSliceModel,
    val startDeg: Float,
    val sweepDeg: Float
)

private const val MAX_VISIBLE_SLICES = 5
private const val OTHER_SLICE_COLOR: Long = 0xFF94A3B8

/**
 * Aggregates tiny tail categories into a single clean "Other" slice so the donut chart
 * stays visually refined (max 6 bold rounded sectors) while the full list below remains complete.
 */
fun buildDonutSlices(breakdowns: List<CategoryBreakdown>): List<DonutSliceModel> {
    if (breakdowns.isEmpty()) return emptyList()
    if (breakdowns.size <= MAX_VISIBLE_SLICES + 1) {
        return breakdowns.map {
            DonutSliceModel(
                id = it.name,
                label = it.name,
                amount = it.amount,
                percentage = it.percentage,
                colorArgb = it.colorArgb
            )
        }
    }

    val top = breakdowns.take(MAX_VISIBLE_SLICES).map {
        DonutSliceModel(
            id = it.name,
            label = it.name,
            amount = it.amount,
            percentage = it.percentage,
            colorArgb = it.colorArgb
        )
    }
    val tail = breakdowns.drop(MAX_VISIBLE_SLICES)
    val otherSlice = DonutSliceModel(
        id = "__OTHER__",
        label = "Other",
        amount = tail.sumOf { it.amount },
        percentage = tail.sumOf { it.percentage },
        colorArgb = OTHER_SLICE_COLOR,
        isOtherBucket = true,
        bucketCount = tail.size
    )
    return top + otherSlice
}

/**
 * Builds an exact pure-Compose annular sector with true circular inner/outer arcs
 * and tangent-smooth quadratic Bezier corners (zero polygonal flattening).
 */
private fun buildRoundedSectorPath(
    path: Path,
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    oStartDeg: Float,
    oSweepDeg: Float,
    iStartDeg: Float,
    iSweepDeg: Float,
    desiredCornerPx: Float
) {
    fun pointAt(radius: Float, deg: Float): Offset {
        val rad = Math.toRadians(deg.toDouble())
        return Offset(
            x = cx + (radius * cos(rad)).toFloat(),
            y = cy + (radius * sin(rad)).toFloat()
        )
    }

    val outerRect = Rect(cx - outerR, cy - outerR, cx + outerR, cy + outerR)
    val innerRect = Rect(cx - innerR, cy - innerR, cx + innerR, cy + innerR)

    val oEndDeg = oStartDeg + oSweepDeg
    val iEndDeg = iStartDeg + iSweepDeg

    val innerArcLen = (Math.toRadians(iSweepDeg.toDouble()) * innerR).toFloat()
    val outerArcLen = (Math.toRadians(oSweepDeg.toDouble()) * outerR).toFloat()
    val cr = minOf(
        desiredCornerPx,
        (outerR - innerR) * 0.42f,
        innerArcLen * 0.40f,
        outerArcLen * 0.40f
    ).coerceAtLeast(0f)

    val oCornerDeg = if (outerR > 0f) Math.toDegrees((cr / outerR).toDouble()).toFloat() else 0f
    val iCornerDeg = if (innerR > 0f) Math.toDegrees((cr / innerR).toDouble()).toFloat() else 0f

    path.reset()
    if (cr <= 0.5f) {
        path.arcTo(outerRect, oStartDeg, oSweepDeg, forceMoveTo = true)
        path.arcTo(innerRect, iEndDeg, -iSweepDeg, forceMoveTo = false)
        path.close()
        return
    }

    // Start on the opening radial edge just below the outer corner
    val pStartOuterEdge = pointAt(outerR - cr, oStartDeg)
    val pOuterStartCtrl = pointAt(outerR, oStartDeg)
    val pOuterStartArc = pointAt(outerR, oStartDeg + oCornerDeg)

    val pOuterEndCtrl = pointAt(outerR, oEndDeg)
    val pEndOuterEdge = pointAt(outerR - cr, oEndDeg)

    val pEndInnerEdge = pointAt(innerR + cr, iEndDeg)
    val pInnerEndCtrl = pointAt(innerR, iEndDeg)
    val pInnerEndArc = pointAt(innerR, iEndDeg - iCornerDeg)

    val pInnerStartCtrl = pointAt(innerR, iStartDeg)
    val pStartInnerEdge = pointAt(innerR + cr, iStartDeg)

    path.moveTo(pStartOuterEdge.x, pStartOuterEdge.y)

    // 1. Outer-start rounded corner -> perfect outer circular arc
    path.quadraticTo(pOuterStartCtrl.x, pOuterStartCtrl.y, pOuterStartArc.x, pOuterStartArc.y)
    path.arcTo(
        rect = outerRect,
        startAngleDegrees = oStartDeg + oCornerDeg,
        sweepAngleDegrees = (oSweepDeg - 2f * oCornerDeg).coerceAtLeast(0.1f),
        forceMoveTo = false
    )

    // 2. Outer-end rounded corner -> radial line down to inner-end corner
    path.quadraticTo(pOuterEndCtrl.x, pOuterEndCtrl.y, pEndOuterEdge.x, pEndOuterEdge.y)
    path.lineTo(pEndInnerEdge.x, pEndInnerEdge.y)

    // 3. Inner-end rounded corner -> perfect inner circular arc (counter-clockwise)
    path.quadraticTo(pInnerEndCtrl.x, pInnerEndCtrl.y, pInnerEndArc.x, pInnerEndArc.y)
    path.arcTo(
        rect = innerRect,
        startAngleDegrees = iEndDeg - iCornerDeg,
        sweepAngleDegrees = -(iSweepDeg - 2f * iCornerDeg).coerceAtLeast(0.1f),
        forceMoveTo = false
    )

    // 4. Inner-start rounded corner -> close cleanly along opening radial edge
    path.quadraticTo(pInnerStartCtrl.x, pInnerStartCtrl.y, pStartInnerEdge.x, pStartInnerEdge.y)
    path.close()
}

@Composable
fun AnimatedDonutChart(
    breakdowns: List<CategoryBreakdown>,
    totalAmount: Double,
    currency: Currency,
    animationKey: Any,
    selectedSliceId: String?,
    onSelectSliceId: (String?) -> Unit,
    modifier: Modifier = Modifier,
    chartSize: Dp = 236.dp
) {
    val sliceModels = remember(breakdowns) { buildDonutSlices(breakdowns) }

    var targetProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(animationKey, sliceModels.size) {
        targetProgress = 0f
        targetProgress = 1f
    }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "donutSweep"
    )

    val arcs = remember(sliceModels, totalAmount) {
        if (sliceModels.isEmpty() || totalAmount <= 0.0) {
            emptyList()
        } else {
            var cursor = -90f
            sliceModels.map { model ->
                val sweep = ((model.amount / totalAmount) * 360.0).toFloat()
                val arc = SliceArc(model = model, startDeg = cursor, sweepDeg = sweep)
                cursor += sweep
                arc
            }
        }
    }

    val emptyTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val selectedModel = selectedSliceId?.let { id -> sliceModels.firstOrNull { it.id == id } }
    val sectorPath = remember { Path() }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(chartSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(chartSize)
                    .pointerInput(arcs, selectedSliceId) {
                        detectTapGestures { tapOffset ->
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val dx = tapOffset.x - center.x
                            val dy = tapOffset.y - center.y
                            val dist = hypot(dx, dy)
                            val maxRadius = min(size.width, size.height) / 2f
                            val innerRadius = maxRadius * 0.50f

                            if (dist < innerRadius || dist > maxRadius) {
                                onSelectSliceId(null)
                                return@detectTapGestures
                            }

                            var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            if (angle < -90f) angle += 360f
                            val hit = arcs.firstOrNull { a ->
                                angle >= a.startDeg && angle < a.startDeg + a.sweepDeg
                            }
                            if (hit != null) {
                                onSelectSliceId(
                                    if (selectedSliceId == hit.model.id) null else hit.model.id
                                )
                            }
                        }
                    }
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val maxR = size.minDimension / 2f - 8.dp.toPx()
                val ringThickness = maxR * 0.40f
                val baseInnerR = maxR - ringThickness

                if (arcs.isEmpty()) {
                    val midR = (maxR + baseInnerR) / 2f
                    drawCircle(
                        color = emptyTrackColor,
                        radius = midR,
                        center = Offset(cx, cy),
                        style = Stroke(width = ringThickness, cap = StrokeCap.Round)
                    )
                    return@Canvas
                }

                val parallelGapPx = 3.2.dp.toPx()
                val cornerPx = 6.5.dp.toPx()

                arcs.forEach { arc ->
                    val isSelected = selectedSliceId == arc.model.id
                    val hasSelection = selectedSliceId != null

                    val outerR = if (isSelected) maxR + 4.5.dp.toPx() else maxR
                    val innerR = if (isSelected) baseInnerR - 1.dp.toPx() else baseInnerR

                    val animatedSweep = arc.sweepDeg * progress
                    if (animatedSweep <= 0.6f) return@forEach

                    val baseColor = Color(arc.model.colorArgb.toInt())
                    val drawColor = when {
                        isSelected -> baseColor
                        hasSelection -> baseColor.copy(alpha = 0.25f)
                        else -> baseColor
                    }

                    val hasMultiple = arcs.size > 1
                    if (!hasMultiple && animatedSweep >= 359.5f) {
                        val midR = (outerR + innerR) / 2f
                        drawCircle(
                            color = drawColor,
                            radius = midR,
                            center = Offset(cx, cy),
                            style = Stroke(width = outerR - innerR)
                        )
                        return@forEach
                    }

                    val outerPad = if (hasMultiple) {
                        Math.toDegrees(
                            asin((parallelGapPx / (2f * outerR)).coerceIn(0f, 0.9f).toDouble())
                        ).toFloat().coerceAtMost(animatedSweep * 0.36f)
                    } else 0f

                    val innerPad = if (hasMultiple) {
                        Math.toDegrees(
                            asin((parallelGapPx / (2f * innerR)).coerceIn(0f, 0.9f).toDouble())
                        ).toFloat().coerceAtMost(animatedSweep * 0.40f)
                    } else 0f

                    val oStart = arc.startDeg + outerPad
                    val oSweep = (animatedSweep - outerPad * 2f).coerceAtLeast(0.5f)
                    val iStart = arc.startDeg + innerPad
                    val iSweep = (animatedSweep - innerPad * 2f).coerceAtLeast(0.5f)

                    sectorPath.fillType = PathFillType.NonZero
                    buildRoundedSectorPath(
                        path = sectorPath,
                        cx = cx,
                        cy = cy,
                        outerR = outerR,
                        innerR = innerR,
                        oStartDeg = oStart,
                        oSweepDeg = oSweep,
                        iStartDeg = iStart,
                        iSweepDeg = iSweep,
                        desiredCornerPx = cornerPx
                    )

                    drawPath(
                        path = sectorPath,
                        color = drawColor,
                        style = Fill
                    )
                }
            }

            // Crisp minimal center summary
            AnimatedContent(
                targetState = selectedModel,
                label = "donutCenter"
            ) { item ->
                Column(
                    modifier = Modifier.padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (item == null) {
                        Text(
                            text = stringResource(R.string.total).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = AmountFormatter.formatCurrency(totalAmount, currency),
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.report_categories_count, breakdowns.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val tint = Color(item.colorArgb.toInt())
                        Text(
                            text = if (item.isOtherBucket) {
                                "${item.label} (${item.bucketCount})"
                            } else {
                                item.label
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = AmountFormatter.formatCurrency(item.amount, currency),
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = tint.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${item.percentage.roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = tint,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Structured 2-column editorial legend grid (aligned dot + name + right-aligned %)
        if (sliceModels.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sliceModels.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { slice ->
                            val isSelected = selectedSliceId == slice.id
                            val dotColor = Color(slice.colorArgb.toInt())
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    dotColor.copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectSliceId(if (isSelected) null else slice.id)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = slice.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) dotColor else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${slice.percentage.roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) dotColor else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
