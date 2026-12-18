package com.allahhafiz.quran.data.repository

import com.allahhafiz.quran.data.local.dao.QuranDao
import com.allahhafiz.quran.data.local.entity.QuranWordEntity
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class AiResearchResult(
    val question: String,
    val localMatches: List<QuranWordEntity>,
    val analysisText: String,
    val relatedReferences: List<String>,
    val limitations: String
)

@Singleton
class AiResearchRepository @Inject constructor(
    private val quranDao: QuranDao
) {
    /**
     * Strictly Quran-only research flow:
     * 1. Search local verified Room DB first.
     * 2. Send ONLY the question + grounded local matches to a secure Firebase Cloud Function.
     * 3. Never expose secret AI API keys in the Android client.
     * 4. Never use Hadith or external religious narrations.
     */
    suspend fun conductResearch(question: String): AiResearchResult {
        val cleaned = question.trim()
        val keywords = cleaned.split(" ", "?", ",", "।")
            .map { it.trim() }
            .filter { it.length >= 2 }

        val localMatches = mutableListOf<QuranWordEntity>()
        val seenKeys = mutableSetOf<String>()
        for (kw in keywords) {
            for (word in quranDao.searchWords(kw).take(15)) {
                if (seenKeys.add(word.wordKey)) {
                    localMatches.add(word)
                }
            }
        }

        val refs = localMatches.map { "${it.surahNumber}:${it.ayahNumber}" }.distinct()

        return try {
            val payload = hashMapOf(
                "question" to cleaned,
                "mode" to "QURAN_ONLY_NO_HADITH",
                "groundedReferences" to refs,
                "groundedWords" to localMatches.take(20).map {
                    mapOf(
                        "ref" to "${it.surahNumber}:${it.ayahNumber}",
                        "arabic" to it.arabicWord,
                        "pronunciationBn" to it.bengaliPronunciation,
                        "meaningBn" to it.bengaliMeaning,
                        "root" to (it.rootLetters ?: "UNVERIFIED")
                    )
                }
            )
            val response = FirebaseFunctions.getInstance()
                .getHttpsCallable("quranOnlyResearch")
                .call(payload)
                .await()

            @Suppress("UNCHECKED_CAST")
            val data = response.data as? Map<String, Any>
            AiResearchResult(
                question = cleaned,
                localMatches = localMatches,
                analysisText = data?.get("analysis")?.toString()
                    ?: "No analysis returned from the secure backend.",
                relatedReferences = refs,
                limitations = data?.get("limitations")?.toString()
                    ?: "Verify all interpretations directly against the original Arabic Quran text."
            )
        } catch (e: Exception) {
            AiResearchResult(
                question = cleaned,
                localMatches = localMatches,
                analysisText = if (localMatches.isEmpty()) {
                    "No matching words found in the local Quran database yet. Import the verified Quran dataset first."
                } else {
                    "Showing ${localMatches.size} verified local Quran word matches. Connect Firebase Cloud Function 'quranOnlyResearch' to enable live AI synthesis (no API keys are stored in this app)."
                },
                relatedReferences = refs,
                limitations = "Offline / Backend unavailable (${e.localizedMessage ?: "Firebase not configured"}). No Hadith or external narrations are used."
            )
        }
    }
}
