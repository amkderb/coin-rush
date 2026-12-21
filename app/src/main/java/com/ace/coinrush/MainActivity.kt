package com.ace.coinrush

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    private lateinit var ctl: AppController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        ctl = AppController(applicationContext)
        if (intent?.getBooleanExtra("seed_ngplus_full", false) == true) ctl.seedNgPlusFull()
        if (intent?.getBooleanExtra("seed_ngplus_ready", false) == true) ctl.seedNgPlusReady()
        if (intent?.getBooleanExtra("seed_records", false) == true) ctl.seedRecords()
        if (intent?.getBooleanExtra("seed_221", false) == true) ctl.seed221()
        if (intent?.getBooleanExtra("seed_221_betray", false) == true) ctl.seedBetray221()
        ctl.onLaunch()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!ctl.handleBack()) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        })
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

    // 2.3: controller and keyboard input for the game, plus remap capture in Settings.
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val c = ctl
        if (c.remapTarget.isNotEmpty()) {
            if (event.action == KeyEvent.ACTION_DOWN) c.applyRemap(c.remapTarget, event.keyCode)
            return true
        }
        val eng = c.engine
        if (eng != null && c.screen == Screen.GAME) {
            val down = event.action == KeyEvent.ACTION_DOWN
            val up = event.action == KeyEvent.ACTION_UP
            if (down || up) {
                val kc = event.keyCode
                val s = c.save
                if (kc == s.ctrlJump || kc == KeyEvent.KEYCODE_SPACE || kc == KeyEvent.KEYCODE_W) {
                    if (down) eng.jumpQueued = true
                    return true
                }
                if (kc == s.ctrlAttack || kc == KeyEvent.KEYCODE_J || kc == KeyEvent.KEYCODE_X) {
                    eng.inAttack = down
                    return true
                }
                if (kc == s.ctrlSprint || kc == KeyEvent.KEYCODE_K || kc == KeyEvent.KEYCODE_SHIFT_LEFT) {
                    eng.inSprint = down
                    return true
                }
                // 2.19: Sword Art bound key (Y on a controller, L on a keyboard by default)
                if (kc == s.ctrlArt || kc == KeyEvent.KEYCODE_L) {
                    if (down) eng.artQueued = true
                    return true
                }
                if (kc == s.ctrlPause || kc == KeyEvent.KEYCODE_ESCAPE || kc == KeyEvent.KEYCODE_ENTER || kc == KeyEvent.KEYCODE_P) {
                    if (down) {
                        if (eng.state == GameState.PLAY) {
                            eng.inLeft = false
                            eng.inRight = false
                            eng.inSprint = false
                            eng.inAttack = false
                            eng.jumpQueued = false
                            eng.state = GameState.PAUSED
                        } else if (eng.state == GameState.PAUSED) {
                            eng.state = GameState.PLAY
                        }
                    }
                    return true
                }
                if (kc == s.ctrlLeft || kc == KeyEvent.KEYCODE_A || kc == KeyEvent.KEYCODE_DPAD_LEFT) {
                    eng.inLeft = down
                    return true
                }
                if (kc == s.ctrlRight || kc == KeyEvent.KEYCODE_D || kc == KeyEvent.KEYCODE_DPAD_RIGHT) {
                    eng.inRight = down
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    // Left stick / d-pad hat on a gamepad, read as an analog horizontal axis.
    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        val eng = ctl.engine
        if (eng != null && ctl.screen == Screen.GAME && event.action == MotionEvent.ACTION_MOVE) {
            val ax = event.getAxisValue(MotionEvent.AXIS_X)
            val hat = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            val v = if (kotlin.math.abs(hat) > 0.5f) hat else ax
            eng.padX = if (kotlin.math.abs(v) > 0.25f) v else 0f
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun onPause() {
        super.onPause()
        ctl.onAppPaused()
        Sound.pauseMusic()
    }

    override fun onResume() {
        super.onResume()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        Sound.resumeMusic()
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
    val dir = if (Lang.arabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides dir) {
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
                Screen.RECORDS -> RecordsScreen(ctl)
            }
            ToastHost(ctl)
        }
    }
}
