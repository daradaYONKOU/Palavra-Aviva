package com.example.data.remote

import android.text.Html
import android.util.JsonReader
import com.example.data.db.VerseEntity
import com.example.data.model.BibleCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.io.BufferedInputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

class BibleRemoteDataSource {

  private val client = OkHttpClient.Builder()
    .connectTimeout(20, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .build()

  /**
   * Fetches a single chapter from Bolls.life open Bible API (no API key required).
   */
  suspend fun fetchChapterFromBolls(
    versionId: String,
    bollsCode: String,
    bookId: Int,
    chapter: Int,
  ): Result<List<VerseEntity>> = withContext(Dispatchers.IO) {
    runCatching {
      val url = "https://bolls.life/get-chapter/$bollsCode/$bookId/$chapter/"
      val request = Request.Builder()
        .url(url)
        .header("User-Agent", "BibliaAvivaApp/1.0")
        .build()

      client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
          throw IllegalStateException("Servidor respondeu com código ${response.code}.")
        }
        val body = response.body?.string()
          ?: throw IllegalStateException("Resposta vazia do servidor.")
        val array = JSONArray(body)
        val verses = ArrayList<VerseEntity>(array.length())
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val verseNum = obj.optInt("verse", i + 1)
          val rawText = obj.optString("text", "")
          val cleanText = stripHtml(rawText)
          if (cleanText.isNotBlank()) {
            verses.add(
              VerseEntity(
                versionId = versionId,
                bookId = bookId,
                chapter = chapter,
                verse = verseNum,
                text = cleanText,
              )
            )
          }
        }
        if (verses.isEmpty()) {
          throw IllegalStateException("Capítulo não disponível nesta versão.")
        }
        verses
      }
    }
  }

  /**
   * Downloads a complete 66-book Bible JSON (thiagobodruk/bible format) and streams it into
   * VerseEntity objects using Android's low-memory JsonReader.
   */
  suspend fun downloadFullBibleJson(
    versionId: String,
    url: String,
    onProgress: (Float, String) -> Unit,
  ): Result<Pair<List<VerseEntity>, Int>> = withContext(Dispatchers.IO) {
    runCatching {
      onProgress(0.05f, "Conectando ao acervo...")
      val request = Request.Builder()
        .url(url)
        .header("User-Agent", "BibliaAvivaApp/1.0")
        .build()

      client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
          throw IllegalStateException("Não foi possível baixar (código ${response.code}).")
        }
        val stream = response.body?.byteStream()
          ?: throw IllegalStateException("Fluxo de download vazio.")
        onProgress(0.25f, "Processando livros e versículos...")
        parseThiagoBodrukStream(versionId, stream) { booksDone ->
          val progress = 0.25f + (booksDone.coerceAtMost(66) / 66f) * 0.65f
          onProgress(progress, "Lendo livro $booksDone de 66...")
        }
      }
    }
  }

  /**
   * Parses a local or remote InputStream formatted like thiagobodruk/bible JSON:
   * [ { "abbrev": "gn", "name": "Gênesis", "chapters": [ ["v1", "v2"], ... ] }, ... ]
   * Safely skips UTF-8 BOM if present.
   */
  fun parseThiagoBodrukStream(
    versionId: String,
    rawStream: InputStream,
    onBookParsed: (Int) -> Unit = {},
  ): Pair<List<VerseEntity>, Int> {
    val buffered = BufferedInputStream(rawStream)
    buffered.mark(4)
    val b1 = buffered.read()
    val b2 = buffered.read()
    val b3 = buffered.read()
    if (!(b1 == 0xEF && b2 == 0xBB && b3 == 0xBF)) {
      buffered.reset()
    }

    val verses = ArrayList<VerseEntity>(31500)
    var totalChapters = 0
    var bookIndex = 0

    JsonReader(InputStreamReader(buffered, StandardCharsets.UTF_8)).use { reader ->
      reader.beginArray()
      while (reader.hasNext()) {
        bookIndex += 1
        var abbrev = ""
        val chaptersList = ArrayList<List<String>>()
        reader.beginObject()
        while (reader.hasNext()) {
          when (reader.nextName()) {
            "abbrev" -> abbrev = reader.nextString()
            "chapters" -> {
              reader.beginArray()
              while (reader.hasNext()) {
                val chapterVerses = ArrayList<String>()
                reader.beginArray()
                while (reader.hasNext()) {
                  chapterVerses.add(reader.nextString().trim())
                }
                reader.endArray()
                chaptersList.add(chapterVerses)
              }
              reader.endArray()
            }
            else -> reader.skipValue()
          }
        }
        reader.endObject()

        val canonicalBook = BibleCatalog.bookByAbbrev(abbrev)
          ?: BibleCatalog.books.getOrNull(bookIndex - 1)
        val bookId = canonicalBook?.id ?: bookIndex

        chaptersList.forEachIndexed { chIdx, chapterVerses ->
          val chNum = chIdx + 1
          totalChapters += 1
          chapterVerses.forEachIndexed { vIdx, vText ->
            val clean = stripHtml(vText)
            if (clean.isNotBlank()) {
              verses.add(
                VerseEntity(
                  versionId = versionId,
                  bookId = bookId,
                  chapter = chNum,
                  verse = vIdx + 1,
                  text = clean,
                )
              )
            }
          }
        }
        onBookParsed(bookIndex)
      }
      reader.endArray()
    }

    if (verses.isEmpty()) {
      throw IllegalStateException("Nenhum versículo válido encontrado no arquivo.")
    }
    return verses to totalChapters
  }

  private fun stripHtml(raw: String): String {
    val withoutSup = raw.replace(Regex("<sup[^>]*>.*?</sup>", RegexOption.IGNORE_CASE), "")
    val withoutS = withoutSup.replace(Regex("<S>.*?</S>", RegexOption.IGNORE_CASE), "")
    val decoded = Html.fromHtml(withoutS, Html.FROM_HTML_MODE_LEGACY).toString()
    return decoded
      .replace('\u00A0', ' ')
      .replace(Regex("\\s+"), " ")
      .trim()
  }
}
