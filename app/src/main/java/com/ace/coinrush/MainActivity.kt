package com.ace.coinrush

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
}

@Composable
fun App(ctl: AppController) {
    Box(Modifier.fillMaxSize().background(Color(0xFF05090C))) {
        when (ctl.screen) {
            Screen.MENU -> MenuScreen(ctl)
            Screen.CHAR_SELECT -> CharSelectScreen(ctl)
            Screen.WORLDS -> WorldSelectScreen(ctl)
            Screen.HUB -> HubScreen(ctl)
            Screen.INVENTORY -> InventoryScreen(ctl)
            Screen.TEXT -> TextCutscene(ctl)
            Screen.ANIM -> AnimCutscene(ctl)
            Screen.GAME -> GameScreen(ctl)
        }
    }
}
