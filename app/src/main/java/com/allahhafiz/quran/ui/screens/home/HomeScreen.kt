package com.allahhafiz.quran.ui.screens.home
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.allahhafiz.quran.ui.navigation.Screen
private data class HomeModule(val title: String, val subtitle: String, val route: String)
@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val modules = listOf(
        HomeModule("Continue Study", "Resume last read Ayah", Screen.Surahs.route),
        HomeModule("Surah List", "All 114 Surahs", Screen.Surahs.route),
        HomeModule("Word-by-Word", "Individual word study", Screen.Surahs.route),
        HomeModule("Root Analysis", "Arabic roots & occurrences", Screen.RootAnalysis.route),
        HomeModule("Grammar Analysis", "Ism, Fi'l, Harf", Screen.GrammarAnalysis.route),
        HomeModule("Quran Search", "Arabic, Bengali & roots", Screen.Search.route),
        HomeModule("AI Research", "Quran-only research", Screen.AiResearch.route),
        HomeModule("My Research", "Notes & saved verses", Screen.ResearchWorkspace.route),
        HomeModule("Friends & Messages", "Member chat & voice notes", Screen.FriendsMessages.route),
        HomeModule("Discussion Groups", "Moderated study groups", Screen.DiscussionGroups.route),
        HomeModule("Settings", "10 UI languages & backup", Screen.Settings.route)
    )
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("সালামুন আলাইকুম", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        Text("Allah Hafiz", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Quran Research & Study Platform", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            items(modules) { item ->
                Card(modifier = Modifier.fillMaxWidth().height(96.dp).clickable { onNavigate(item.route) }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.Start) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
