package com.sukilips.nihongo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sukilips.nihongo.data.ItemType
import com.sukilips.nihongo.ui.AppViewModel

private val typeTitle = mapOf(
    ItemType.KANA to "五十音", ItemType.VOCAB to "單字", ItemType.GRAMMAR to "文法",
    ItemType.KANJI to "漢字", ItemType.PHRASE to "旅日會話", ItemType.QUESTION to "題目",
)

/** 通用閃卡練習：先想再翻，翻開後自評 4 級，寫回 SRS。 */
@Composable
fun PracticeScreen(vm: AppViewModel, type: ItemType, onBack: () -> Unit) {
    val s by vm.practice.collectAsStateWithLifecycle()
    LaunchedEffect(type) { vm.startPractice(type) }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${typeTitle[type]}練習", style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = onBack) { Text("結束") }
        }
        Spacer(Modifier.height(8.dp))

        when {
            s.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            s.finished -> FinishedView(s.correct, s.queue.size, onBack)
            else -> {
                val card = s.queue[s.index]
                LinearProgressIndicator(progress = { (s.index + 1f) / s.queue.size }, Modifier.fillMaxWidth())
                Text("${s.index + 1} / ${s.queue.size}", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(24.dp))

                Card(Modifier.fillMaxWidth().weight(1f)) {
                    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(card.front, fontSize = if (card.front.length <= 2) 96.sp else 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(20.dp))
                        if (s.revealed) {
                            Text(card.back, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                            if (card.hint.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text(card.hint, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(onClick = { vm.speak(card.speak) }) { Text("🔊 聽發音") }
                        } else {
                            Text("先在心裡想答案，再翻開", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                if (!s.revealed) {
                    Button(onClick = { vm.reveal() }, Modifier.fillMaxWidth().height(56.dp)) { Text("翻開答案", fontSize = 18.sp) }
                } else {
                    Text("你記得多牢？", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradeButton("忘了", Color(0xFFD32F2F), Modifier.weight(1f)) { vm.answer(1) }
                        GradeButton("困難", Color(0xFFF57C00), Modifier.weight(1f)) { vm.answer(3) }
                        GradeButton("記得", Color(0xFF388E3C), Modifier.weight(1f)) { vm.answer(4) }
                        GradeButton("很簡單", Color(0xFF1976D2), Modifier.weight(1f)) { vm.answer(5) }
                    }
                }
            }
        }
    }
}

@Composable
private fun GradeButton(label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White)) {
        Text(label)
    }
}

@Composable
private fun FinishedView(correct: Int, total: Int, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        val msg = when {
            total == 0 -> "目前沒有待複習項目，休息一下吧 ☕"
            correct == total -> "すごい！全部答對 🎉"
            correct >= total * 0.7 -> "いいね！繼續保持 👍"
            else -> "がんばって！錯的會再出現，別擔心 💪"
        }
        Text(msg, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        if (total > 0) Text("$correct / $total", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onBack) { Text("回上一頁") }
    }
}
