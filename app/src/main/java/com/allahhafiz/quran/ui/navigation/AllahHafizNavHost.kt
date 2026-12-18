package com.allahhafiz.quran.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.allahhafiz.quran.ui.screens.admin.AdminPanelScreen
import com.allahhafiz.quran.ui.screens.ai.AiResearchScreen
import com.allahhafiz.quran.ui.screens.community.DiscussionGroupsScreen
import com.allahhafiz.quran.ui.screens.community.FriendsMessagesScreen
import com.allahhafiz.quran.ui.screens.grammar.GrammarAnalysisScreen
import com.allahhafiz.quran.ui.screens.home.HomeScreen
import com.allahhafiz.quran.ui.screens.reader.AyahReaderScreen
import com.allahhafiz.quran.ui.screens.roots.RootAnalysisScreen
import com.allahhafiz.quran.ui.screens.search.SearchScreen
import com.allahhafiz.quran.ui.screens.settings.SettingsScreen
import com.allahhafiz.quran.ui.screens.surahs.SurahListScreen
import com.allahhafiz.quran.ui.screens.word.WordDetailsScreen
import com.allahhafiz.quran.ui.screens.workspace.ResearchWorkspaceScreen

@Composable
fun AllahHafizNavHost() {
    val navController = rememberNavController()
    val bottomItems = listOf(Screen.Home, Screen.Surahs, Screen.Search, Screen.AiResearch, Screen.ResearchWorkspace)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { screen.icon?.let { Icon(it, contentDescription = screen.label) } },
                        label = { Text(screen.label, maxLines = 1) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = Screen.Home.route, modifier = Modifier.padding(innerPadding)) {
            composable(Screen.Home.route) { HomeScreen(onNavigate = { navController.navigate(it) }) }
            composable(Screen.Surahs.route) {
                SurahListScreen(onSurahClick = { navController.navigate(Screen.Reader.createRoute(it)) })
            }
            composable(
                route = Screen.Reader.route,
                arguments = listOf(navArgument("surahNumber") { type = NavType.IntType })
            ) {
                AyahReaderScreen(onWordClick = { navController.navigate(Screen.WordDetails.createRoute(it)) })
            }
            composable(
                route = Screen.WordDetails.route,
                arguments = listOf(navArgument("wordKey") { type = NavType.StringType })
            ) {
                WordDetailsScreen(onNavigateToAyah = { navController.navigate(Screen.Reader.createRoute(it)) })
            }
            composable(Screen.Search.route) {
                SearchScreen(onWordClick = { navController.navigate(Screen.WordDetails.createRoute(it)) })
            }
            composable(Screen.RootAnalysis.route) {
                RootAnalysisScreen(onWordClick = { navController.navigate(Screen.WordDetails.createRoute(it)) })
            }
            composable(Screen.GrammarAnalysis.route) {
                GrammarAnalysisScreen(onWordClick = { navController.navigate(Screen.WordDetails.createRoute(it)) })
            }
            composable(Screen.AiResearch.route) {
                AiResearchScreen(onWordClick = { navController.navigate(Screen.WordDetails.createRoute(it)) })
            }
            composable(Screen.ResearchWorkspace.route) { ResearchWorkspaceScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
            composable(Screen.FriendsMessages.route) { FriendsMessagesScreen() }
            composable(Screen.DiscussionGroups.route) { DiscussionGroupsScreen() }
            composable(Screen.AdminPanel.route) { AdminPanelScreen() }
        }
    }
}
