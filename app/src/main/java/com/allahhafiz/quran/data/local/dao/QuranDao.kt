package com.allahhafiz.quran.data.local.dao

import androidx.room.*
import com.allahhafiz.quran.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM dataset_metadata WHERE id = 1")
    suspend fun getDatasetMetadata(): DatasetMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDatasetMetadata(meta: DatasetMetadataEntity)

    @Query("SELECT * FROM surahs ORDER BY surahNumber ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE surahNumber = :surahNumber")
    suspend fun getSurah(surahNumber: Int): SurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<SurahEntity>)

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE ayahKey = :ayahKey")
    suspend fun getAyah(ayahKey: String): AyahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)

    @Query("SELECT * FROM quran_words WHERE ayahKey = :ayahKey ORDER BY position ASC")
    fun observeWordsByAyah(ayahKey: String): Flow<List<QuranWordEntity>>

    @Query("SELECT * FROM quran_words WHERE wordKey = :wordKey")
    suspend fun getWord(wordKey: String): QuranWordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<QuranWordEntity>)

    @Query("UPDATE quran_words SET isAudioDownloaded = 1, localAudioPath = :localPath WHERE wordKey = :wordKey")
    suspend fun updateWordAudioDownloaded(wordKey: String, localPath: String)

    @Query("SELECT * FROM quran_words WHERE rootLetters = :root ORDER BY surahNumber, ayahNumber, position")
    suspend fun getWordsByRoot(root: String): List<QuranWordEntity>

    @Query("""
        SELECT * FROM quran_words
        WHERE arabicWord LIKE '%' || :query || '%'
           OR bengaliMeaning LIKE '%' || :query || '%'
           OR bengaliPronunciation LIKE '%' || :query || '%'
           OR rootLetters LIKE '%' || :query || '%'
        ORDER BY surahNumber, ayahNumber, position
    """)
    suspend fun searchWords(query: String): List<QuranWordEntity>

    @Query("SELECT * FROM arabic_roots WHERE rootLetters LIKE '%' || :query || '%'")
    suspend fun searchRoots(query: String): List<ArabicRootEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoots(roots: List<ArabicRootEntity>)

    @Query("SELECT * FROM word_grammar WHERE wordKey = :wordKey")
    suspend fun getGrammar(wordKey: String): WordGrammarEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrammar(grammar: List<WordGrammarEntity>)

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun countSurahs(): Int

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun countAyahs(): Int
}
