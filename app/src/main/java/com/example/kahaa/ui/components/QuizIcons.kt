package com.example.kahaa.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kahaa.ui.theme.QuizDarkInk
import com.example.kahaa.ui.theme.QuizYellow

@Composable
fun QuestionMarkLogoTile(
    size: Dp = 64.dp,
    fontSize: TextUnit = 32.sp,
    tiltDegrees: Float = -8f,
    cornerRadius: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .rotate(tiltDegrees)
    ) {
        // Offset shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 4.dp)
                .clip(RoundedCornerShape(cornerRadius))
                .background(QuizDarkInk)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(cornerRadius))
                .background(QuizYellow)
                .border(2.5.dp, QuizDarkInk, RoundedCornerShape(cornerRadius)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "?",
                color = QuizDarkInk,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun HomeNavIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(w * 0.15f, h * 0.45f)
            lineTo(w * 0.5f, h * 0.14f)
            lineTo(w * 0.85f, h * 0.45f)
            lineTo(w * 0.85f, h * 0.86f)
            lineTo(w * 0.62f, h * 0.86f)
            lineTo(w * 0.62f, h * 0.58f)
            lineTo(w * 0.38f, h * 0.58f)
            lineTo(w * 0.38f, h * 0.86f)
            lineTo(w * 0.15f, h * 0.86f)
            close()
        }
        drawPath(path, color = color, style = stroke)
    }
}

@Composable
fun CalendarNavIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.14f, h * 0.22f),
            size = Size(w * 0.72f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
            style = stroke
        )
        drawLine(color, Offset(w * 0.14f, h * 0.42f), Offset(w * 0.86f, h * 0.42f), strokeWidth = w * 0.1f)
        drawLine(color, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.28f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.66f, h * 0.12f), Offset(w * 0.66f, h * 0.28f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
    }
}

@Composable
fun UserNavIcon(color: Color, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = color,
            radius = w * 0.18f,
            center = Offset(w * 0.5f, h * 0.32f),
            style = stroke
        )
        val bodyPath = Path().apply {
            moveTo(w * 0.2f, h * 0.84f)
            quadraticTo(w * 0.2f, h * 0.58f, w * 0.5f, h * 0.58f)
            quadraticTo(w * 0.8f, h * 0.58f, w * 0.8f, h * 0.84f)
        }
        drawPath(bodyPath, color = color, style = stroke)
    }
}

@Composable
fun BackChevronIcon(color: Color = QuizDarkInk, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.65f, h * 0.2f)
            lineTo(w * 0.32f, h * 0.5f)
            lineTo(w * 0.65f, h * 0.8f)
        }
        drawPath(
            path,
            color = color,
            style = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun ChevronDownIcon(color: Color = QuizDarkInk, modifier: Modifier = Modifier.size(14.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.2f, h * 0.36f)
            lineTo(w * 0.5f, h * 0.68f)
            lineTo(w * 0.8f, h * 0.36f)
        }
        drawPath(
            path,
            color = color,
            style = Stroke(width = w * 0.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun CloseXIcon(color: Color = QuizDarkInk, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.14f
        drawLine(color, Offset(w * 0.22f, h * 0.22f), Offset(w * 0.78f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.78f, h * 0.22f), Offset(w * 0.22f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun CheckIcon(color: Color = QuizDarkInk, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.2f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(
            path,
            color = color,
            style = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun ClockIcon(color: Color = QuizDarkInk, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.11f
        drawCircle(color = color, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(sw))
        drawLine(color, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.3f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.66f, h * 0.58f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun TrophyIcon(color: Color = QuizDarkInk, modifier: Modifier = Modifier.size(22.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.1f
        val cup = Path().apply {
            moveTo(w * 0.3f, h * 0.2f)
            lineTo(w * 0.7f, h * 0.2f)
            lineTo(w * 0.66f, h * 0.48f)
            quadraticTo(w * 0.5f, h * 0.66f, w * 0.34f, h * 0.48f)
            close()
        }
        drawPath(cup, color = color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Handles
        drawArc(
            color = color,
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.16f, h * 0.2f),
            style = Stroke(sw, cap = StrokeCap.Round)
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.68f, h * 0.24f),
            size = Size(w * 0.16f, h * 0.2f),
            style = Stroke(sw, cap = StrokeCap.Round)
        )
        // Stem & base
        drawLine(color, Offset(w * 0.5f, h * 0.57f), Offset(w * 0.5f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.34f, h * 0.78f), Offset(w * 0.66f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
fun SquareOutlineIcon(color: Color = QuizDarkInk, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.18f, h * 0.18f),
            size = Size(w * 0.64f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            style = Stroke(width = w * 0.11f)
        )
    }
}

@Composable
fun DashboardGridIcon(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.1f
        val box = w * 0.3f
        val r = CornerRadius(w * 0.08f, w * 0.08f)
        drawRoundRect(color, Offset(w * 0.14f, h * 0.14f), Size(box, box), r, style = Stroke(sw))
        drawRoundRect(color, Offset(w * 0.56f, h * 0.14f), Size(box, box), r, style = Stroke(sw))
        drawRoundRect(color, Offset(w * 0.14f, h * 0.56f), Size(box, box), r, style = Stroke(sw))
        drawRoundRect(color, Offset(w * 0.56f, h * 0.56f), Size(box, box), r, style = Stroke(sw))
    }
}

@Composable
fun TagIcon(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.2f, h * 0.2f)
            lineTo(w * 0.52f, h * 0.2f)
            lineTo(w * 0.84f, h * 0.52f)
            lineTo(w * 0.52f, h * 0.84f)
            lineTo(w * 0.2f, h * 0.52f)
            close()
        }
        drawPath(path, color = color, style = Stroke(w * 0.1f, join = StrokeJoin.Round))
        drawCircle(color, radius = w * 0.06f, center = Offset(w * 0.36f, h * 0.36f))
    }
}

@Composable
fun ListBulletsIcon(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.11f
        listOf(0.28f, 0.5f, 0.72f).forEach { y ->
            drawCircle(color, radius = w * 0.055f, center = Offset(w * 0.2f, h * y))
            drawLine(color, Offset(w * 0.36f, h * y), Offset(w * 0.84f, h * y), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun UploadArrowIcon(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.11f
        drawLine(color, Offset(w * 0.5f, h * 0.68f), Offset(w * 0.5f, h * 0.2f), strokeWidth = sw, cap = StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.3f, h * 0.38f)
            lineTo(w * 0.5f, h * 0.18f)
            lineTo(w * 0.7f, h * 0.38f)
        }
        drawPath(head, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.22f, h * 0.82f), Offset(w * 0.78f, h * 0.82f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}
