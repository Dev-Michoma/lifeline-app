package com.lifeline.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LifelineTheme {
                LifelineApp()
            }
        }
    }
}

private fun callLogAllowed(ctx: Context): Boolean =
    ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CALL_LOG) ==
        PackageManager.PERMISSION_GRANTED

@Composable
fun LifelineApp() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("lifeline", Context.MODE_PRIVATE) }

    var useSample by remember { mutableStateOf(prefs.getBoolean("sample", false)) }
    var hasPerm by remember { mutableStateOf(callLogAllowed(ctx)) }
    var hidden by remember { mutableStateOf((prefs.getStringSet("hidden", emptySet()) ?: emptySet()).toSet()) }
    var calls by remember { mutableStateOf<List<CallEntry>>(emptyList()) }
    var reload by remember { mutableStateOf(0) }
    var tab by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var rangeDays by remember { mutableStateOf(30) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPerm = granted
    }

    // Re-check the permission and reload the log whenever the app comes back to the front.
    DisposableEffect(ctx) {
        val activity = ctx as? ComponentActivity
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPerm = callLogAllowed(ctx)
                reload++
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }

    LaunchedEffect(hasPerm, useSample, reload) {
        calls = withContext(Dispatchers.IO) {
            when {
                useSample -> CallLoader.sample()
                hasPerm -> CallLoader.load(ctx)
                else -> emptyList()
            }
        }
    }

    fun saveHidden(set: Set<String>) {
        hidden = set
        prefs.edit().putStringSet("hidden", set).apply()
    }

    val everyone = remember(calls) { buildPeople(calls, emptySet()) }
    val people = remember(calls, hidden) { buildPeople(calls, hidden) }

    if (!useSample && !hasPerm) {
        PermissionScreen(
            onGrant = { launcher.launch(Manifest.permission.READ_CALL_LOG) },
            onSample = {
                useSample = true
                prefs.edit().putBoolean("sample", true).apply()
            },
            onSettings = { openAppSettings(ctx) }
        )
        return
    }

    BackHandler(enabled = selected != null) { selected = null }
    val sel = selected?.let { k -> people.firstOrNull { it.key == k } }

    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = Amber,
        selectedTextColor = Amber,
        indicatorColor = Line,
        unselectedIconColor = Muted,
        unselectedTextColor = Muted
    )

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = NavBg) {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0; selected = null },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Tree") },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1; selected = null },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("People") },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2; selected = null },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    label = { Text("Insights") },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = tab == 3,
                    onClick = { tab = 3; selected = null },
                    icon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    label = { Text("Privacy") },
                    colors = navColors
                )
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad)) {
            if (sel != null) {
                PersonScreen(
                    p = sel,
                    onBack = { selected = null },
                    onHide = {
                        saveHidden(hidden + sel.key)
                        selected = null
                    }
                )
            } else {
                when (tab) {
                    0 -> TreeScreen(people, rangeDays, { rangeDays = it }, { selected = it })
                    1 -> PeopleScreen(people) { selected = it }
                    2 -> InsightsScreen(people) { selected = it }
                    else -> PrivacyScreen(
                        hasPermission = hasPerm,
                        useSample = useSample,
                        hidden = everyone.filter { it.key in hidden },
                        onGrant = { launcher.launch(Manifest.permission.READ_CALL_LOG) },
                        onSettings = { openAppSettings(ctx) },
                        onSample = {
                            useSample = it
                            prefs.edit().putBoolean("sample", it).apply()
                        },
                        onRefresh = { reload++ },
                        onUnhide = { saveHidden(hidden - it) },
                        onResetAll = {
                            saveHidden(emptySet())
                            useSample = false
                            prefs.edit().putBoolean("sample", false).apply()
                        }
                    )
                }
            }
        }
    }
}
