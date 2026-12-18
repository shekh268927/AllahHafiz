package com.allahhafiz.quran.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector? = null) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Surahs : Screen("surahs", "Surahs", Icons.Default.Book)
    data object Search : Screen("search", "Search", Icons.Default.Search)
    data object AiResearch : Screen("ai_research", "AI Research", Icons.Default.Psychology)
    data object ResearchWorkspace : Screen("workspace", "My Research", Icons.Default.AccountBalance)

    data object Reader : Screen("reader/{surahNumber}", "Reader") {
        fun createRoute(surahNumber: Int) = "reader/$surahNumber"
    }
    data object WordDetails : Screen("word/{wordKey}", "Word Details") {
        fun createRoute(wordKey: String) = "word/$wordKey"
    }

    data object RootAnalysis : Screen("root_analysis", "Root Analysis")
    data object GrammarAnalysis : Screen("grammar_analysis", "Grammar Analysis")
    data object FriendsMessages : Screen("friends_messages", "Friends & Messages")
    data object DiscussionGroups : Screen("discussion_groups", "Discussion Groups")
    data object AdminPanel : Screen("admin_panel", "Admin Panel")
    data object Settings : Screen("settings", "Settings")
}
