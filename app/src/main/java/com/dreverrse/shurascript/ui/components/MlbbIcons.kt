package com.dreverrse.shurascript.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dreverrse.shurascript.R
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
 * Crisp MLBB 5-lane role emblems (Jungler, EXP Lane, Mid Lane, Gold Lane, Roam)
 * rendered from high-resolution transparent monochrome drawables tinted to the role color.
 */
@Composable
fun MlbbRoleIcon(
    role: MlbbRole,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = role.glow,
    contentDescription: String? = null,
) {
    val resId = when (role) {
        MlbbRole.JUNGLER -> R.drawable.ic_role_jungler
        MlbbRole.EXP_LANE -> R.drawable.ic_role_exp
        MlbbRole.MID_LANE -> R.drawable.ic_role_mid
        MlbbRole.GOLD_LANE -> R.drawable.ic_role_gold
        MlbbRole.ROAM -> R.drawable.ic_role_roam
    }
    Image(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier.size(size),
    )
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
fun ArrowRightIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.105f
        drawLine(color, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), strokeWidth = sw, cap = StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.54f, h * 0.26f)
            lineTo(w * 0.78f, h * 0.50f)
            lineTo(w * 0.54f, h * 0.74f)
        }
        drawPath(head, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ArrowLeftIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.105f
        drawLine(color, Offset(w * 0.78f, h * 0.50f), Offset(w * 0.22f, h * 0.50f), strokeWidth = sw, cap = StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.46f, h * 0.26f)
            lineTo(w * 0.22f, h * 0.50f)
            lineTo(w * 0.46f, h * 0.74f)
        }
        drawPath(head, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun TripleChevronIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.105f
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        listOf(0.20f, 0.44f, 0.68f).forEach { x ->
            val p = Path().apply {
                moveTo(w * x, h * 0.30f)
                lineTo(w * (x + 0.14f), h * 0.50f)
                lineTo(w * x, h * 0.70f)
            }
            drawPath(p, color = color, style = st)
        }
    }
}

/**
 * Minimalist Compass / Explore navigation icon.
 */
@Composable
fun NavHeroIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = color,
            radius = w * 0.38f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = st,
        )
        val needle = Path().apply {
            moveTo(w * 0.65f, h * 0.35f)
            lineTo(w * 0.55f, h * 0.55f)
            lineTo(w * 0.35f, h * 0.65f)
            lineTo(w * 0.45f, h * 0.45f)
            close()
        }
        drawPath(needle, color = color, style = st)
        drawCircle(color = color, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.50f))
    }
}

/**
 * Minimalist Faceted Diamond / Skins navigation icon.
 */
@Composable
fun NavSkinsIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val gem = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.84f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.88f)
            lineTo(w * 0.16f, h * 0.44f)
            close()
        }
        drawPath(gem, color = color, style = st)
        drawLine(color, Offset(w * 0.18f, h * 0.44f), Offset(w * 0.82f, h * 0.44f), strokeWidth = sw * 0.88f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.36f, h * 0.44f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.64f, h * 0.44f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
    }
}

/**
 * Minimalist Bookmark-Check navigation icon for Installed skins.
 */
@Composable
fun NavInstalledIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = this.size.minDimension * 0.085f
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val bookmark = Path().apply {
            moveTo(w * 0.24f, h * 0.22f)
            quadraticTo(w * 0.24f, h * 0.14f, w * 0.32f, h * 0.14f)
            lineTo(w * 0.68f, h * 0.14f)
            quadraticTo(w * 0.76f, h * 0.14f, w * 0.76f, h * 0.22f)
            lineTo(w * 0.76f, h * 0.84f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.24f, h * 0.84f)
            close()
        }
        drawPath(bookmark, color = color, style = st)
        val check = Path().apply {
            moveTo(w * 0.39f, h * 0.42f)
            lineTo(w * 0.47f, h * 0.50f)
            lineTo(w * 0.62f, h * 0.34f)
        }
        drawPath(check, color = color, style = st)
    }
}

/**
 * Minimalist 6-tooth thin-line Cog / Gear navigation icon matching the reference.
 */
@Composable
fun NavSettingsIcon(color: Color, modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.50f
        val cy = h * 0.50f
        val sw = this.size.minDimension * 0.085f
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Smooth 6-lobed rounded gear silhouette
        val rOuter = w * 0.39f
        val rInner = w * 0.29f
        val gear = Path()
        val steps = 36
        for (i in 0..steps) {
            val angle = (i.toDouble() / steps) * 2.0 * Math.PI
            val wave = (kotlin.math.cos(6.0 * angle) + 1.0) * 0.5
            val r = rInner + (rOuter - rInner) * wave.toFloat()
            val x = cx + r * kotlin.math.cos(angle).toFloat()
            val y = cy + r * kotlin.math.sin(angle).toFloat()
            if (i == 0) gear.moveTo(x, y) else gear.lineTo(x, y)
        }
        gear.close()
        drawPath(gear, color = color, style = st)
        drawCircle(color = color, radius = w * 0.125f, center = Offset(cx, cy), style = st)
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
