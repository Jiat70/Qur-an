package com.example.data

import com.example.data.local.CachedAyahEntity
import com.example.data.local.SurahCacheDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SurahAyah(
  val numberInSurah: Int,
  val arabicText: String,
)

enum class SurahErrorKind {
  NETWORK_OR_LOAD_FAILED,
  EMPTY_RESPONSE,
}

sealed interface SurahTextState {
  data object Loading : SurahTextState
  data class Success(val surahNumber: Int, val ayahs: List<SurahAyah>, val fromOfflineCache: Boolean) : SurahTextState
  data class Error(
    val surahNumber: Int,
    val errorKind: SurahErrorKind = SurahErrorKind.NETWORK_OR_LOAD_FAILED,
    val detail: String? = null,
  ) : SurahTextState
}

class QuranRepository(
  private val api: QuranApiService,
  private val dao: SurahCacheDao,
) {
  suspend fun loadSurahArabicText(surahNumber: Int): SurahTextState = withContext(Dispatchers.IO) {
    // 1. Check Room local cache first
    val cached = dao.getAyahsForSurah(surahNumber)
    if (cached.isNotEmpty()) {
      return@withContext SurahTextState.Success(
        surahNumber = surahNumber,
        ayahs = cached.map {
          SurahAyah(
            numberInSurah = it.numberInSurah,
            arabicText = stripLeadingBismillahIfNeeded(surahNumber, it.numberInSurah, it.arabicText),
          )
        },
        fromOfflineCache = true,
      )
    }

    // 2. Fetch full Uthmani Arabic text from API and persist in Room
    try {
      val response = api.getSurahUthmani(surahNumber)
      val entities = response.data.ayahs.map { dto ->
        CachedAyahEntity(
          surahNumber = surahNumber,
          numberInSurah = dto.numberInSurah,
          arabicText = stripLeadingBismillahIfNeeded(surahNumber, dto.numberInSurah, dto.text),
          juz = dto.juz,
          page = dto.page,
        )
      }
      if (entities.isNotEmpty()) {
        dao.deleteSurah(surahNumber)
        dao.insertAll(entities)
        return@withContext SurahTextState.Success(
          surahNumber = surahNumber,
          ayahs = entities.map { SurahAyah(it.numberInSurah, it.arabicText) },
          fromOfflineCache = false,
        )
      }
    } catch (e: Exception) {
      // 3. Fallback to bundled offline verses if available
      val fallback = SurahCatalog.offlineFallbackVerses[surahNumber]
      if (fallback != null) {
        return@withContext SurahTextState.Success(
          surahNumber = surahNumber,
          ayahs = fallback.map {
            SurahAyah(
              numberInSurah = it.numberInSurah,
              arabicText = stripLeadingBismillahIfNeeded(surahNumber, it.numberInSurah, it.text),
            )
          },
          fromOfflineCache = true,
        )
      }
      return@withContext SurahTextState.Error(
        surahNumber = surahNumber,
        errorKind = SurahErrorKind.NETWORK_OR_LOAD_FAILED,
        detail = e.localizedMessage,
      )
    }

    SurahTextState.Error(
      surahNumber = surahNumber,
      errorKind = SurahErrorKind.EMPTY_RESPONSE,
    )
  }

  companion object {
    private val bismillahBaseWords = listOf("بسم", "الله", "الرحمن", "الرحيم")

    private fun isArabicMarkOrZeroWidth(ch: Char): Boolean {
      val code = ch.code
      return code in 0x0610..0x061A ||
        code in 0x064B..0x065F ||
        code == 0x0670 ||
        code == 0x0640 ||
        code in 0x06D6..0x06ED ||
        code == 0xFEFF ||
        code in 0x200B..0x200D
    }

    private fun normalizeAlef(ch: Char): Char = when (ch) {
      'ٱ', 'أ', 'إ', 'آ' -> 'ا'
      else -> ch
    }

    /**
     * api.alquran.cloud prepends Bismillah directly into Ayah 1 for Surahs 2..8 and 10..114.
     * Since the UI displays the Bismillah header once above Ayah 1, strip the duplicate prefix.
     */
    fun stripLeadingBismillahIfNeeded(surahNumber: Int, numberInSurah: Int, rawText: String): String {
      if (surahNumber == 1 || surahNumber == 9 || numberInSurah != 1) return rawText
      val len = rawText.length
      var i = 0
      val words = mutableListOf<String>()
      val currentWord = StringBuilder()

      while (i < len && words.size < 4) {
        val ch = rawText[i]
        if (ch.isWhitespace()) {
          if (currentWord.isNotEmpty()) {
            words.add(currentWord.toString())
            currentWord.clear()
            if (words.size == 4) break
          }
          i++
          continue
        }
        if (!isArabicMarkOrZeroWidth(ch)) {
          currentWord.append(normalizeAlef(ch))
        }
        i++
      }
      if (currentWord.isNotEmpty() && words.size < 4) {
        words.add(currentWord.toString())
      }

      if (words != bismillahBaseWords) return rawText

      while (i < len && (rawText[i].isWhitespace() || isArabicMarkOrZeroWidth(rawText[i]))) {
        i++
      }
      val remainder = rawText.substring(i).trimStart()
      return if (remainder.isNotEmpty()) remainder else rawText
    }
  }
}
