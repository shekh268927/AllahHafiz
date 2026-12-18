package com.allahhafiz.quran.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_word_edits",
    indices = [Index(value = ["wordKey"], unique = true)]
)
data class UserWordEditEntity(
    @PrimaryKey val wordKey: String,
    val customBengaliPronunciation: String? = null,
    val customBengaliMeaning: String? = null,
    val personalNote: String? = null,
    val updatedAtMillis: Long,
    val isSynced: Boolean = false
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val ayahKey: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val label: String? = null,
    val createdAtMillis: Long
)

@Entity(tableName = "personal_research")
data class PersonalResearchEntity(
    @PrimaryKey val docId: String,
    val title: String,
    val topic: String,
    val question: String,
    val notes: String,
    val referencedAyahKeysCsv: String,
    val updatedAtMillis: Long,
    val isSynced: Boolean = false
)

@Entity(tableName = "correction_submissions")
data class CorrectionSubmissionEntity(
    @PrimaryKey val submissionId: String,
    val wordKey: String?,
    val ayahKey: String,
    val fieldType: String, // PRONUNCIATION, MEANING, ROOT, GRAMMAR, TRANSLATION
    val proposedValue: String,
    val evidence: String,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val submittedAtMillis: Long
)
