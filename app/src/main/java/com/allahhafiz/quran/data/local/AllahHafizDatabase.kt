package com.allahhafiz.quran.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.allahhafiz.quran.data.local.dao.QuranDao
import com.allahhafiz.quran.data.local.dao.UserDao
import com.allahhafiz.quran.data.local.entity.*

@Database(
    entities = [
        DatasetMetadataEntity::class,
        SurahEntity::class,
        AyahEntity::class,
        ArabicRootEntity::class,
        QuranWordEntity::class,
        WordGrammarEntity::class,
        RelatedReferenceEntity::class,
        UserWordEditEntity::class,
        BookmarkEntity::class,
        PersonalResearchEntity::class,
        CorrectionSubmissionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AllahHafizDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun userDao(): UserDao
}
