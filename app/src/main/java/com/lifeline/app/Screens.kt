package com.lifeline.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun colorFor(key: String): Color =
    Palette[(key.hashCode() and 0x7fffffff) % Palette.size]

fun dial(ctx: Context, number: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number))))
    } catch (e: Exception) {
        // no dialer available
    }
}

fun openAppSettings(ctx: Context) {
    try {
        ctx.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", ctx.packageName, null))
        )
    } catch (e: Exception) {
        // ignore
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = OnAmber)
    ) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun SecondaryButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Amber)
    ) { Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium) }
}

// ---------------------------------------------------------------- Permission

@Composable
fun PermissionScreen(onGrant: () -> Unit, onSample: () -> Unit, onSettings: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            "See who your life is made of",
            color = TextMain,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 34.sp
        )
        Text(
            "Lifeline reads your call log and grows it into a tree. Frequent contacts get thick branches. Fading ones get thin.",
            color = Muted,
            fontSize = 15.sp
        )
        InfoCard("Stays on your phone", "Everything is worked out on this device. Nothing is uploaded and the app has no internet access.", Amber)
        InfoCard("Metadata only", "Who, when and how long. Never call audio or message text.", Teal)
        InfoCard("You stay in control", "Hide anyone from the tree, or reset the app's settings at any time.", Lilac)
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Allow call log access", onGrant)
        SecondaryButton("Try with sample data first", onSample)
        Text(
            "If the permission prompt does not appear, open the app's settings and allow Call logs.",
            color = Muted,
            fontSize = 12.sp
        )
        SecondaryButton("Open app settings", onSettings)
    }
}

