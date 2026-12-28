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
import com.dreverrse.shurascript.ui.theme.MlbbRole

private fun Modifier.iconSemantics(label: String?): Modifier =
    if (label != null) this.semantics { contentDescription = label } else this

/**
 * Shura Script brand monogram matching the geometric magenta S-crown icon.
 */
@Composable
fun ShuraBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    contentDescription: String? = "Shura Script",
) {
    Canvas(modifier = modifier.size(size).iconSemantics(contentDescription)) {
        val sx = this.size.width / 108f
        val sy = this.size.height / 108f
        fun pt(x: Float, y: Float) = Offset(x * sx, y * sy)

        val magentaGradient = Brush.linearGradient(
            colors = listOf(Color(0xFFFF24A1), Color(0xFFEC008C), Color(0xFFC80077)),
            start = Offset(0f, 0f),
            end = Offset(this.size.width, this.size.height),
        )

        val leftWing = Path().apply {
            val pts = listOf(
                pt(31.5f, 31f), pt(17.5f, 54f), pt(43.5f, 80f),
                pt(31f, 55.5f), pt(35.5f, 48f), pt(51f, 74.5f), pt(54f, 69f),
            )
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
            close()
        }

        val centerS = Path().apply {
            val pts = listOf(
                pt(54f, 18f), pt(40.5f, 40.5f), pt(58.5f, 69.5f),
                pt(54f, 77.5f), pt(45.5f, 63.5f), pt(40.5f, 71.5f),
                pt(54f, 90.5f), pt(67.5f, 68f), pt(49.5f, 39f),
                pt(54f, 31.5f), pt(62f, 44.5f), pt(67f, 36.5f),
            )
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
            close()
        }

        val rightWing = Path().apply {
            val pts = listOf(
                pt(76.5f, 31f), pt(90.5f, 54f), pt(64.5f, 80f),
                pt(77f, 55.5f), pt(72.5f, 48f), pt(61.5f, 66.5f), pt(57.5f, 60f),
            )
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
            close()
        }

        drawPath(leftWing, brush = magentaGradient)
        drawPath(rightWing, brush = magentaGradient)
        drawPath(centerS, color = Color(0xFFFF2CA6))
    }
}

/**
 * Exact latest MLBB 5-lane role emblems (Jungler, EXP Lane, Mid Lane, Gold Lane, Roam)
 * styled after the official blue-to-white MLBB lane selection symbols.
 */
