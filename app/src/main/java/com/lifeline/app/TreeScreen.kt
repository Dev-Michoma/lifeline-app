package com.lifeline.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Placed(
    val person: Person,
    val count: Int,
    val color: Color,
    val quiet: Boolean,
    val nx: Dp,
    val ny: Dp,
    val ys: Dp,
    val stroke: Dp,
    val r: Dp
)

@Composable
fun TreeScreen(
    people: List<Person>,
    rangeDays: Int,
    onRange: (Int) -> Unit,
    onOpen: (String) -> Unit
) {
    val now = System.currentTimeMillis()
    val from = if (rangeDays <= 0) 0L else now - rangeDays * DAY
    val ranked = people
        .map { p -> p to p.calls.count { it.date >= from } }
        .filter { it.second > 0 }
        .sortedByDescending { it.second }
    val shown = ranked.take(10)

    Column(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
            Text("Lifeline", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RangeChip("7 days", rangeDays == 7) { onRange(7) }
                RangeChip("30 days", rangeDays == 30) { onRange(30) }
                RangeChip("1 year", rangeDays == 365) { onRange(365) }
                RangeChip("All", rangeDays == 0) { onRange(0) }
            }
            Spacer(Modifier.height(8.dp))
            val extra = if (ranked.size > shown.size) " Top ${shown.size} shown, see People for all." else ""
            Text(
                "${ranked.size} people. Thicker branch = more contact, dashed = going quiet.$extra",
                color = Muted,
                fontSize = 12.sp
            )
        }

        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val w = maxWidth
            val h = maxHeight
            val trunkBottom = h - 40.dp
            val nodeTop = 44.dp
            val nodeBottom = maxOf(trunkBottom - 130.dp, nodeTop + 1.dp)
            val n = shown.size
            val maxCount = (shown.firstOrNull()?.second ?: 1).toFloat()
            val step = if (n > 1) (nodeBottom - nodeTop) / (n - 1) else 0.dp

            val placed = shown.mapIndexed { i, pair ->
                val p = pair.first
                val cnt = pair.second
                val frac = cnt / maxCount
                val side = if (i % 2 == 0) -1f else 1f
                val spread = 0.20f + 0.07f * (i % 3)
                val quiet = now - p.lastDate > 14 * DAY
                val ny = nodeTop + step * i
                Placed(
                    person = p,
                    count = cnt,
                    color = if (quiet) Quiet else Palette[i % Palette.size],
                    quiet = quiet,
                    nx = w / 2 + w * (spread * side),
                    ny = ny,
                    ys = minOf(ny + 150.dp, trunkBottom - 20.dp),
                    stroke = 3.dp + 9.dp * frac,
                    r = 18.dp + 14.dp * frac
                )
            }
            val trunkTop = (placed.minOfOrNull { it.ys } ?: trunkBottom) - 14.dp

            if (placed.isEmpty()) {
                Text(
                    "No calls in this period.",
                    color = Muted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2
                if (placed.isNotEmpty()) {
                    drawRoundRect(
                        color = Trunk,
                        topLeft = Offset(cx - 6.dp.toPx(), trunkTop.toPx()),
                        size = Size(12.dp.toPx(), (trunkBottom - trunkTop).toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                }
                placed.forEach { b ->
                    val ys = b.ys.toPx()
                    val ny = b.ny.toPx()
                    val nx = b.nx.toPx()
                    val dy = ys - ny
                    val path = Path().apply {
                        moveTo(cx, ys)
                        cubicTo(cx, ys - dy * 0.5f, nx, ys - dy * 0.5f, nx, ny)
                    }
                    drawPath(
                        path = path,
                        color = b.color,
                        style = Stroke(
                            width = b.stroke.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = if (b.quiet) {
                                PathEffect.dashPathEffect(floatArrayOf(2f, 7.dp.toPx()))
                            } else null
                        )
                    )
                }
            }

            placed.forEach { b ->
                Column(
                    Modifier
                        .offset(x = b.nx - 45.dp, y = b.ny - b.r)
                        .width(90.dp)
                        .clickable { onOpen(b.person.key) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Avatar(b.person.name, b.color, b.r * 2, border = if (b.quiet) 2.dp else 3.dp)
                    Text(
                        b.person.name,
                        color = if (b.quiet) Muted else TextMain,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        if (b.count == 1) "1 call" else "${b.count} calls",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .size(60.dp)
                    .background(Trunk, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("You", color = OnAmber, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
