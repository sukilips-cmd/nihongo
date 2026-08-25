package com.sukilips.nihongo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sukilips.nihongo.data.ItemType
import com.sukilips.nihongo.ui.AppViewModel

private val groupLabels = listOf("seion" to "清音", "dakuon" to "濁音", "handakuon" to "半濁音", "youon" to "拗音")

@Composable
fun KanaScreen(vm: AppViewModel, onDetail: (String) -> Unit, onPractice: () -> Unit) {
    val kana by vm.kana.collectAsStateWithLifecycle()
    val reviews by vm.allReviews.collectAsStateWithLifecycle()
    var script by remember { mutableStateOf("hira") }
    var group by remember { mutableStateOf("seion") }
    val shown = kana.filter { it.script == script && it.group == group }
    val learned = reviews.filter { it.itemType == ItemType.KANA }.associateBy { it.itemId }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("五十音", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = script == "hira", onClick = { script = "hira" }, label = { Text("平假名") })
            FilterChip(selected = script == "kata", onClick = { script = "kata" }, label = { Text("片假名") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            groupLabels.forEach { (k, l) ->
                FilterChip(selected = group == k, onClick = { group = k }, label = { Text(l) })
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onPractice, Modifier.fillMaxWidth()) { Text("開始五十音練習") }
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(5), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(shown, key = { it.id }) { k ->
                val st = learned[k.id]
                val bg = when {
                    st == null -> MaterialTheme.colorScheme.surfaceVariant
                    st.repetitions >= 3 -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.primaryContainer
                }
                Card(Modifier.aspectRatio(1f).clickable { onDetail(k.id) }, colors = CardDefaults.cardColors(containerColor = bg)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(k.char, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Text(k.romaji, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KanaDetailScreen(vm: AppViewModel, id: String, onBack: () -> Unit) {
    val kana by vm.kana.collectAsStateWithLifecycle()
    val k = kana.firstOrNull { it.id == id }
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (k == null) { Text("找不到資料"); OutlinedButton(onClick = onBack) { Text("返回") }; return }
        Spacer(Modifier.height(24.dp))
        Text(k.char, fontSize = 120.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(k.romaji, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("記憶口訣", style = MaterialTheme.typography.labelLarge)
                Text(k.mnemonic.ifEmpty { "（v0.2 補上插圖與口訣）" }, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                Text("筆順動畫：v0.2 接入 KanjiVG", style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { vm.speak(k.char) }) { Text("🔊 聽發音") }
            OutlinedButton(onClick = onBack) { Text("返回") }
        }
    }
}
