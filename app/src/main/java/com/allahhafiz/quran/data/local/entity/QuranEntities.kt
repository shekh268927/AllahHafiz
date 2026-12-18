package com.allahhafiz.quran.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "dataset_metadata")
data class DatasetMetadataEntity(
    @PrimaryKey val id: Int = 1,
    val sourceName: String,
    val version: String,
    val totalSurahs: Int,
    val totalAyahs: Int,
    val importedAtMillis: Long,
    val checksumSha256: String? = null
)

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val surahNumber: Int,
    val arabicName: String,
    val bengaliName: String,
    val englishName: String,
    val revelationType: String,
    val ayahCount: Int
)

@Entity(
    tableName = "ayahs",
    foreignKeys = [
        ForeignKey(
            entity = SurahEntity::class,
            parentColumns = ["surahNumber"],
            childColumns = ["surahNumber"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["surahNumber", "ayahNumber"], unique = true)]
)
data class AyahEntity(
    @PrimaryKey val ayahKey: String, // format: "1:1"
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val bengaliTranslation: String,
    val isTranslationVerified: Boolean = false
)

@Entity(
    tableName = "arabic_roots",
    indices = [Index(value = ["rootLetters"], unique = true)]
)
data class ArabicRootEntity(
    @PrimaryKey val rootId: String,
    val rootLetters: String, // e.g. "ر ح م"
    val coreMeaningBn: String? = null,
    val isVerified: Boolean = false,
    val requiresVerification: Boolean = true
)

@Entity(
    tableName = "quran_words",
    foreignKeys = [
        ForeignKey(
            entity = AyahEntity::class,
            parentColumns = ["ayahKey"],
            childColumns = ["ayahKey"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["ayahKey"]),
        Index(value = ["rootLetters"]),
        Index(value = ["arabicWord"])
    ]
)
data class QuranWordEntity(
    @PrimaryKey val wordKey: String, // format: "1:1:1"
    val ayahKey: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val position: Int,
    val arabicWord: String,
    val bengaliPronunciation: String,
    val bengaliMeaning: String,
    val rootLetters: String? = null,
    val isRootVerified: Boolean = false,
    val grammaticalCategory: String? = null, // Ism / Fi'l / Harf
    val isGrammarVerified: Boolean = false,
    val morphologyDetails: String? = null,
    val individualWordAudioUrl: String? = null, // ONLY individual word audio
    val isAudioDownloaded: Boolean = false,
    val localAudioPath: String? = null,
    val requiresVerification: Boolean = true
)

@Entity(
    tableName = "word_grammar",
    foreignKeys = [
        ForeignKey(
            entity = QuranWordEntity::class,
            parentColumns = ["wordKey"],
            childColumns = ["wordKey"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["wordKey"])]
)
data class WordGrammarEntity(
    @PrimaryKey val wordKey: String,
    val partOfSpeech: String, // Ism, Fi'l, Harf
    val numberForm: String? = null, // Singular, Dual, Plural
    val gender: String? = null,
    val verbTenseOrForm: String? = null,
    val grammaticalRelationship: String? = null,
    val isVerified: Boolean = false
)

@Entity(
    tableName = "related_references",
    indices = [Index(value = ["sourceWordKey"]), Index(value = ["targetAyahKey"])]
)
data class RelatedReferenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceWordKey: String,
    val targetAyahKey: String,
    val relationType: String, // e.g. "SAME_ROOT", "SAME_WORD"
    val isVerified: Boolean = false
)
