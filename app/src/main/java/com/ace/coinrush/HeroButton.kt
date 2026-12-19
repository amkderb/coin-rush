package com.ace.coinrush

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun BoxScope.MenuHeroButton(ctl: AppController) {
    Box(Modifier.align(Alignment.BottomEnd).padding(end = 38.dp, bottom = 14.dp)) {
        NeonButton("HERO", Color(0xFF8B7CFF), { ctl.go(Screen.CHAR_SELECT) }, Modifier.width(200.dp))
    }
}
