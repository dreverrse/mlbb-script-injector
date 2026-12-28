package com.dreverrse.shurascript.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dreverrse.shurascript.ui.theme.GenshinElement
import com.dreverrse.shurascript.ui.theme.TeyvatColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun Modifier.iconSemantics(label: String?): Modifier =
    if (label != null) this.semantics { contentDescription = label } else this

/**
 * Iconic 4-pointed Genshin Primogem crystal with luminous multi-color facets.
 */
@Composable
fun PrimogemIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    contentDescription: String? = null,
) {
    Canvas(modifier = modifier.size(size).iconSemantics(contentDescription)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.46f
        val inner = r * 0.34f

        val outerPath = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + r, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + r)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - r, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }

        drawPath(
            path = outerPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF8BE9FD),
                    Color(0xFFE0B3FF),
                    Color(0xFFFFD580),
                ),
                start = Offset(0f, 0f),
                end = Offset(this.size.width, this.size.height),
            ),
        )

        val corePath = Path().apply {
            moveTo(cx, cy - r * 0.52f)
            lineTo(cx + r * 0.52f, cy)
            lineTo(cx, cy + r * 0.52f)
            lineTo(cx - r * 0.52f, cy)
            close()
        }
        drawPath(
            path = corePath,
            color = Color.White.copy(alpha = 0.55f),
        )
        drawPath(
            path = outerPath,
            color = Color.White.copy(alpha = 0.8f),
            style = Stroke(width = this.size.minDimension * 0.055f, join = StrokeJoin.Round),
        )
    }
}

/**
 * Crisp 4-pointed Celestia / Wish star used for rarities and ornaments.
 */
@Composable
fun CelestiaStarIcon(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    contentDescription: String? = null,
) {
    Canvas(modifier = modifier.size(size).iconSemantics(contentDescription)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.48f
        val m = r * 0.28f
        val path = Path().apply {
            moveTo(cx, cy - r)
            quadraticTo(cx + m * 0.5f, cy - m * 0.5f, cx + r, cy)
            quadraticTo(cx + m * 0.5f, cy + m * 0.5f, cx, cy + r)
            quadraticTo(cx - m * 0.5f, cy + m * 0.5f, cx - r, cy)
            quadraticTo(cx - m * 0.5f, cy - m * 0.5f, cx, cy - r)
            close()
        }
        drawPath(path = path, color = color)
    }
}

/**
 * Distinct vector crest for each of the seven Genshin Impact elements.
 */
