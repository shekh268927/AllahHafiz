package com.allahhafiz.quran.data.local.dao

import androidx.room.*
import com.allahhafiz.quran.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_word_edits WHERE wordKey = :wordKey")
    suspend fun getWordEdit(wordKey: String): UserWordEditEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWordEdit(edit: UserWordEditEntity)

    @Query("DELETE FROM user_word_edits WHERE wordKey = :wordKey")
    suspend fun deleteWordEdit(wordKey: String)

    @Query("SELECT * FROM bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE ayahKey = :ayahKey")
    suspend fun deleteBookmark(ayahKey: String)

    @Query("SELECT * FROM personal_research ORDER BY updatedAtMillis DESC")
    fun observeResearchDocs(): Flow<List<PersonalResearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResearchDoc(doc: PersonalResearchEntity)

    @Query("DELETE FROM personal_research WHERE docId = :docId")
    suspend fun deleteResearchDoc(docId: String)

    @Query("SELECT * FROM correction_submissions ORDER BY submittedAtMillis DESC")
    fun observeCorrections(): Flow<List<CorrectionSubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCorrection(submission: CorrectionSubmissionEntity)
}
