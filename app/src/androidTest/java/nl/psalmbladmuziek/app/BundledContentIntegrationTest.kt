package nl.psalmbladmuziek.app

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.pow

@RunWith(AndroidJUnit4::class)
class BundledContentIntegrationTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Before
    fun loadRepository() {
        HymnRepository.ensureLoaded(context)
    }

    @Test
    fun everyManifestVerseHasReadableText() {
        val failures = allVerses().filter { verse ->
            ScoreBundleRenderer.readVerseText(context, verse).isBlank()
        }

        assertTrue("Unreadable verse text: ${failures.take(10)}", failures.isEmpty())
    }

    @Test
    fun everyMusicalVerseProducesAValidScoreModel() {
        val failures = allVerses()
            .filterNot { it.fileName.endsWith(".txt", ignoreCase = true) }
            .filter { verse ->
                val model = JSONObject(ScoreBundleRenderer.readScoreModel(context, verse))
                (model.optJSONArray("lines")?.length() ?: 0) == 0
            }

        assertTrue("Invalid score models: ${failures.take(10)}", failures.isEmpty())
    }

    @Test
    fun playbackEventsContainStableIdsAndRespectTransposition() {
        val verses = HymnRepository.versesFor("Psalm", 1).take(2)
        val original = MelodyPlaybackModel.buildEvents(context, verses, transposeSemitones = 0)
        val transposed = MelodyPlaybackModel.buildEvents(context, verses, transposeSemitones = 2)
        val soundingOriginal = original.filter { it.frequenciesHz.isNotEmpty() }
        val soundingTransposed = transposed.filter { it.frequenciesHz.isNotEmpty() }

        assertFalse(soundingOriginal.isEmpty())
        assertEquals(soundingOriginal.size, soundingTransposed.size)
        assertTrue(soundingOriginal.all { !it.playbackId.isNullOrBlank() })
        val expectedRatio = 2.0.pow(2.0 / 12.0)
        assertEquals(
            expectedRatio,
            soundingTransposed.first().frequenciesHz.first() / soundingOriginal.first().frequenciesHz.first(),
            0.000001
        )
        assertTrue(original.any { it.frequenciesHz.isEmpty() && it.durationBeats == 0.5 })
    }

    @Test
    fun psalter120UsesOneFlatForDisplayAndPlayback() {
        val verse = Verse("Psalter", 120, 1, "Psalter120_v1.json", "")
        val model = JSONObject(ScoreBundleRenderer.readScoreModel(context, verse))
        assertEquals(-1, model.getInt("fifths"))
        val slots = model.getJSONArray("lines").getJSONObject(0).getJSONArray("slots")
        val notes = (0 until slots.length()).flatMap { index ->
            val slotNotes = slots.getJSONObject(index).getJSONArray("notes")
            (0 until slotNotes.length()).map { slotNotes.getJSONObject(it) }
        }
        val flat = notes.first { it.optString("step") == "B" && !it.optBoolean("rest") }
        assertEquals(-1, flat.getInt("alter"))
        assertEquals(4, flat.getInt("octave"))

        val event = MelodyPlaybackModel.buildEvents(context, listOf(verse))
            .first { it.playbackId == flat.getString("playbackId") }
        assertEquals(MelodyPlaybackModel.midiToFrequencyHz(70), event.frequenciesHz.single(), 0.000001)
    }

    @Test
    fun betaCollectionsAreIndependentAndDisabledWhenBetaIsTurnedOff() {
        val isolatedContext = object : ContextWrapper(context) {
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences =
                super.getSharedPreferences("${name}_beta_test", mode)
        }
        val prefs = isolatedContext.getSharedPreferences("psalmenapp_settings", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        try {
            assertFalse(AppSettings.showBetaContent(isolatedContext))
            assertTrue(HymnRepository.isHiddenSchriftlied(isolatedContext, "Gezang", 14))
            assertFalse(HymnRepository.bookTitles(isolatedContext).contains(HymnRepository.PSALTERS_TITLE))

            prefs.edit().putBoolean("show_psalters", true).commit()
            assertTrue(AppSettings.showBetaContent(isolatedContext))
            assertTrue(HymnRepository.isHiddenSchriftlied(isolatedContext, "Gezang", 14))
            assertTrue(HymnRepository.bookTitles(isolatedContext).contains(HymnRepository.PSALTERS_TITLE))
            assertFalse(HymnRepository.bookTitles(isolatedContext).contains(HymnRepository.LIEDEREN_TITLE))

            AppSettings.setShowPsalters(isolatedContext, false)
            assertTrue(AppSettings.showBetaContent(isolatedContext))
            AppSettings.setShowLiederen(isolatedContext, true)
            assertEquals(
                listOf(HymnRepository.PSALMS_TITLE, HymnRepository.HYMNS_TITLE, HymnRepository.LIEDEREN_TITLE),
                HymnRepository.bookTitles(isolatedContext)
            )
            AppSettings.setShowSchriftliederen(isolatedContext, true)
            assertFalse(HymnRepository.isHiddenSchriftlied(isolatedContext, "Gezang", 14))
            AppSettings.setShowPsalters(isolatedContext, true)

            AppSettings.setShowBetaContent(isolatedContext, false)
            assertFalse(AppSettings.showBetaContent(isolatedContext))
            assertTrue(HymnRepository.isHiddenSchriftlied(isolatedContext, "Gezang", 14))
            assertFalse(HymnRepository.bookTitles(isolatedContext).contains(HymnRepository.LIEDEREN_TITLE))

            AppSettings.setShowBetaContent(isolatedContext, true)
            assertTrue(AppSettings.showBetaContent(isolatedContext))
            assertFalse(AppSettings.showSchriftliederen(isolatedContext))
            assertFalse(AppSettings.showLiederen(isolatedContext))
            assertFalse(AppSettings.showPsalters(isolatedContext))
            assertTrue(HymnRepository.isHiddenSchriftlied(isolatedContext, "Gezang", 14))
            assertEquals(listOf(HymnRepository.PSALMS_TITLE, HymnRepository.HYMNS_TITLE), HymnRepository.bookTitles(isolatedContext))
        } finally {
            prefs.edit().clear().commit()
        }
    }

    @Test
    fun everyTextLineMatchesItsVerseMelodySyllableCount() {
        val failures = allVerses().flatMap { verse ->
            val textPath = when (verse.type) {
                "Gezang" -> "content/gezangen/texts/Gezang${verse.number.toString().padStart(3, '0')}.json"
                "Psalm" -> "content/psalms/texts/Psalm${verse.number.toString().padStart(3, '0')}.json"
                "Psalter" -> "content/psalters/texts/Psalter${verse.number}.json"
                else -> return@flatMap emptyList()
            }
            val text = JSONObject(ContentStorage.readBundledAsset(context, textPath))
            val verseObject = text.optJSONArray("verses")?.let { verses ->
                (0 until verses.length()).asSequence()
                    .mapNotNull { verses.optJSONObject(it) }
                    .firstOrNull { it.optInt("number") == verse.verse }
            } ?: return@flatMap emptyList()
            val defaultPath = verseObject.optString("melodyFile").ifBlank {
                text.optString("melodyFile").ifBlank {
                    "content/melodies/${verse.fileName.removeSuffix("_v${verse.verse}.json")}.json"
                }
            }
            val tunePaths = text.optJSONArray("tunes")?.let { tunes ->
                (0 until tunes.length()).mapNotNull { tunes.optJSONObject(it)?.optString("melodyFile")?.ifBlank { null } }
            }.orEmpty()
            val textLines = verseObject.optJSONArray("lines") ?: return@flatMap emptyList()
            (listOf(defaultPath) + tunePaths).distinct().flatMap { melodyPath ->
                val melodyLines = JSONObject(ContentStorage.readBundledAsset(context, melodyPath))
                    .optJSONObject("melody")?.optJSONArray("lines") ?: return@flatMap emptyList()
                buildList {
                    for (lineIndex in 0 until textLines.length()) {
                        val line = textLines.optJSONObject(lineIndex) ?: continue
                        val tokenCount = line.optJSONArray("tokens")?.length() ?: 0
                        val notes = melodyLines.optJSONArray(lineIndex % melodyLines.length()) ?: continue
                        val lyricSlots = (0 until notes.length()).count { noteIndex ->
                            val note = notes.optJSONObject(noteIndex) ?: return@count false
                            note.optBoolean("lyricSlot") && !note.optBoolean("hidden") && !note.optBoolean("rest")
                        }
                        if (tokenCount != lyricSlots) {
                            add("${verse.fileName} ($melodyPath) line ${lineIndex + 1}: tokens=$tokenCount slots=$lyricSlots")
                        }
                    }
                }
            }
        }

        assertTrue("Text/melody syllable mismatches: ${failures.take(10)}", failures.isEmpty())
    }

    @Test
    fun everyReferencedMelodyFileExistsInAllRenditions() {
        val textDirs = listOf(
            "content/psalms/texts",
            "content/psalms/datheen/texts",
            "content/psalms/revius/texts",
            "content/psalms/marnix/texts",
            "content/gezangen/texts",
            "content/liederen/texts",
            "content/psalters/texts"
        )
        val missing = textDirs.flatMap { dir ->
            context.assets.list(dir).orEmpty().filter { it.endsWith(".json") }.flatMap { name ->
                val text = JSONObject(ContentStorage.readBundledAsset(context, "$dir/$name"))
                val verses = text.optJSONArray("verses")
                val perVerse = (0 until (verses?.length() ?: 0)).map {
                    verses?.optJSONObject(it)?.optString("melodyFile").orEmpty()
                }
                (perVerse + text.optString("melodyFile"))
                    .filter { it.isNotBlank() && !assetExists(it) }
                    .map { "$dir/$name -> $it" }
            }
        }

        assertTrue("Missing melody files: ${missing.take(10)}", missing.isEmpty())
    }

    private fun assetExists(path: String): Boolean =
        runCatching { context.assets.open(path).close() }.isSuccess

    private fun allVerses(): List<Verse> = listOf(
        HymnRepository.PSALMS_TITLE, HymnRepository.HYMNS_TITLE,
        HymnRepository.PSALTERS_TITLE, HymnRepository.LIEDEREN_TITLE
    )
        .flatMap(HymnRepository::groupsForBook)
        .flatMap { it.verses }
}
