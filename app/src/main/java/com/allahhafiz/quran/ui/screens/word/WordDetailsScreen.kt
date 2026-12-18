package com.allahhafiz.quran.ui.screens.word

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allahhafiz.quran.audio.WordAudioManager
import com.allahhafiz.quran.audio.WordAudioState
import com.allahhafiz.quran.data.local.entity.QuranWordEntity
import com.allahhafiz.quran.data.local.entity.WordGrammarEntity
import com.allahhafiz.quran.data.repository.QuranRepository
import com.allahhafiz.quran.data.repository.WordWithUserEdit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WordDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: QuranRepository,
    private val audioManager: WordAudioManager
) : ViewModel() {
    val wordKey: String = checkNotNull(savedStateHandle["wordKey"])

    private val _details = MutableStateFlow<Pair<WordWithUserEdit, WordGrammarEntity?>?>(null)
    val details: StateFlow<Pair<WordWithUserEdit, WordGrammarEntity?>?> = _details

    private val _occurrences = MutableStateFlow<List<QuranWordEntity>>(emptyList())
    val occurrences: StateFlow<List<QuranWordEntity>> = _occurrences

    val audioState: StateFlow<WordAudioState> = audioManager.state

    init {
        loadWord()
    }

    private fun loadWord() {
        viewModelScope.launch {
            val loaded = repository.getWordDetails(wordKey)
            _details.value = loaded
            loaded?.first?.word?.rootLetters?.let { root ->
                _occurrences.value = repository.getOccurrencesByRoot(root)
            }
        }
    }

    fun playWord() {
        val w = _details.value?.first?.word ?: return
        audioManager.playWord(w.wordKey, w.localAudioPath, w.individualWordAudioUrl)
    }

    fun pauseWord() = audioManager.pause()

    fun replayWord() {
        val w = _details.value?.first?.word ?: return
        audioManager.replay(w.wordKey, w.localAudioPath, w.individualWordAudioUrl)
    }

    fun downloadWordAudio() {
        val w = _details.value?.first?.word ?: return
        val url = w.individualWordAudioUrl ?: return
        viewModelScope.launch {
            val res = audioManager.downloadWordAudio(w.wordKey, url)
            if (res.isSuccess) loadWord()
        }
    }

    fun savePersonalEdit(pronunciation: String, meaning: String, note: String) {
        viewModelScope.launch {
            repository.saveUserWordEdit(wordKey, pronunciation, meaning, note)
            loadWord()
        }
    }

    fun restoreDefault() {
        viewModelScope.launch {
            repository.resetUserWordEdit(wordKey)
            loadWord()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.releasePlayer()
    }
}

@Composable
fun WordDetailsScreen(
    onNavigateToAyah: (Int) -> Unit,
    viewModel: WordDetailsViewModel = hiltViewModel()
) {
    val details by viewModel.details.collectAsState()
    val occurrences by viewModel.occurrences.collectAsState()
    val audioState by viewModel.audioState.collectAsState()

    var showEditPanel by remember { mutableStateOf(false) }

    val item = details
    if (item == null) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text("Loading word details...")
        }
        return
    }

    val wordWithEdit = item.first
    val word = wordWithEdit.word
    val grammar = item.second
    val hasAudio = !word.localAudioPath.isNullOrBlank() || !word.individualWordAudioUrl.isNullOrBlank()
    val isPlayingThis = audioState is WordAudioState.Playing && (audioState as WordAudioState.Playing).wordKey == word.wordKey

    var editPron by remember(wordWithEdit) { mutableStateOf(wordWithEdit.displayPronunciation) }
    var editMeaning by remember(wordWithEdit) { mutableStateOf(wordWithEdit.displayMeaning) }
    var editNote by remember(wordWithEdit) { mutableStateOf(wordWithEdit.userEdit?.personalNote ?: "") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = word.arabicWord,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("বাংলা উচ্চারণ: ${wordWithEdit.displayPronunciation}", style = MaterialTheme.typography.titleMedium)
                    Text("শব্দের অর্থ: ${wordWithEdit.displayMeaning}", style = MaterialTheme.typography.titleMedium)
                    if (!wordWithEdit.userEdit?.personalNote.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Note: ${wordWithEdit.userEdit?.personalNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Root: ${word.rootLetters ?: "Requires verification"} (${if (word.isRootVerified) "Verified" else "Unverified"})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Grammar: ${grammar?.partOfSpeech ?: word.grammaticalCategory ?: "Requires verification"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Position: Surah ${word.surahNumber}, Ayah ${word.ayahNumber}, Word ${word.position}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    if (!hasAudio) {
                        Text(
                            text = "Individual word audio recording unavailable for this word.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { if (isPlayingThis) viewModel.pauseWord() else viewModel.playWord() }) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlayingThis) "Pause" else "Play"
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (isPlayingThis) "Pause" else "Play Word")
                            }
                            OutlinedButton(onClick = { viewModel.replayWord() }) {
                                Icon(Icons.Default.Replay, contentDescription = "Replay")
                            }
                            if (!word.isAudioDownloaded && !word.individualWordAudioUrl.isNullOrBlank()) {
                                OutlinedButton(onClick = { viewModel.downloadWordAudio() }) {
                                    Icon(Icons.Default.Download, contentDescription = "Download offline")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(onClick = { showEditPanel = !showEditPanel }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit meaning")
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Personal Meaning / Note")
                    }

                    if (showEditPanel) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = editPron,
                            onValueChange = { editPron = it },
                            label = { Text("Custom বাংলা উচ্চারণ") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = editMeaning,
                            onValueChange = { editMeaning = it },
                            label = { Text("Custom শব্দের অর্থ") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = editNote,
                            onValueChange = { editNote = it },
                            label = { Text("Personal Contextual Note") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                viewModel.savePersonalEdit(editPron, editMeaning, editNote)
                                showEditPanel = false
                            }) { Text("Save Edit") }
                            OutlinedButton(onClick = {
                                viewModel.restoreDefault()
                                showEditPanel = false
                            }) { Text("Restore Default") }
                        }
                    }
                }
            }
        }

        if (occurrences.isNotEmpty()) {
            item {
                Text(
                    text = "Other Quranic Occurrences (${occurrences.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(occurrences, key = { it.wordKey }) { occ ->
                OutlinedCard(
                    onClick = { onNavigateToAyah(occ.surahNumber) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${occ.arabicWord} — ${occ.bengaliMeaning}")
                        Text("${occ.surahNumber}:${occ.ayahNumber}", color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}
