package com.yourssohail.composemechanicalkeyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourssohail.composemechanicalkeyboard.ui.keyboard.MechanicalKeyboard
import com.yourssohail.composemechanicalkeyboard.ui.keyboard.RgbControls
import com.yourssohail.composemechanicalkeyboard.ui.keyboard.RgbSettings

@Composable
internal fun KeyboardLabScreen() {
    var settings by remember { mutableStateOf(RgbSettings()) }
    val accent = Color.hsv(settings.hue, 0.9f, settings.brightness.coerceAtLeast(0.5f))

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF07070A))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "KEYFORGE",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                letterSpacing = 4.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "pure Compose · no images",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MechanicalKeyboard(
                settings = settings,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "60% QWERTY · 61 keys · no input",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF7A7A86),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "tap a keycap",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
            }
        }

        RgbControls(
            settings = settings,
            onSettingsChange = { settings = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
        )
    }
}
