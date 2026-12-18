package com.allahhafiz.quran.ui.screens.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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
class SearchViewModel @Inject constructor(
    private val quranDao: QuranDao
) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _results = MutableStateFlow<List<QuranWordEntity>>(emptyList())
    val results: StateFlow<List<QuranWordEntity>> = _results

    private val _hasSearched = MutableStateFlow(false)
    val hasSearched: StateFlow<Boolean> = _hasSearched

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun executeSearch() {
        val q = _query.value.trim()
        if (q.isEmpty()) return
        viewModelScope.launch {
            _results.value = quranDao.searchWords(q)
            _hasSearched.value = true
        }
    }
}

@Composable
fun SearchScreen(
    onWordClick: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val query by viewModel.query.collectAsState()
    val results by viewModel.results.collectAsState()
    val hasSearched by viewModel.hasSearched.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Quran Search Engine",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Search Arabic words, Bengali meanings, pronunciations, or Arabic roots.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.onQueryChange(it) },
            label = { Text("Search word, meaning, pronunciation, or root") },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = { viewModel.executeSearch() }) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { viewModel.executeSearch() }, modifier = Modifier.fillMaxWidth()) {
            Text("Search Quran")
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (hasSearched) {
            Text(
                text = "Total results: ${results.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results, key = { it.wordKey }) { word ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onWordClick(word.wordKey) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(word.arabicWord, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text("${word.bengaliPronunciation} — ${word.bengaliMeaning}", style = MaterialTheme.typography.bodySmall)
                            word.rootLetters?.let {
                                Text("Root: $it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("${word.surahNumber}:${word.ayahNumber}", color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}
