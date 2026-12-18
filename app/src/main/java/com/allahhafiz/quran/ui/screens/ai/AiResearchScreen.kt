package com.allahhafiz.quran.ui.screens.ai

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
import com.allahhafiz.quran.data.repository.AiResearchRepository
import com.allahhafiz.quran.data.repository.AiResearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiResearchViewModel @Inject constructor(
    private val repository: AiResearchRepository
) : ViewModel() {
    private val _question = MutableStateFlow("")
    val question: StateFlow<String> = _question

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _result = MutableStateFlow<AiResearchResult?>(null)
    val result: StateFlow<AiResearchResult?> = _result

    fun onQuestionChange(value: String) {
        _question.value = value
    }

    fun submitQuestion() {
        val q = _question.value.trim()
        if (q.isEmpty()) return
        viewModelScope.launch {
            _isLoading.value = true
            _result.value = repository.conductResearch(q)
            _isLoading.value = false
        }
    }
}

@Composable
fun AiResearchScreen(
    onWordClick: (String) -> Unit,
    viewModel: AiResearchViewModel = hiltViewModel()
) {
    val question by viewModel.question.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val result by viewModel.result.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "AI Quran Research Assistant",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Quran-only research (no Hadith, no external narrations). Searches your local Quran database first.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = question,
            onValueChange = { viewModel.onQuestionChange(it) },
            label = { Text("Ask a Quran research question") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { viewModel.submitQuestion() },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Searching Quran DB..." else "Conduct Quran-Only Research")
        }
        Spacer(modifier = Modifier.height(14.dp))

        val res = result
        if (res != null) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Research Question", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            Text(res.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Quran-Based Analysis", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            Text(res.analysisText, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Limitations / Uncertainty", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            Text(res.limitations, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (res.localMatches.isNotEmpty()) {
                    item {
                        Text(
                            text = "Grounded Local Word Matches (${res.localMatches.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(res.localMatches, key = { it.wordKey }) { word ->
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
            }
        }
    }
}
