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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sukilips.nihongo.data.ItemType
import com.sukilips.nihongo.ui.AppViewModel
import com.sukilips.nihongo.ui.components.ProgressRow
import com.sukilips.nihongo.ui.components.SectionTitle
import com.sukilips.nihongo.ui.components.StatCard
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun DashboardScreen(vm: AppViewModel, onPractice: (ItemType) -> Unit, onMistakes: () -> Unit) {
    val ready by vm.ready.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val due by vm.dueCount.collectAsStateWithLifecycle()
    val reviews by vm.allReviews.collectAsStateWithLifecycle()
    val kana by vm.kana.collectAsStateWithLifecycle()
    val vocab by vm.vocab.collectAsStateWithLifecycle()
    val grammar by vm.grammar.collectAsStateWithLifecycle()
    val kanji by vm.kanji.collectAsStateWithLifecycle()
    val phrases by vm.phrases.collectAsStateWithLifecycle()
    val mistakes by vm.mistakes.collectAsStateWithLifecycle()

    if (!ready) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            CircularProgressIndicator(); Spacer(Modifier.height(12.dp)); Text("正在準備教材…")
        }
        return
    }

    val daysLeft = runCatching {
        ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(settings.tripDate))
    }.getOrDefault(0L)

    fun mastered(t: ItemType) = reviews.count { it.itemType == t && it.repetitions >= 3 }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("おはよう！", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text("今天也一起往東京前進一步", style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.padding(16.dp)) {
                Text("距離出發", style = MaterialTheme.typography.labelLarge)
                Text("$daysLeft 天", style = MaterialTheme.typography.displaySmall)
                Text("出發日 ${settings.tripDate}（可在設定調整）", style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("連續天數", "${stats?.streak ?: 0}", Modifier.weight(1f))
            StatCard("經驗值", "${stats?.xp ?: 0}", Modifier.weight(1f))
            StatCard("待複習", "$due", Modifier.weight(1f))
        }

        SectionTitle("今日任務")
        Text("目標：${settings.dailyGoal} 項複習。先清待複習，再學新內容。", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onPractice(ItemType.KANA) }, Modifier.weight(1f)) { Text("五十音") }
            Button(onClick = { onPractice(ItemType.VOCAB) }, Modifier.weight(1f)) { Text("單字") }
            Button(onClick = { onPractice(ItemType.PHRASE) }, Modifier.weight(1f)) { Text("會話") }
        }
        if (mistakes.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onMistakes, Modifier.fillMaxWidth()) { Text("錯題復仇戰（${mistakes.size} 題）") }
        }

        SectionTitle("N5 就緒度")
        ProgressRow("五十音", mastered(ItemType.KANA), kana.size)
        ProgressRow("詞彙", mastered(ItemType.VOCAB), vocab.size)
        ProgressRow("文法", mastered(ItemType.GRAMMAR), grammar.size)
        ProgressRow("漢字", mastered(ItemType.KANJI), kanji.size)
        ProgressRow("旅日會話", mastered(ItemType.PHRASE), phrases.size)

        Spacer(Modifier.height(24.dp))
        Text("v0.1.0 骨架版：內容為範例資料，正式教材於 v0.2 起分批加入。", style = MaterialTheme.typography.labelSmall)
    }
}