@Composable
private fun InfoCard(title: String, body: String, color: Color) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Surface2, androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(title, color = color, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(body, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

// ---------------------------------------------------------------- People

@Composable
fun PeopleScreen(people: List<Person>, onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg).padding(horizontal = 20.dp)) {
        Text(
            "People",
            color = TextMain,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text("${people.size} people, most contact first", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        if (people.isEmpty()) {
            Text("No calls found yet.", color = Muted, fontSize = 14.sp)
        }
        LazyColumn(Modifier.fillMaxSize()) {
            items(people, key = { it.key }) { p ->
                PersonRow(
                    p,
                    "${p.total} calls, last ${ago(p.lastDate).lowercase()}",
                    colorFor(p.key),
                    onClick = { onOpen(p.key) }
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Person

@Composable
fun PersonScreen(p: Person, onBack: () -> Unit, onHide: () -> Unit) {
    val ctx = LocalContext.current
    val now = System.currentTimeMillis()
    val color = colorFor(p.key)
    val answered = p.calls.filter { it.duration > 0 }
    val avg = if (answered.isEmpty()) 0L else answered.sumOf { it.duration } / answered.size
    val last30 = p.calls.count { it.date >= now - 30 * DAY }
    val weeks = IntArray(12)
    p.calls.forEach {
        val w = ((now - it.date) / WEEK).toInt()
        if (w in 0..11) weeks[11 - w]++
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Box(
            Modifier
                .heightIn(min = 48.dp)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.CenterStart
        ) { Text("‹ Back", color = Muted, fontSize = 15.sp, fontWeight = FontWeight.Medium) }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Avatar(p.name, color, 72.dp, border = 5.dp)
            Column {
                Text(p.name, color = TextMain, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                Text("In your log since ${fmtMonth(p.firstDate)}", color = Muted, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("$last30", "calls, 30 days", color, Modifier.weight(1f))
            StatTile(fmtDuration(avg), "average call", color, Modifier.weight(1f))
            StatTile(ago(p.lastDate), "last contact", color, Modifier.weight(1f))
        }

        SectionTitle("Rhythm, last 12 weeks")
        Bars(weeks.toList(), emptyList())
        Text("12 weeks ago to this week", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))

        SectionTitle("Recent calls")
        p.calls.take(10).forEach { c ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        typeLabel(c.type),
                        color = if (c.type == 3) Coral else TextMain,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(fmtDate(c.date), color = Muted, fontSize = 12.sp)
                }
                Text(if (c.type == 3) "Call back?" else fmtDuration(c.duration), color = Muted, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
        PrimaryButton("Call ${p.name}") { dial(ctx, p.number) }
        Spacer(Modifier.height(8.dp))
        SecondaryButton("Hide from my tree", onHide)
        Spacer(Modifier.height(24.dp))
    }
}

// ---------------------------------------------------------------- Insights

@Composable
fun InsightsScreen(people: List<Person>, onOpen: (String) -> Unit) {
    val now = System.currentTimeMillis()
    val curFrom = now - 30 * DAY
    val prevFrom = now - 60 * DAY
    val stats = people.map { p ->
        Triple(
            p,
            p.calls.count { it.date >= curFrom },
            p.calls.count { it.date >= prevFrom && it.date < curFrom }
        )
    }
    val inTouch = stats.count { it.second > 0 }
    val talk = people.sumOf { p -> p.calls.filter { it.date >= curFrom }.sumOf { it.duration } }
    val quiet = stats
        .filter { it.third >= 2 && it.second * 3 <= it.third }
        .sortedByDescending { it.third - it.second }
        .take(5)
    val fresh = stats
        .filter { it.first.firstDate >= curFrom }
        .sortedByDescending { it.second }
        .take(5)
    val byDay = IntArray(7)
    people.forEach { p -> p.calls.filter { it.date >= curFrom }.forEach { byDay[weekdayIndex(it.date)]++ } }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Text(
            "Insights",
            color = TextMain,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text("Last 30 days, compared with the 30 before", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("$inTouch", "people in touch", Amber, Modifier.weight(1f))
            StatTile(fmtDuration(talk), "total talk time", Teal, Modifier.weight(1f))
        }

        SectionTitle("Branches going quiet")
        if (quiet.isEmpty()) Text("Nobody is fading. Nice.", color = Muted, fontSize = 13.sp)
        quiet.forEach { (p, cur, prev) ->
            PersonRow(
                p,
                if (cur == 0) "Last call ${ago(p.lastDate).lowercase()}" else "Down from $prev calls to $cur",
                Quiet,
                onClick = { onOpen(p.key) },
                action = "Reconnect"
            )
        }

        SectionTitle("New branches")
        if (fresh.isEmpty()) Text("No new people in the last 30 days.", color = Muted, fontSize = 13.sp)
        fresh.forEach { (p, cur, _) ->
            PersonRow(
                p,
                "First call ${ago(p.firstDate).lowercase()}, $cur calls since",
                colorFor(p.key),
                onClick = { onOpen(p.key) }
            )
        }

        SectionTitle("When you talk most")
        Bars(byDay.toList(), listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), 70.dp)
        Spacer(Modifier.height(24.dp))
    }
}

// ---------------------------------------------------------------- Privacy

@Composable
fun PrivacyScreen(
    hasPermission: Boolean,
    useSample: Boolean,
    hidden: List<Person>,
    onGrant: () -> Unit,
    onSettings: () -> Unit,
    onSample: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onUnhide: (String) -> Unit,
    onResetAll: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Text(
            "Privacy",
            color = TextMain,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            "Lifeline reads call history (number, name, time, length, type) on this phone only. It never reads call audio or messages and it never connects to the internet.",
            color = Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        SectionTitle("Call log access")
        Text(
            if (hasPermission) "Allowed" else "Not allowed",
            color = if (hasPermission) Teal else Coral,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        if (!hasPermission) {
            PrimaryButton("Allow call log access", onGrant)
            Spacer(Modifier.height(8.dp))
            SecondaryButton("Open app settings", onSettings)
        } else {
            SecondaryButton("Reload call log", onRefresh)
        }

        SectionTitle("Sample data")
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Use made-up calls instead of mine", color = TextMain, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Switch(checked = useSample, onCheckedChange = onSample)
        }

        SectionTitle("Hidden people")
        if (hidden.isEmpty()) Text("Nobody is hidden.", color = Muted, fontSize = 13.sp)
        hidden.forEach { p ->
            PersonRow(p, "Tap to show again", Quiet, onClick = { onUnhide(p.key) }, action = "Unhide")
        }

        Spacer(Modifier.height(20.dp))
        SecondaryButton("Reset hidden people and settings", onResetAll)
        Text(
            "This only clears Lifeline's own settings. Your phone's call log is never changed.",
            color = Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
        )
    }
}
