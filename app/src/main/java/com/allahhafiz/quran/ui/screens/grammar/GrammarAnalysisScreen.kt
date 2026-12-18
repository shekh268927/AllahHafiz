package com.allahhafiz.quran.ui.screens.grammar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allahhafiz.quran.data.local.dao.QuranDao
import com.allahhafiz.quran.data.local.entity.QuranWordEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GrammarAnalysisViewModel @Inject constructor(
    private val quranDao: QuranDao
) : ViewModel() {
    private val _selectedCategory = MutableStateFlow("Ism")
    val selectedCategory: StateFlow<String> = _selectedCategory

    private val _words = MutableStateFlow<List<QuranWordEntity>>(emptyList())
    val words: StateFlow<List<QuranWordEntity>> = _words

    init {
        loadCategory("Ism")
    }

    fun loadCategory(category: String) {
        _selectedCategory.value = category
        viewModelScope.launch {
            val allMatches = quranDao.searchWords("")
            _words.value = allMatches.filter {
                it.grammaticalCategory?.contains(category, ignoreCase = true) == true
            }.take(100)
        }
    }
}

@Composable
fun GrammarAnalysisScreen(
    onWordClick: (String) -> Unit,
    viewModel: GrammarAnalysisViewModel = hiltViewModel()
) {
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val words by viewModel.words.collectAsState()
    val categories = listOf("Ism", "Fi'l", "Harf")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Arabic Grammar Analysis",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Filter Quranic words by verified grammatical category (Ism, Fi'l, Harf).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { viewModel.loadCategory(cat) },
                    label = { Text(cat) }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (words.isEmpty()) {
            Text(
                text = "No verified $selectedCategory entries loaded yet. Import the verified Quran dataset to analyze grammar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(words, key = { it.wordKey }) { word ->
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth().clickable { onWordClick(word.wordKey) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(word.arabicWord, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "${word.grammaticalCategory ?: "Unverified"} • ${word.bengaliMeaning}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = if (word.isGrammarVerified) "Verified" else "Requires verification",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text("${word.surahNumber}:${word.ayahNumber}")
                        }
                    }
                }
            }
        }
    }
}
