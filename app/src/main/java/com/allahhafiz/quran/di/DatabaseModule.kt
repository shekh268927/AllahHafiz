package com.allahhafiz.quran.di

import android.content.Context
import androidx.room.Room
import com.allahhafiz.quran.data.local.AllahHafizDatabase
import com.allahhafiz.quran.data.local.dao.QuranDao
import com.allahhafiz.quran.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AllahHafizDatabase =
        Room.databaseBuilder(
            context,
            AllahHafizDatabase::class.java,
            "allah_hafiz_quran.db"
        ).build()

    @Provides
    fun provideQuranDao(db: AllahHafizDatabase): QuranDao = db.quranDao()

    @Provides
    fun provideUserDao(db: AllahHafizDatabase): UserDao = db.userDao()
}