@Composable
fun MlbbRoleIcon(
    role: MlbbRole,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = role.glow,
    contentDescription: String? = null,
) {
    Canvas(modifier = modifier.size(size).iconSemantics(contentDescription)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.115f

        when (role) {
            MlbbRole.JUNGLER -> {
                // Iconic MLBB Jungler feral beast-head / claw silhouette facing left
                val beast = Path().apply {
                    moveTo(w * 0.42f, h * 0.12f)
                    lineTo(w * 0.84f, h * 0.12f)
                    lineTo(w * 0.78f, h * 0.36f)
                    lineTo(w * 0.88f, h * 0.56f)
                    lineTo(w * 0.78f, h * 0.80f)
                    lineTo(w * 0.58f, h * 0.80f)
                    quadraticTo(w * 0.66f, h * 0.62f, w * 0.52f, h * 0.54f)
                    quadraticTo(w * 0.36f, h * 0.54f, w * 0.30f, h * 0.70f)
                    lineTo(w * 0.42f, h * 0.86f)
                    lineTo(w * 0.22f, h * 0.84f)
                    quadraticTo(w * 0.10f, h * 0.64f, w * 0.18f, h * 0.46f)
                    lineTo(w * 0.12f, h * 0.38f)
                    lineTo(w * 0.28f, h * 0.26f)
                    close()
                }
                drawPath(beast, color = tint)
            }

            MlbbRole.EXP_LANE -> {
                // Iconic MLBB rounded geometric "E" EXP lane emblem
                val outerC = Path().apply {
                    moveTo(w * 0.84f, h * 0.16f)
                    lineTo(w * 0.44f, h * 0.16f)
                    cubicTo(w * 0.16f, h * 0.16f, w * 0.14f, h * 0.84f, w * 0.44f, h * 0.84f)
                    lineTo(w * 0.84f, h * 0.84f)
                }
                drawPath(
                    outerC,
                    color = tint,
                    style = Stroke(width = sw * 1.45f, cap = StrokeCap.Butt, join = StrokeJoin.Round),
                )
                // Inner horizontal E bar
                drawLine(
                    color = tint,
                    start = Offset(w * 0.38f, h * 0.50f),
                    end = Offset(w * 0.84f, h * 0.50f),
                    strokeWidth = sw * 1.45f,
                    cap = StrokeCap.Butt,
                )
            }

            MlbbRole.MID_LANE -> {
                // Iconic MLBB Mid Lane diagonal slash flanked by top-left & bottom-right corners
                // Top-left L-bracket
                val topLeft = Path().apply {
                    moveTo(w * 0.16f, h * 0.48f)
                    lineTo(w * 0.16f, h * 0.16f)
                    lineTo(w * 0.48f, h * 0.16f)
                }
                drawPath(topLeft, color = tint.copy(alpha = 0.72f), style = Stroke(width = sw * 1.15f, cap = StrokeCap.Square, join = StrokeJoin.Miter))

                // Bottom-right L-bracket
                val botRight = Path().apply {
                    moveTo(w * 0.84f, h * 0.52f)
                    lineTo(w * 0.84f, h * 0.84f)
                    lineTo(w * 0.52f, h * 0.84f)
                }
                drawPath(botRight, color = tint.copy(alpha = 0.72f), style = Stroke(width = sw * 1.15f, cap = StrokeCap.Square, join = StrokeJoin.Miter))

                // Bold center diagonal mid-lane ribbon
                val slash = Path().apply {
                    moveTo(w * 0.74f, h * 0.14f)
                    lineTo(w * 0.88f, h * 0.14f)
                    lineTo(w * 0.26f, h * 0.86f)
                    lineTo(w * 0.12f, h * 0.86f)
                    close()
                }
                drawPath(slash, color = tint)
            }

            MlbbRole.GOLD_LANE -> {
                // Iconic MLBB stylized "$" Gold Lane emblem
                val sCurve = Path().apply {
                    moveTo(w * 0.78f, h * 0.30f)
                    cubicTo(w * 0.74f, h * 0.14f, w * 0.24f, h * 0.14f, w * 0.24f, h * 0.34f)
                    cubicTo(w * 0.24f, h * 0.52f, w * 0.78f, h * 0.48f, w * 0.78f, h * 0.68f)
                    cubicTo(w * 0.78f, h * 0.86f, w * 0.26f, h * 0.86f, w * 0.22f, h * 0.70f)
                }
                drawPath(sCurve, color = tint, style = Stroke(width = sw * 1.35f, cap = StrokeCap.Round))
                // Top & bottom vertical coin ticks
                drawLine(tint, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.22f), strokeWidth = sw * 1.2f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.78f), Offset(w * 0.50f, h * 0.92f), strokeWidth = sw * 1.2f, cap = StrokeCap.Round)
            }

            MlbbRole.ROAM -> {
                // Iconic MLBB Roam split geometric box-arrow emblem (5th icon)
                val upper = Path().apply {
                    moveTo(w * 0.14f, h * 0.68f)
                    lineTo(w * 0.14f, h * 0.32f)
                    lineTo(w * 0.32f, h * 0.14f)
                    lineTo(w * 0.84f, h * 0.14f)
                    lineTo(w * 0.68f, h * 0.30f)
                    lineTo(w * 0.38f, h * 0.30f)
                    lineTo(w * 0.30f, h * 0.38f)
                    lineTo(w * 0.30f, h * 0.52f)
                    lineTo(w * 0.56f, h * 0.52f)
                    lineTo(w * 0.40f, h * 0.68f)
                    close()
                }
                val lower = Path().apply {
                    moveTo(w * 0.86f, h * 0.34f)
                    lineTo(w * 0.86f, h * 0.72f)
                    lineTo(w * 0.72f, h * 0.86f)
                    lineTo(w * 0.22f, h * 0.86f)
                    lineTo(w * 0.38f, h * 0.70f)
                    lineTo(w * 0.68f, h * 0.70f)
                    lineTo(w * 0.68f, h * 0.52f)
                    close()
                }
                drawPath(upper, color = tint)
                drawPath(lower, color = tint)
            }
        }
    }
}

@Composable
fun AllRolesGridIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = w * 0.34f
        val r = CornerRadius(w * 0.08f, w * 0.08f)
        drawRoundRect(color, Offset(w * 0.12f, h * 0.12f), Size(s, s), r)
        drawRoundRect(color, Offset(w * 0.54f, h * 0.12f), Size(s, s), r)
        drawRoundRect(color, Offset(w * 0.12f, h * 0.54f), Size(s, s), r)
        drawRoundRect(color, Offset(w * 0.54f, h * 0.54f), Size(s, s), r)
    }
}

