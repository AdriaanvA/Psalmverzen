package nl.psalmbladmuziek.app

import android.content.Context
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicReference

/** Eén zoekresultaat: het vers plus de regel die getoond wordt (de matchende regel). */
data class SearchResult(val verse: Verse, val displayLine: String)

/**
 * In-memory zoekindex over alle verzen (per regel). Wordt eenmalig lui opgebouwd
 * bij de eerste zoekactie. Toont bij een treffer de regel waarin het woord voorkomt.
 */
object VerseSearchIndex {
    private data class Entry(val verse: Verse, val lines: List<String>, val haystack: String)

    private data class Cache(val generation: Long, val entries: List<Entry>?)
    private val cache = AtomicReference(Cache(0, null))

    private val buildLock = Any()

    fun clear() {
        cache.updateAndGet { Cache(it.generation + 1, null) }
    }

    fun search(context: Context, query: String): List<SearchResult> {
        val index = ensureIndex(context)
        val q = query.trim().lowercase()
        return index.mapNotNull { entry ->
            checkCancelled()
            if (q.isEmpty()) {
                SearchResult(entry.verse, entry.verse.firstLine)
            } else if (entry.haystack.contains(q)) {
                val matchingLine = entry.lines.firstOrNull { it.lowercase().contains(q) }
                    ?: entry.verse.firstLine
                SearchResult(entry.verse, matchingLine)
            } else {
                null
            }
        }
    }

    private fun ensureIndex(context: Context): List<Entry> {
        cache.get().entries?.let { return it }
        synchronized(buildLock) {
            while (true) {
                checkCancelled()
                val current = cache.get()
                current.entries?.let { return it }
                val built = build(context)
                if (cache.compareAndSet(current, Cache(current.generation, built))) return built
            }
        }
    }

    private fun build(context: Context): List<Entry> {
        val result = ArrayList<Entry>()
        HymnRepository.bookTitles(context).forEach { book ->
            HymnRepository.groupsForBook(book).forEach { group ->
                checkCancelled()
                val first = group.verses.firstOrNull() ?: return@forEach
                if (HymnRepository.isHiddenSchriftlied(context, first.type, first.number)) return@forEach
                val linesByVerse = ScoreBundleRenderer.readVerseLines(context, first.type, first.number)
                group.verses.forEach { verse ->
                    checkCancelled()
                    val lines = linesByVerse[verse.verse] ?: listOf(verse.firstLine)
                    val haystack = (verse.firstLine + " " + lines.joinToString(" ")).lowercase()
                    result.add(Entry(verse, lines, haystack))
                }
            }
        }
        return result
    }

    private fun checkCancelled() {
        if (Thread.currentThread().isInterrupted) throw CancellationException("Zoekopdracht geannuleerd")
    }
}

