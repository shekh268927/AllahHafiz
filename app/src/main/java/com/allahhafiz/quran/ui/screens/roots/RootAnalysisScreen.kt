package com.allahhafiz.quran.ui.screens.roots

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
import com.allahhafiz.quran.data.local.entity.ArabicRootEntity
import com.allahhafiz.quran.data.local.entity.QuranWordEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RootAnalysisViewModel @Inject constructor(
    private val quranDao: QuranDao
) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _roots = MutableStateFlow<List<ArabicRootEntity>>(emptyList())
    val roots: StateFlow<List<ArabicRootEntity>> = _roots

    private val _selectedRoot = MutableStateFlow<String?>(null)
    val selectedRoot: StateFlow<String?> = _selectedRoot

    private val _occurrences = MutableStateFlow<List<QuranWordEntity>>(emptyList())
    val occurrences: StateFlow<List<QuranWordEntity>> = _occurrences

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun searchRoots() {
        viewModelScope.launch {
            _roots.value = quranDao.searchRoots(_query.value.trim())
            _selectedRoot.value = null
            _occurrences.value = emptyList()
        }
    }

    fun selectRoot(rootLetters: String) {
        viewModelScope.launch {
            _selectedRoot.value = rootLetters
            _occurrences.value = quranDao.getWordsByRoot(rootLetters)
        }
    }
}

@Composable
fun RootAnalysisScreen(
    onWordClick: (String) -> Unit,
    viewModel: RootAnalysisViewModel = hiltViewModel()
) {
    val query by viewModel.query.collectAsState()
    val roots by viewModel.roots.collectAsState()
    val selectedRoot by viewModel.selectedRoot.collectAsState()
    val occurrences by viewModel.occurrences.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Arabic Root Analysis",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Search verified root letters to explore derived words and Quranic occurrences.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.onQueryChange(it) },
            label = { Text("Enter Arabic root (e.g. ر ح م)") },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = { viewModel.searchRoots() }) {
                    Icon(Icons.Default.Search, contentDescription = "Search roots")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { viewModel.searchRoots() }, modifier = Modifier.fillMaxWidth()) {
            Text("Search Roots")
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (selectedRoot != null) {
            Text(
                text = "Root: $selectedRoot — ${occurrences.size} occurrences",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(occurrences, key = { it.wordKey }) { word ->
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth().clickable { onWordClick(word.wordKey) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(word.arabicWord, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text("${word.bengaliPronunciation} • ${word.bengaliMeaning}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("${word.surahNumber}:${word.ayahNumber}", color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        } else if (roots.isEmpty()) {
            Text(
                text = "No matching roots found yet. Ensure your verified Quran dataset is imported.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(roots, key = { it.rootId }) { root ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { viewModel.selectRoot(root.rootLetters) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(root.rootLetters, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = root.coreMeaningBn ?: "Core meaning requires verification",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = if (root.isVerified) "Verified" else "Requires verification",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}
