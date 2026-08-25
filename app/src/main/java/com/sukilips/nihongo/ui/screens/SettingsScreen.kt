package com.sukilips.nihongo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sukilips.nihongo.core.settings.ThemeMode
import com.sukilips.nihongo.ui.AppViewModel
import com.sukilips.nihongo.ui.components.SectionTitle
import java.time.LocalDate

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    var trip by remember { mutableStateOf(s.tripDate) }
    var tripError by remember { mutableStateOf(false) }
    LaunchedEffect(s.tripDate) { trip = s.tripDate }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("設定", style = MaterialTheme.typography.headlineSmall)

        SectionTitle("外觀")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = s.themeMode == ThemeMode.SYSTEM, onClick = { vm.setTheme(ThemeMode.SYSTEM) }, label = { Text("跟隨系統") })
            FilterChip(selected = s.themeMode == ThemeMode.LIGHT, onClick = { vm.setTheme(ThemeMode.LIGHT) }, label = { Text("淺色") })
            FilterChip(selected = s.themeMode == ThemeMode.DARK, onClick = { vm.setTheme(ThemeMode.DARK) }, label = { Text("夜間") })
        }

        SectionTitle("赴日出發日")
        OutlinedTextField(
            value = trip,
            onValueChange = { trip = it; tripError = false },
            label = { Text("yyyy-MM-dd") },
            isError = tripError,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        Button(onClick = {
            if (runCatching { LocalDate.parse(trip) }.isSuccess) vm.setTripDate(trip) else tripError = true
        }) { Text("儲存出發日") }

        SectionTitle("每日目標（複習項數）：${s.dailyGoal}")
        Slider(value = s.dailyGoal.toFloat(), onValueChange = { vm.setDailyGoal(it.toInt()) }, valueRange = 5f..100f, steps = 18)

        SectionTitle("朗讀語速：${"%.2f".format(s.ttsRate)}x")
        Slider(value = s.ttsRate, onValueChange = { vm.setTtsRate(it) }, valueRange = 0.5f..1.3f, steps = 15)
        OutlinedButton(onClick = { vm.speak("こんにちは、はじめまして。") }) { Text("🔊 試聽") }
        Text("建議從 0.7x 起步，聽得順再加快。", style = MaterialTheme.typography.labelSmall)

        SectionTitle("關於")
        Text("和語塾 v0.1.0（骨架版）", style = MaterialTheme.typography.bodyMedium)
        Text("路線：v0.2 五十音完整 → v0.3 旅日會話＋詞彙 → v0.4 文法 → v0.5 漢字 → v0.6 題庫 → v1.0 衝刺模式", style = MaterialTheme.typography.labelSmall)
    }
}
