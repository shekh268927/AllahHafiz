package com.allahhafiz.quran.data.repository

import com.allahhafiz.quran.data.local.ImportResult
import com.allahhafiz.quran.data.local.QuranDatasetImporter
import com.allahhafiz.quran.data.local.dao.QuranDao
import com.allahhafiz.quran.data.local.dao.UserDao
import com.allahhafiz.quran.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

data class WordWithUserEdit(
    val word: QuranWordEntity,
    val userEdit: UserWordEditEntity?
) {
    val displayPronunciation: String
        get() = userEdit?.customBengaliPronunciation?.takeIf { it.isNotBlank() }
            ?: word.bengaliPronunciation
    val displayMeaning: String
        get() = userEdit?.customBengaliMeaning?.takeIf { it.isNotBlank() }
            ?: word.bengaliMeaning
}

@Singleton
class QuranRepository @Inject constructor(
    private val quranDao: QuranDao,
    private val userDao: UserDao,
    private val importer: QuranDatasetImporter
) {
    suspend fun ensureDatasetImported(): ImportResult = importer.importIfNeeded()

    fun observeAllSurahs(): Flow<List<SurahEntity>> = quranDao.observeAllSurahs()

    suspend fun getSurah(surahNumber: Int): SurahEntity? = quranDao.getSurah(surahNumber)

    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>> =
        quranDao.observeAyahsBySurah(surahNumber)

    fun observeWordsByAyah(ayahKey: String): Flow<List<QuranWordEntity>> =
        quranDao.observeWordsByAyah(ayahKey)

    suspend fun getWordDetails(wordKey: String): Pair<WordWithUserEdit, WordGrammarEntity?>? {
        val word = quranDao.getWord(wordKey) ?: return null
        val edit = userDao.getWordEdit(wordKey)
        val grammar = quranDao.getGrammar(wordKey)
        return WordWithUserEdit(word, edit) to grammar
    }

    suspend fun getOccurrencesByRoot(root: String): List<QuranWordEntity> =
        quranDao.getWordsByRoot(root)

    suspend fun saveUserWordEdit(
        wordKey: String,
        customPronunciation: String?,
        customMeaning: String?,
        personalNote: String?
    ) {
        userDao.upsertWordEdit(
            UserWordEditEntity(
                wordKey = wordKey,
                customBengaliPronunciation = customPronunciation?.trim(),
                customBengaliMeaning = customMeaning?.trim(),
                personalNote = personalNote?.trim(),
                updatedAtMillis = System.currentTimeMillis(),
                isSynced = false
            )
        )
    }

    suspend fun resetUserWordEdit(wordKey: String) {
        userDao.deleteWordEdit(wordKey)
    }
}
