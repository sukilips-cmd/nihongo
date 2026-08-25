package com.sukilips.nihongo.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sukilips.nihongo.data.ItemType
import com.sukilips.nihongo.ui.AppViewModel
import com.sukilips.nihongo.ui.screens.DashboardScreen
import com.sukilips.nihongo.ui.screens.ExamScreen
import com.sukilips.nihongo.ui.screens.KanaDetailScreen
import com.sukilips.nihongo.ui.screens.KanaScreen
import com.sukilips.nihongo.ui.screens.MistakesScreen
import com.sukilips.nihongo.ui.screens.PracticeScreen
import com.sukilips.nihongo.ui.screens.QuizScreen
import com.sukilips.nihongo.ui.screens.SettingsScreen
import com.sukilips.nihongo.ui.screens.StudyHubScreen

object Routes {
    const val HOME = "home"
    const val KANA = "kana"
    const val STUDY = "study"
    const val EXAM = "exam"
    const val SETTINGS = "settings"
    const val PRACTICE = "practice/{type}"
    const val KANA_DETAIL = "kana/{id}"
    const val QUIZ = "quiz"
    const val MISTAKES = "mistakes"
    fun practice(type: ItemType) = "practice/${type.name}"
    fun kanaDetail(id: String) = "kana/$id"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "首頁", Icons.Filled.Home),
    Tab(Routes.KANA, "五十音", Icons.Filled.Translate),
    Tab(Routes.STUDY, "學習", Icons.Filled.MenuBook),
    Tab(Routes.EXAM, "測驗", Icons.Filled.Quiz),
    Tab(Routes.SETTINGS, "設定", Icons.Filled.Settings),
)

@Composable
fun NihongoNavHost(vm: AppViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    val showBar = tabs.any { it.route == current }

    Scaffold(
        bottomBar = {
            if (showBar) NavigationBar {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = current == t.route,
                        onClick = {
                            nav.navigate(t.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                    )
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = Routes.HOME, modifier = Modifier.padding(padding)) {
            composable(Routes.HOME) {
                DashboardScreen(vm,
                    onPractice = { nav.navigate(Routes.practice(it)) },
                    onMistakes = { nav.navigate(Routes.MISTAKES) })
            }
            composable(Routes.KANA) {
                KanaScreen(vm,
                    onDetail = { nav.navigate(Routes.kanaDetail(it)) },
                    onPractice = { nav.navigate(Routes.practice(ItemType.KANA)) })
            }
            composable(Routes.KANA_DETAIL) { entry ->
                KanaDetailScreen(vm, entry.arguments?.getString("id") ?: "", onBack = { nav.popBackStack() })
            }
            composable(Routes.STUDY) {
                StudyHubScreen(vm, onPractice = { nav.navigate(Routes.practice(it)) })
            }
            composable(Routes.EXAM) {
                ExamScreen(vm, onStartQuiz = { nav.navigate(Routes.QUIZ) }, onMistakes = { nav.navigate(Routes.MISTAKES) })
            }
            composable(Routes.QUIZ) { QuizScreen(vm, onBack = { nav.popBackStack() }) }
            composable(Routes.MISTAKES) { MistakesScreen(vm, onBack = { nav.popBackStack() }) }
            composable(Routes.SETTINGS) { SettingsScreen(vm) }
            composable(Routes.PRACTICE) { entry ->
                val type = entry.arguments?.getString("type")?.let { runCatching { ItemType.valueOf(it) }.getOrNull() } ?: ItemType.KANA
                PracticeScreen(vm, type, onBack = { nav.popBackStack() })
            }
        }
    }
}
