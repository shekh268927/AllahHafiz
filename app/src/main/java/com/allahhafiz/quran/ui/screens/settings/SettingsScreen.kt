package com.allahhafiz.quran.ui.screens.settings

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allahhafiz.quran.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UiLanguageOption(val code: String, val name: String, val nativeName: String)

val SUPPORTED_UI_LANGUAGES = listOf(
    UiLanguageOption("bn", "Bengali", "বাংলা"),
    UiLanguageOption("en", "English", "English"),
    UiLanguageOption("ar", "Arabic", "العربية"),
    UiLanguageOption("hi", "Hindi", "हिन्दी"),
    UiLanguageOption("as", "Assamese", "অসমীয়া"),
    UiLanguageOption("ur", "Urdu", "اردو"),
    UiLanguageOption("id", "Indonesian", "Bahasa Indonesia"),
    UiLanguageOption("ms", "Malay", "Bahasa Melayu"),
    UiLanguageOption("tr", "Turkish", "Türkçe"),
    UiLanguageOption("fr", "French", "Français")
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val prefs = context.getSharedPreferences("allah_hafiz_prefs", Context.MODE_PRIVATE)

    private val _selectedLangCode = MutableStateFlow(prefs.getString("ui_language", "bn") ?: "bn")
    val selectedLangCode: StateFlow<String> = _selectedLangCode

    val currentUser: StateFlow<FirebaseUser?> = authRepository.currentUser
    val isFirebaseConfigured: Boolean = authRepository.isFirebaseConfigured

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage

    fun selectLanguage(code: String) {
        prefs.edit().putString("ui_language", code).apply()
        _selectedLangCode.value = code
        _statusMessage.value = "Interface language updated to $code. Quran translations remain Bengali."
    }

    fun signOut() {
        authRepository.signOut()
        _statusMessage.value = "Signed out."
    }

    fun deleteAccount() {
        viewModelScope.launch {
            val res = authRepository.deleteAccount()
            _statusMessage.value = res.fold(
                onSuccess = { "Account deleted." },
                onFailure = { "Delete failed: ${it.message}" }
            )
        }
    }
}

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val selectedLang by viewModel.selectedLangCode.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Settings & Account",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            statusMessage?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Account (Firebase Authentication)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (!viewModel.isFirebaseConfigured) {
                        Text(
                            text = "Firebase not configured. Add app/google-services.json and enable google-services plugin in app/build.gradle.kts to activate real Phone OTP & Google Sign-In.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (user == null) {
                        Text(
                            text = "Not signed in. Connect Phone OTP / Google Sign-In UI with your Firebase project SHA-1 fingerprint.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text("UID: ${user?.uid}", style = MaterialTheme.typography.bodySmall)
                        user?.phoneNumber?.let { Text("Phone: $it", style = MaterialTheme.typography.bodySmall) }
                        user?.email?.let { Text("Email: $it", style = MaterialTheme.typography.bodySmall) }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.signOut() }) { Text("Logout") }
                            TextButton(onClick = { viewModel.deleteAccount() }) { Text("Delete Account", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Interface Language (10 Languages)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Note: Changing the interface language does NOT replace the Bengali Quran translation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(SUPPORTED_UI_LANGUAGES, key = { it.code }) { lang ->
            OutlinedCard(
                onClick = { viewModel.selectLanguage(lang.code) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${lang.nativeName} (${lang.name})", style = MaterialTheme.typography.bodyLarge)
                    if (selectedLang == lang.code) {
                        Text("Selected", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