@Composable
fun ElementVisionIcon(
    element: GenshinElement,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = element.primary,
    contentDescription: String? = null,
) {
    Canvas(modifier = modifier.size(size).iconSemantics(contentDescription)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val strokeW = this.size.minDimension * 0.11f

        when (element) {
            GenshinElement.PYRO -> {
                val flame = Path().apply {
                    moveTo(cx, h * 0.10f)
                    cubicTo(w * 0.82f, h * 0.36f, w * 0.86f, h * 0.78f, cx, h * 0.90f)
                    cubicTo(w * 0.14f, h * 0.78f, w * 0.18f, h * 0.36f, cx, h * 0.10f)
                    close()
                }
                drawPath(flame, color = tint)
                val innerFlame = Path().apply {
                    moveTo(cx, h * 0.46f)
                    cubicTo(w * 0.64f, h * 0.58f, w * 0.64f, h * 0.78f, cx, h * 0.84f)
                    cubicTo(w * 0.36f, h * 0.78f, w * 0.36f, h * 0.58f, cx, h * 0.46f)
                    close()
                }
                drawPath(innerFlame, color = Color.White.copy(alpha = 0.45f))
            }

            GenshinElement.HYDRO -> {
                val drop = Path().apply {
                    moveTo(cx, h * 0.10f)
                    cubicTo(w * 0.78f, h * 0.45f, w * 0.84f, h * 0.82f, cx, h * 0.90f)
                    cubicTo(w * 0.16f, h * 0.82f, w * 0.22f, h * 0.45f, cx, h * 0.10f)
                    close()
                }
                drawPath(drop, color = tint)
                drawCircle(
                    color = Color.White.copy(alpha = 0.45f),
                    radius = w * 0.12f,
                    center = Offset(cx - w * 0.08f, cy + h * 0.12f),
                )
            }

            GenshinElement.ANEMO -> {
                val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawCircle(color = tint, radius = w * 0.12f, center = Offset(cx, cy))
                for (angleDeg in listOf(-90.0, 30.0, 150.0)) {
                    val rad = angleDeg * PI / 180.0
                    val rad2 = (angleDeg + 70.0) * PI / 180.0
                    val p = Path().apply {
                        moveTo(cx + (w * 0.12f * cos(rad)).toFloat(), cy + (h * 0.12f * sin(rad)).toFloat())
                        quadraticTo(
                            cx + (w * 0.42f * cos(rad)).toFloat(),
                            cy + (h * 0.42f * sin(rad)).toFloat(),
                            cx + (w * 0.36f * cos(rad2)).toFloat(),
                            cy + (h * 0.36f * sin(rad2)).toFloat(),
                        )
                    }
                    drawPath(p, color = tint, style = stroke)
                }
            }

            GenshinElement.ELECTRO -> {
                val bolt = Path().apply {
                    moveTo(w * 0.58f, h * 0.08f)
                    lineTo(w * 0.22f, h * 0.54f)
                    lineTo(w * 0.48f, h * 0.54f)
                    lineTo(w * 0.38f, h * 0.92f)
                    lineTo(w * 0.78f, h * 0.44f)
                    lineTo(w * 0.52f, h * 0.44f)
                    close()
                }
                drawPath(bolt, color = tint)
            }

            GenshinElement.DENDRO -> {
                val leaf = Path().apply {
                    moveTo(cx, h * 0.88f)
                    cubicTo(w * 0.12f, h * 0.66f, w * 0.14f, h * 0.18f, cx, h * 0.12f)
                    cubicTo(w * 0.86f, h * 0.18f, w * 0.88f, h * 0.66f, cx, h * 0.88f)
                    close()
                }
                drawPath(leaf, color = tint)
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(cx, h * 0.26f),
                    end = Offset(cx, h * 0.82f),
                    strokeWidth = strokeW * 0.8f,
                    cap = StrokeCap.Round,
                )
            }

            GenshinElement.CRYO -> {
                val stroke = Stroke(width = strokeW * 0.9f, cap = StrokeCap.Round)
                val r = w * 0.40f
                for (i in 0 until 6) {
                    val rad = (i * 60.0) * PI / 180.0
                    val end = Offset(cx + (r * cos(rad)).toFloat(), cy + (r * sin(rad)).toFloat())
                    drawLine(tint, Offset(cx, cy), end, strokeWidth = strokeW * 0.9f, cap = StrokeCap.Round)
                }
                val hex = Path().apply {
                    for (i in 0 until 6) {
                        val rad = (i * 60.0 + 30.0) * PI / 180.0
                        val pt = Offset(cx + (r * 0.55f * cos(rad)).toFloat(), cy + (r * 0.55f * sin(rad)).toFloat())
                        if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                    close()
                }
                drawPath(hex, color = tint, style = stroke)
            }

            GenshinElement.GEO -> {
                val gem = Path().apply {
                    moveTo(cx, h * 0.09f)
                    lineTo(w * 0.84f, cy)
                    lineTo(cx, h * 0.91f)
                    lineTo(w * 0.16f, cy)
                    close()
                }
                drawPath(gem, color = tint)
                val inner = Path().apply {
                    moveTo(cx, h * 0.28f)
                    lineTo(w * 0.64f, cy)
                    lineTo(cx, h * 0.72f)
                    lineTo(w * 0.36f, cy)
                    close()
                }
                drawPath(inner, color = Color.White.copy(alpha = 0.4f))
            }
        }
    }
}

@Composable
fun CompassWishIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val sw = this.size.minDimension * 0.085f
        drawCircle(color = color, radius = this.size.minDimension * 0.42f, style = Stroke(width = sw))
        val r = this.size.minDimension * 0.30f
        val m = r * 0.28f
        val star = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + m, cy - m)
            lineTo(cx + r, cy)
            lineTo(cx + m, cy + m)
            lineTo(cx, cy + r)
            lineTo(cx - m, cy + m)
            lineTo(cx - r, cy)
            lineTo(cx - m, cy - m)
            close()
        }
        drawPath(star, color = color)
    }
}

