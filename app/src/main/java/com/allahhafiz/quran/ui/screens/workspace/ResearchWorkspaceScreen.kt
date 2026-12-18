package com.allahhafiz.quran.ui.screens.workspace

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allahhafiz.quran.data.local.dao.UserDao
import com.allahhafiz.quran.data.local.entity.PersonalResearchEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ResearchWorkspaceViewModel @Inject constructor(
    private val userDao: UserDao
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val docs: StateFlow<List<PersonalResearchEntity>> = combine(
        userDao.observeResearchDocs(),
        _searchQuery
    ) { list, q ->
        val trimmed = q.trim()
        if (trimmed.isEmpty()) list
        else list.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.topic.contains(trimmed, ignoreCase = true) ||
                it.question.contains(trimmed, ignoreCase = true) ||
                it.notes.contains(trimmed, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchChange(value: String) {
        _searchQuery.value = value
    }

    fun saveDocument(
        docId: String?,
        title: String,
        topic: String,
        question: String,
        notes: String,
        ayahRefs: String
    ) {
        viewModelScope.launch {
            userDao.upsertResearchDoc(
                PersonalResearchEntity(
                    docId = docId ?: UUID.randomUUID().toString(),
                    title = title.trim().ifEmpty { "Untitled Research" },
                    topic = topic.trim(),
                    question = question.trim(),
                    notes = notes.trim(),
                    referencedAyahKeysCsv = ayahRefs.trim(),
                    updatedAtMillis = System.currentTimeMillis(),
                    isSynced = false
                )
            )
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch { userDao.deleteResearchDoc(docId) }
    }
}

@Composable
fun ResearchWorkspaceScreen(
    viewModel: ResearchWorkspaceViewModel = hiltViewModel()
) {
    val docs by viewModel.docs.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var showEditor by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var refs by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "My Research",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Private local workspace (persists offline).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalIconButton(onClick = { showEditor = !showEditor }) {
                Icon(Icons.Default.Add, contentDescription = "New research document")
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.onSearchChange(it) },
            label = { Text("Search saved research") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (showEditor) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("New Research Document", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Research Question") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = refs, onValueChange = { refs = it }, label = { Text("Ayah References (e.g. 2:255, 5:6)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Personal Notes") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            viewModel.saveDocument(null, title, topic, question, notes, refs)
                            title = ""; topic = ""; question = ""; notes = ""; refs = ""
                            showEditor = false
                        }) { Text("Save") }
                        OutlinedButton(onClick = { showEditor = false }) { Text("Cancel") }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (docs.isEmpty()) {
            Text(
                text = "No saved research documents yet. Tap + to create your first note.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(docs, key = { it.docId }) { doc ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(doc.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                    if (doc.topic.isNotBlank()) {
                                        Text("Topic: ${doc.topic}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteDocument(doc.docId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                                }
                            }
                            if (doc.question.isNotBlank()) Text("Q: ${doc.question}", style = MaterialTheme.typography.bodySmall)
                            if (doc.referencedAyahKeysCsv.isNotBlank()) Text("Refs: ${doc.referencedAyahKeysCsv}", style = MaterialTheme.typography.labelSmall)
                            if (doc.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(doc.notes, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
