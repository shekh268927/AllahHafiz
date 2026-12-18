package com.allahhafiz.quran.data.local

import android.content.Context
import com.allahhafiz.quran.data.local.dao.QuranDao
import com.allahhafiz.quran.data.local.entity.*
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

data class VerifiedQuranDatasetJson(
    @SerializedName("sourceName") val sourceName: String,
    @SerializedName("version") val version: String,
    @SerializedName("surahs") val surahs: List<SurahEntity>,
    @SerializedName("ayahs") val ayahs: List<AyahEntity>,
    @SerializedName("words") val words: List<QuranWordEntity>,
    @SerializedName("roots") val roots: List<ArabicRootEntity> = emptyList(),
    @SerializedName("grammar") val grammar: List<WordGrammarEntity> = emptyList()
)

sealed class ImportResult {
    data class Success(val surahs: Int, val ayahs: Int, val source: String) : ImportResult()
    data object AlreadyImported : ImportResult()
    data class MissingDataset(val expectedAssetPath: String) : ImportResult()
    data class Error(val message: String) : ImportResult()
}

@Singleton
class QuranDatasetImporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val quranDao: QuranDao
) {
    private val assetPath = "quran/verified_quran_dataset.json"

    suspend fun importIfNeeded(): ImportResult = withContext(Dispatchers.IO) {
        if (quranDao.countSurahs() == 114 && quranDao.countAyahs() == 6236) {
            return@withContext ImportResult.AlreadyImported
        }
        return@withContext try {
            context.assets.open(assetPath).use { stream ->
                val dataset = Gson().fromJson(
                    InputStreamReader(stream, Charsets.UTF_8),
                    VerifiedQuranDatasetJson::class.java
                )
                quranDao.insertSurahs(dataset.surahs)
                quranDao.insertAyahs(dataset.ayahs)
                quranDao.insertWords(dataset.words)
                if (dataset.roots.isNotEmpty()) quranDao.insertRoots(dataset.roots)
                if (dataset.grammar.isNotEmpty()) quranDao.insertGrammar(dataset.grammar)
                quranDao.insertDatasetMetadata(
                    DatasetMetadataEntity(
                        sourceName = dataset.sourceName,
                        version = dataset.version,
                        totalSurahs = dataset.surahs.size,
                        totalAyahs = dataset.ayahs.size,
                        importedAtMillis = System.currentTimeMillis()
                    )
                )
                ImportResult.Success(dataset.surahs.size, dataset.ayahs.size, dataset.sourceName)
            }
        } catch (e: java.io.FileNotFoundException) {
            ImportResult.MissingDataset("app/src/main/assets/$assetPath")
        } catch (e: Exception) {
            ImportResult.Error(e.message ?: "Unknown dataset import error")
        }
    }
}