@Composable
fun ArchiveBookIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.18f, h * 0.14f),
            size = Size(w * 0.64f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = stroke,
        )
        drawLine(color, Offset(w * 0.32f, h * 0.14f), Offset(w * 0.32f, h * 0.86f), strokeWidth = sw)
        drawLine(color, Offset(w * 0.44f, h * 0.38f), Offset(w * 0.68f, h * 0.38f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.44f, h * 0.56f), Offset(w * 0.64f, h * 0.56f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun EquippedShieldIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.82f, h * 0.25f)
            lineTo(w * 0.82f, h * 0.52f)
            cubicTo(w * 0.82f, h * 0.74f, w * 0.64f, h * 0.84f, w * 0.50f, h * 0.90f)
            cubicTo(w * 0.36f, h * 0.84f, w * 0.18f, h * 0.74f, w * 0.18f, h * 0.52f)
            lineTo(w * 0.18f, h * 0.25f)
            close()
        }
        drawPath(shield, color = color, style = Stroke(width = sw, join = StrokeJoin.Round))
        val check = Path().apply {
            moveTo(w * 0.36f, h * 0.52f)
            lineTo(w * 0.47f, h * 0.63f)
            lineTo(w * 0.66f, h * 0.40f)
        }
        drawPath(check, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ShrineAltarIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        val crystal = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.70f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.30f, h * 0.42f)
            close()
        }
        drawPath(crystal, color = color, style = Stroke(width = sw, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.22f, h * 0.84f), Offset(w * 0.78f, h * 0.84f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.34f, h * 0.74f), Offset(w * 0.66f, h * 0.74f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun SearchLensIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.10f
        drawCircle(
            color = color,
            radius = w * 0.28f,
            center = Offset(w * 0.44f, h * 0.44f),
            style = Stroke(width = sw),
        )
        drawLine(
            color = color,
            start = Offset(w * 0.65f, h * 0.65f),
            end = Offset(w * 0.86f, h * 0.86f),
            strokeWidth = sw,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun DownloadCrystalIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.10f
        drawLine(color, Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.68f), strokeWidth = sw, cap = StrokeCap.Round)
        val arrow = Path().apply {
            moveTo(w * 0.30f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.70f)
            lineTo(w * 0.70f, h * 0.50f)
        }
        drawPath(arrow, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.22f, h * 0.84f), Offset(w * 0.78f, h * 0.84f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun CheckSealIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.12f
        val p = Path().apply {
            moveTo(w * 0.20f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(p, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun RestoreCycleIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.10f
        drawArc(
            color = color,
            startAngle = -210f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(w * 0.18f, h * 0.18f),
            size = Size(w * 0.64f, h * 0.64f),
            style = Stroke(width = sw, cap = StrokeCap.Round),
        )
        val head = Path().apply {
            moveTo(w * 0.16f, h * 0.20f)
            lineTo(w * 0.18f, h * 0.42f)
            lineTo(w * 0.40f, h * 0.38f)
        }
        drawPath(head, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ZipArchiveIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.09f
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.18f, h * 0.14f),
            size = Size(w * 0.64f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = sw),
        )
        drawLine(color, Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.36f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.50f, h * 0.46f), Offset(w * 0.50f, h * 0.56f), strokeWidth = sw, cap = StrokeCap.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.42f, h * 0.64f),
            size = Size(w * 0.16f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        )
    }
}

@Composable
fun FolderTreeIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.09f
        val folder = Path().apply {
            moveTo(w * 0.14f, h * 0.28f)
            lineTo(w * 0.14f, h * 0.78f)
            lineTo(w * 0.86f, h * 0.78f)
            lineTo(w * 0.86f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.34f)
            lineTo(w * 0.40f, h * 0.22f)
            lineTo(w * 0.20f, h * 0.22f)
            close()
        }
        drawPath(folder, color = color, style = Stroke(width = sw, join = StrokeJoin.Round))
    }
}

@Composable
fun TrashClearIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.095f
        drawLine(color, Offset(w * 0.18f, h * 0.26f), Offset(w * 0.82f, h * 0.26f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.62f, h * 0.16f), strokeWidth = sw, cap = StrokeCap.Round)
        val bin = Path().apply {
            moveTo(w * 0.26f, h * 0.28f)
            lineTo(w * 0.32f, h * 0.84f)
            lineTo(w * 0.68f, h * 0.84f)
            lineTo(w * 0.74f, h * 0.28f)
        }
        drawPath(bin, color = color, style = Stroke(width = sw, join = StrokeJoin.Round, cap = StrokeCap.Round))
    }
}

@Composable
fun CloseCrossIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.11f
        drawLine(color, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun KeyLockIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.10f
        drawCircle(color = color, radius = w * 0.20f, center = Offset(w * 0.34f, h * 0.50f), style = Stroke(width = sw))
        drawLine(color, Offset(w * 0.54f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.74f, h * 0.50f), Offset(w * 0.74f, h * 0.68f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun SparkleBurstIcon(
    color: Color = TeyvatColors.GoldRadiant,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        fun drawStar(cx: Float, cy: Float, r: Float) {
            val m = r * 0.28f
            val p = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + m, cy - m)
                lineTo(cx + r, cy)
                lineTo(cx + m, cy + m)
                lineTo(cx, cy + r)
                lineTo(cx - m, cy + m)
                lineTo(cx - r, cy)
                lineTo(cx - m, cy - m)
                close()
            }
            drawPath(p, color = color)
        }
        drawStar(w * 0.44f, h * 0.46f, w * 0.36f)
        drawStar(w * 0.78f, h * 0.24f, w * 0.16f)
        drawStar(w * 0.76f, h * 0.76f, w * 0.13f)
    }
}
