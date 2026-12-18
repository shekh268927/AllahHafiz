package com.allahhafiz.quran.ui.screens.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allahhafiz.quran.data.local.entity.AyahEntity
import com.allahhafiz.quran.data.local.entity.QuranWordEntity
import com.allahhafiz.quran.data.local.entity.SurahEntity
import com.allahhafiz.quran.data.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AyahReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: QuranRepository
) : ViewModel() {
    val surahNumber: Int = checkNotNull(savedStateHandle["surahNumber"]).toString().toInt()

    private val _surah = MutableStateFlow<SurahEntity?>(null)
    val surah: StateFlow<SurahEntity?> = _surah

    val ayahs: StateFlow<List<AyahEntity>> = repository.observeAyahsBySurah(surahNumber)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            _surah.value = repository.getSurah(surahNumber)
        }
    }

    fun observeWords(ayahKey: String) = repository.observeWordsByAyah(ayahKey)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AyahReaderScreen(
    onWordClick: (String) -> Unit,
    viewModel: AyahReaderViewModel = hiltViewModel()
) {
    val surah by viewModel.surah.collectAsState()
    val ayahs by viewModel.ayahs.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = surah?.let { "${it.surahNumber}. ${it.bengaliName} (${it.arabicName})" }
                ?: "Surah ${viewModel.surahNumber}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(ayahs, key = { it.ayahKey }) { ayah ->
                val words by viewModel.observeWords(ayah.ayahKey)
                    .collectAsState(initial = emptyList())
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Ayah ${ayah.ayahNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ayah.arabicText,
                            style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 40.sp),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ayah.bengaliTranslation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (words.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Word-by-Word (Tap any word)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                words.forEach { word ->
                                    WordChip(word = word, onClick = { onWordClick(word.wordKey) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordChip(word: QuranWordEntity, onClick: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = word.arabicWord, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(text = word.bengaliPronunciation, style = MaterialTheme.typography.labelSmall)
            Text(text = word.bengaliMeaning, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
