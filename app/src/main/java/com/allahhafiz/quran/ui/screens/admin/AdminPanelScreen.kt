package com.allahhafiz.quran.ui.screens.admin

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
import com.allahhafiz.quran.data.local.dao.UserDao
import com.allahhafiz.quran.data.local.entity.CorrectionSubmissionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AdminPanelViewModel @Inject constructor(
    userDao: UserDao
) : ViewModel() {
    val corrections: StateFlow<List<CorrectionSubmissionEntity>> = userDao.observeCorrections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@Composable
fun AdminPanelScreen(
    viewModel: AdminPanelViewModel = hiltViewModel()
) {
    val corrections by viewModel.corrections.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Admin Panel & Corrections",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Backend RBAC Enforced", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Administrative actions require Firebase custom claim role='admin' in firebase/firestore.rules. Ordinary users cannot modify the master Quran database.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = "Local Correction Submissions (${corrections.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (corrections.isEmpty()) {
            Text(
                text = "No correction submissions queued.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(corrections, key = { it.submissionId }) { sub ->
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${sub.fieldType} • Ayah ${sub.ayahKey} (${sub.status})", fontWeight = FontWeight.SemiBold)
                            Text("Proposed: ${sub.proposedValue}", style = MaterialTheme.typography.bodySmall)
                            Text("Evidence: ${sub.evidence}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
