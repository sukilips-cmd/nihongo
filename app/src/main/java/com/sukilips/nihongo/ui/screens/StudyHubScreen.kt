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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sukilips.nihongo.data.ItemType
import com.sukilips.nihongo.ui.AppViewModel

private val sceneNames = mapOf(
    "airport" to "✈️ 機場", "train" to "🚃 電車", "hotel" to "🏨 飯店", "konbini" to "🏪 便利商店",
    "restaurant" to "🍜 餐廳", "direction" to "🗺️ 問路", "shopping" to "🛍️ 購物", "emergency" to "🆘 緊急",
)

@Composable
fun StudyHubScreen(vm: AppViewModel, onPractice: (ItemType) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val titles = listOf("單字", "文法", "漢字", "旅日會話")
    val types = listOf(ItemType.VOCAB, ItemType.GRAMMAR, ItemType.KANJI, ItemType.PHRASE)

    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            titles.forEachIndexed { i, t -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) }) }
        }
        Button(onClick = { onPractice(types[tab]) }, Modifier.fillMaxWidth().padding(16.dp, 12.dp)) { Text("開始「${titles[tab]}」練習") }
        when (tab) {
            0 -> VocabList(vm)
            1 -> GrammarList(vm)
            2 -> KanjiList(vm)
            else -> PhraseList(vm)
        }
    }
}

@Composable
private fun VocabList(vm: AppViewModel) {
    val items by vm.vocab.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items, key = { it.id }) { v ->
            Card(Modifier.fillMaxWidth().clickable { vm.speak(v.reading) }) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(v.word, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.padding(4.dp))
                        Text(v.reading, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text("${v.meaningZh}  ·  ${v.pos}", style = MaterialTheme.typography.bodyMedium)
                    if (v.exampleJa.isNotEmpty()) {
                        Text(v.exampleJa, style = MaterialTheme.typography.bodySmall)
                        Text(v.exampleZh, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun GrammarList(vm: AppViewModel) {
    val items by vm.grammar.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items, key = { it.id }) { g ->
            Card(Modifier.fillMaxWidth().clickable { vm.speak(g.exampleJa) }) {
                Column(Modifier.padding(12.dp)) {
                    Text(g.pattern, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(g.meaningZh, style = MaterialTheme.typography.bodyMedium)
                    Text(g.explanationZh, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                    Text(g.exampleJa, style = MaterialTheme.typography.bodyMedium)
                    Text(g.exampleZh, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun KanjiList(vm: AppViewModel) {
    val items by vm.kanji.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items, key = { it.id }) { k ->
            Card(Modifier.fillMaxWidth().clickable { vm.speak(k.kunyomi.substringBefore("、")) }) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(k.char, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.padding(8.dp))
                    Column {
                        Text(k.meaningZh, style = MaterialTheme.typography.titleMedium)
                        Text("音讀 ${k.onyomi}　訓讀 ${k.kunyomi}", style = MaterialTheme.typography.bodySmall)
                        Text("${k.strokes} 畫 · ${k.exampleWords.joinToString("、")}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun PhraseList(vm: AppViewModel) {
    val items by vm.phrases.collectAsStateWithLifecycle()
    val grouped = items.groupBy { it.scene }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        grouped.forEach { (scene, list) ->
            item { Text(sceneNames[scene] ?: scene, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp)) }
            items(list, key = { it.id }) { p ->
                Card(Modifier.fillMaxWidth().clickable { vm.speak(p.ja) }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(p.ja, style = MaterialTheme.typography.titleMedium)
                        Text(p.reading, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        Text(p.zh, style = MaterialTheme.typography.bodyMedium)
                        Text(if (p.skill == "speak") "🗣️ 要會說" else "👂 聽懂即可", style = MaterialTheme.typography.labelSmall)
                        if (p.note.isNotEmpty()) Text(p.note, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