@Composable
fun ExpandPreviewIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.11f
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val tr = Path().apply {
            moveTo(w * 0.56f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.44f)
        }
        val bl = Path().apply {
            moveTo(w * 0.44f, h * 0.82f)
            lineTo(w * 0.18f, h * 0.82f)
            lineTo(w * 0.18f, h * 0.56f)
        }
        drawPath(tr, color = color, style = st)
        drawPath(bl, color = color, style = st)
        drawLine(color, Offset(w * 0.80f, h * 0.20f), Offset(w * 0.54f, h * 0.46f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.20f, h * 0.80f), Offset(w * 0.46f, h * 0.54f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun NavHeroIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        val r = CornerRadius(w * 0.10f, w * 0.10f)
        val s = w * 0.32f
        val st = Stroke(width = sw)
        drawRoundRect(color, Offset(w * 0.14f, h * 0.14f), Size(s, s), r, style = st)
        drawRoundRect(color, Offset(w * 0.54f, h * 0.14f), Size(s, s), r, style = st)
        drawRoundRect(color, Offset(w * 0.14f, h * 0.54f), Size(s, s), r, style = st)
        drawRoundRect(color, Offset(w * 0.54f, h * 0.54f), Size(s, s), r, style = st)
    }
}

@Composable
fun NavSkinsIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val top = Path().apply {
            moveTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.86f, h * 0.36f)
            lineTo(w * 0.50f, h * 0.56f)
            lineTo(w * 0.14f, h * 0.36f)
            close()
        }
        drawPath(top, color = color, style = st)
        val mid = Path().apply {
            moveTo(w * 0.14f, h * 0.54f)
            lineTo(w * 0.50f, h * 0.74f)
            lineTo(w * 0.86f, h * 0.54f)
        }
        drawPath(mid, color = color, style = st)
        val bot = Path().apply {
            moveTo(w * 0.14f, h * 0.70f)
            lineTo(w * 0.50f, h * 0.88f)
            lineTo(w * 0.86f, h * 0.70f)
        }
        drawPath(bot, color = color, style = st)
    }
}

@Composable
fun NavInstalledIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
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
fun NavSettingsIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        drawLine(color, Offset(w * 0.16f, h * 0.30f), Offset(w * 0.84f, h * 0.30f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.16f, h * 0.52f), Offset(w * 0.84f, h * 0.52f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.16f, h * 0.74f), Offset(w * 0.84f, h * 0.74f), strokeWidth = sw, cap = StrokeCap.Round)
        drawCircle(color, radius = w * 0.09f, center = Offset(w * 0.36f, h * 0.30f))
        drawCircle(color, radius = w * 0.09f, center = Offset(w * 0.64f, h * 0.52f))
        drawCircle(color, radius = w * 0.09f, center = Offset(w * 0.42f, h * 0.74f))
    }
}

@Composable
fun SearchIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 19.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.10f
        drawCircle(color = color, radius = w * 0.28f, center = Offset(w * 0.44f, h * 0.44f), style = Stroke(width = sw))
        drawLine(color, Offset(w * 0.65f, h * 0.65f), Offset(w * 0.86f, h * 0.86f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun CloseIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 17.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.11f
        drawLine(color, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun CheckIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 15.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.13f
        val p = Path().apply {
            moveTo(w * 0.20f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(p, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun RestoreIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 17.dp) {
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
fun ZipIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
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
fun FolderIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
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
fun TrashIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 17.dp) {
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
fun ShieldSafetyIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.10f
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.84f, h * 0.24f)
            lineTo(w * 0.84f, h * 0.52f)
            cubicTo(w * 0.84f, h * 0.74f, w * 0.65f, h * 0.86f, w * 0.50f, h * 0.92f)
            cubicTo(w * 0.35f, h * 0.86f, w * 0.16f, h * 0.74f, w * 0.16f, h * 0.52f)
            lineTo(w * 0.16f, h * 0.24f)
            close()
        }
        drawPath(shield, color = color.copy(alpha = 0.22f))
        drawPath(shield, color = color, style = Stroke(width = sw, join = StrokeJoin.Round))
        val check = Path().apply {
            moveTo(w * 0.35f, h * 0.52f)
            lineTo(w * 0.46f, h * 0.63f)
            lineTo(w * 0.67f, h * 0.38f)
        }
        drawPath(check, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun KeyIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 15.dp) {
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
fun LockIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 13.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.10f
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.30f, h * 0.14f),
            size = Size(w * 0.40f, h * 0.44f),
            style = Stroke(width = sw, cap = StrokeCap.Round),
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.22f, h * 0.44f),
            size = Size(w * 0.56f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = sw),
        )
    }
}
