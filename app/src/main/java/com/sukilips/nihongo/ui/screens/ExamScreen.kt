package com.sukilips.nihongo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sukilips.nihongo.data.ItemType
import com.sukilips.nihongo.ui.AppViewModel
import com.sukilips.nihongo.ui.components.SectionTitle
import com.sukilips.nihongo.ui.components.StatCard

private val sectionNames = mapOf("moji" to "文字・語彙", "bunpou" to "文法", "dokkai" to "讀解", "choukai" to "聽解")

@Composable
fun ExamScreen(vm: AppViewModel, onStartQuiz: () -> Unit, onMistakes: () -> Unit) {
    val questions by vm.questions.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val mistakes by vm.mistakes.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("N5 測驗", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("題庫", "${questions.size}", Modifier.weight(1f))
            StatCard("錯題", "${mistakes.size}", Modifier.weight(1f))
            StatCard("練習次數", "${sessions.size}", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onStartQuiz, Modifier.fillMaxWidth().height(52.dp), enabled = questions.isNotEmpty()) { Text("開始隨堂測驗") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onMistakes, Modifier.fillMaxWidth()) { Text("錯題本") }

        SectionTitle("題型分布")
        sectionNames.forEach { (k, v) ->
            Text("$v：${questions.count { it.section == k }} 題", style = MaterialTheme.typography.bodyMedium)
        }
        SectionTitle("最近練習")
        if (sessions.isEmpty()) Text("尚無紀錄", style = MaterialTheme.typography.bodySmall)
        sessions.take(10).forEach { s ->
            Text("${s.itemType.name}  ${s.correct}/${s.reviewed}  ${s.durationSec}s", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(8.dp))
        Text("完整模擬試題（含聽解音檔、計時計分）於 v0.6 加入。", style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun QuizScreen(vm: AppViewModel, onBack: () -> Unit) {
    val all by vm.questions.collectAsStateWithLifecycle()
    val questions = remember(all) { all.shuffled().take(10) }
    var idx by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("隨堂測驗", style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = onBack) { Text("結束") }
        }
        Spacer(Modifier.height(12.dp))
        if (questions.isEmpty()) { Text("題庫尚無資料"); return }
        if (idx >= questions.size) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("測驗完成", style = MaterialTheme.typography.headlineSmall)
                Text("$score / ${questions.size}", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onBack) { Text("回測驗頁") }
            }
            return
        }
        val q = questions[idx]
        Text("${idx + 1} / ${questions.size}　${sectionNames[q.section] ?: q.section}", style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth()) { Text(q.stem, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium) }
        Spacer(Modifier.height(12.dp))
        q.options.forEachIndexed { i, opt ->
            val color = when {
                chosen == null -> MaterialTheme.colorScheme.surfaceVariant
                i == q.answerIdx -> MaterialTheme.colorScheme.secondaryContainer
                i == chosen -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = color)) {
                Text(
                    "${i + 1}. $opt",
                    Modifier.fillMaxWidth()
                        .clickable(enabled = chosen == null) { chosen = i; if (i == q.answerIdx) score++ }
                        .padding(14.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        if (chosen != null) {
            Spacer(Modifier.height(8.dp))
            if (q.explanationZh.isNotEmpty()) Text("解說：${q.explanationZh}", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { idx++; chosen = null }, Modifier.fillMaxWidth()) { Text("下一題") }
        }
    }
}

@Composable
fun MistakesScreen(vm: AppViewModel, onBack: () -> Unit) {
    val mistakes by vm.mistakes.collectAsStateWithLifecycle()
    val kana by vm.kana.collectAsStateWithLifecycle()
    val vocab by vm.vocab.collectAsStateWithLifecycle()
    val grammar by vm.grammar.collectAsStateWithLifecycle()
    val kanji by vm.kanji.collectAsStateWithLifecycle()
    val phrases by vm.phrases.collectAsStateWithLifecycle()

    fun label(type: ItemType, id: String): String = when (type) {
        ItemType.KANA -> kana.firstOrNull { it.id == id }?.let { "${it.char}（${it.romaji}）" }
        ItemType.VOCAB -> vocab.firstOrNull { it.id == id }?.let { "${it.word}（${it.meaningZh}）" }
        ItemType.GRAMMAR -> grammar.firstOrNull { it.id == id }?.pattern
        ItemType.KANJI -> kanji.firstOrNull { it.id == id }?.let { "${it.char}（${it.meaningZh}）" }
        ItemType.PHRASE -> phrases.firstOrNull { it.id == id }?.ja
        else -> null
    } ?: id

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("錯題本", style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = onBack) { Text("返回") }
        }
        Spacer(Modifier.height(8.dp))
        if (mistakes.isEmpty()) {
            Text("目前沒有錯題 🎉", Modifier.fillMaxWidth().padding(top = 40.dp), textAlign = TextAlign.Center)
            return
        }
        Text("答對一次即從錯題本移除。SRS 會自動把這些排進近期複習。", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(mistakes, key = { it.id }) { m ->
                Card(Modifier.fillMaxWidth()) {
                    Text("${m.itemType.name}　${label(m.itemType, m.itemId)}", Modifier.padding(12.dp))
                }
            }
        }
    }
}
