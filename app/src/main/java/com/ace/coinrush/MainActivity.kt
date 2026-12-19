package com.ace.coinrush

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        val ctl = AppController(applicationContext)
        ctl.onLaunch()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF35E0C8),
                    background = Color(0xFF05090C),
                    surface = Color(0xFF0D171B)
                )
            ) {
                App(ctl)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
}

@Composable
fun App(ctl: AppController) {
    val cfg = LocalConfiguration.current
    val w = cfg.screenWidthDp
    val h = cfg.screenHeightDp
    if (h > w) {
        Box(
            Modifier.fillMaxSize().background(Color(0xFF05090C)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .requiredWidth(h.dp)
                    .requiredHeight(w.dp)
                    .graphicsLayer { rotationZ = 90f }
            ) {
                AppContent(ctl)
            }
        }
    } else {
        AppContent(ctl)
    }
}

@Composable
fun AppContent(ctl: AppController) {
    val scr = ctl.screen
    val anim = remember { Animatable(1f) }
    LaunchedEffect(scr) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(230, easing = FastOutSlowInEasing))
    }
    Box(
        Modifier.fillMaxSize().background(Color(0xFF05090C)).graphicsLayer {
            alpha = 0.15f + 0.85f * anim.value
            translationX = (1f - anim.value) * 48f
        }
    ) {
        when (scr) {
            Screen.MENU -> MenuScreen(ctl)
            Screen.CHAR_SELECT -> CharSelectScreen(ctl)
            Screen.WORLDS -> WorldMapScreen(ctl)
            Screen.HUB -> HubScreen(ctl)
            Screen.INVENTORY -> InventoryScreen(ctl)
            Screen.SHOP -> ShopScreen(ctl)
            Screen.TEXT -> TextCutscene(ctl)
            Screen.ANIM -> AnimCutscene(ctl)
            Screen.GAME -> GameScreen(ctl)
            Screen.SETTINGS -> SettingsScreen(ctl)
            Screen.LORE -> LoreScreen(ctl)
            Screen.BESTIARY -> BestiaryScreen(ctl)
            Screen.ACHIEVEMENTS -> AchievementsScreen(ctl)
        }
        ToastHost(ctl)
    }
}
