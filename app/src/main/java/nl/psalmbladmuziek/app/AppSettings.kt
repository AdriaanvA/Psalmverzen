package nl.psalmbladmuziek.app

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

/** Eén definitie van een highlight-kleur: weergavenaam + hex. */
data class PlaybackHighlightColor(val name: String, val hex: String)

/**
 * Eenvoudige app-instellingen (SharedPreferences).
 */
object AppSettings {
    private const val PREFS = "psalmenapp_settings"
    private const val KEY_TEXT_SCALE = "text_scale"
    private const val KEY_NOTE_SCALE = "note_scale"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_TEXT_ONLY = "text_only"
    private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
    private const val KEY_SHOW_SCHRIFTLIEDEREN = "show_schriftliederen"
    private const val KEY_SHOW_PSALTERS = "show_psalters"
    private const val KEY_SHOW_LIEDEREN = "show_liederen"
    private const val KEY_LIEDEREN_UNLOCKED = "liederen_unlocked"
    private const val KEY_BETA_CONTENT = "beta_content"
    private const val KEY_PSALM_GRID_COLUMNS = "psalm_grid_columns"
    private const val KEY_ALLOW_LINE_WRAP = "allow_line_wrap"
    private const val KEY_DARK_SHEET = "dark_sheet"
    private const val KEY_SHOW_RESTS = "show_rests"
    private const val KEY_TEXT_ALIGN = "text_align"
    private const val KEY_COMBINE_LINES = "combine_lines"
    private const val KEY_PSALM_VERSION = "psalm_version"
    private const val KEY_RHYTHM_MODE = "rhythm_mode"
    private const val KEY_TOPBAR_ACTION_ICON = "topbar_action_icon"
    private const val KEY_PLAYBACK_TEMPO = "playback_tempo"
    private const val KEY_PLAYBACK_TIMBRE = "playback_timbre"
    private const val KEY_PLAYBACK_REGISTRATION = "playback_registration"
    private const val KEY_PLAYBACK_VOICING = "playback_voicing"
    private const val KEY_PLAYBACK_HIGHLIGHT_COLOR = "playback_highlight_color"
    private const val KEY_SHOW_FOUR_PART_SCORE = "show_four_part_score"
    /** Themamodus: 0 = systeem volgen, 1 = altijd licht, 2 = altijd donker. */
    const val THEME_SYSTEM = 0
    const val THEME_LIGHT = 1
    const val THEME_DARK = 2

    /** Tekstuitlijning in de bladmuziek: 0 = links, 1 = centrisch, 2 = vullend, 3 = doorlopend. */
    const val ALIGN_LEFT = 0
    const val ALIGN_CENTER = 1
    const val ALIGN_FILL = 2
    const val ALIGN_CONTINUOUS = 3

    /** Bestaande waarden blijven behouden voor opgeslagen voorkeuren. */
    const val DISPLAY_BOTH = 0
    const val DISPLAY_TEXT = 1
    const val DISPLAY_NOTES = 2
    const val DISPLAY_TEXT_CHORDS = 3
    const val DISPLAY_BOTH_CHORDS = 4
    const val DISPLAY_FOUR_PART_LYRICS = 5
    const val DISPLAY_FOUR_PART = 6
    const val DISPLAY_FOUR_PART_DISCANT_LYRICS = 7
    const val DISPLAY_FOUR_PART_DISCANT = 8
    private const val KEY_DISPLAY_MODE = "display_mode"

    /** Psalmberijming: 0 = 1773 (huidig), 1 = Datheen, 2 = Revius, 3 = Marnix 1591. */
    const val PSALM_VERSION_1773 = 0
    const val PSALM_VERSION_DATHEEN = 1
    const val PSALM_VERSION_REVIUS = 2
    const val PSALM_VERSION_MARNIX = 3

    /** Ritme: 0 = ritmisch, 1 = iso-ritmisch (kwartnoten als halve noten). */
    const val RHYTHM_RHYTHMIC = 0
    const val RHYTHM_ISOMETRIC = 1

    /** Topbar-actie in portrait: 0 = delen, 1 = afspelen. */
    const val TOPBAR_ACTION_SHARE = 0
    const val TOPBAR_ACTION_PLAY = 1

    /** Afspelen: tempo in procenten van de basisduur (50..150, standaard 100). */
    const val MIN_PLAYBACK_TEMPO = 50
    const val MAX_PLAYBACK_TEMPO = 150
    const val DEFAULT_PLAYBACK_TEMPO = 100
    const val PLAYBACK_VOICING_DISCANT = 0
    const val PLAYBACK_VOICING_CHORDS = 1

    /** Enige bron voor de highlight-kleuren: volgorde = opgeslagen keuze-index. */
    val PLAYBACK_HIGHLIGHT_COLORS = listOf(
        PlaybackHighlightColor("IJsblauw", "#00695C"),
        PlaybackHighlightColor("Intensblauw", "#007C91"),
        PlaybackHighlightColor("Oranje", "#FF9800"),
        PlaybackHighlightColor("Rood", "#D32F2F"),
    )

    /** Orgelregistratie: bitmask met afzonderlijk inschakelbare registers. */
    const val REGISTER_BOURDON16 = 1
    const val REGISTER_PRESTANT8 = 2
    const val REGISTER_HOLPIJP8 = 4
    const val REGISTER_ROERFLUIT8 = 8
    const val REGISTER_GEDEKT8 = 16
    const val REGISTER_OCTAAF4 = 32
    const val REGISTER_FLUIT4 = 64
    const val REGISTER_QUINTFLUIT = 128
    const val REGISTER_FLUIT_SOLO = 256
    const val REGISTER_ORCHESTRAL_STRINGS = 512
    const val REGISTER_TREMULANT = 1024
    const val MAX_PLAYBACK_REGISTRATION_WEIGHT = 5
    const val DEFAULT_PLAYBACK_REGISTRATION = REGISTER_HOLPIJP8
    private const val ALL_PLAYBACK_REGISTERS = REGISTER_BOURDON16 or REGISTER_PRESTANT8 or REGISTER_HOLPIJP8 or
        REGISTER_ROERFLUIT8 or REGISTER_GEDEKT8 or REGISTER_OCTAAF4 or REGISTER_FLUIT4 or REGISTER_QUINTFLUIT or
        REGISTER_FLUIT_SOLO or REGISTER_ORCHESTRAL_STRINGS or REGISTER_TREMULANT
    private val PLAYBACK_REGISTRATION_ORDER = intArrayOf(
        REGISTER_BOURDON16,
        REGISTER_PRESTANT8,
        REGISTER_HOLPIJP8,
        REGISTER_ROERFLUIT8,
        REGISTER_GEDEKT8,
        REGISTER_OCTAAF4,
        REGISTER_FLUIT4,
        REGISTER_QUINTFLUIT,
        REGISTER_TREMULANT,
        REGISTER_FLUIT_SOLO,
        REGISTER_ORCHESTRAL_STRINGS
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Onthouden tekst-schaal (blijft bewaard na herstart). */
    fun textScale(context: Context, default: Double): Double =
        prefs(context).getFloat(KEY_TEXT_SCALE, default.toFloat()).toDouble()

    fun setTextScale(context: Context, value: Double) {
        prefs(context).edit { putFloat(KEY_TEXT_SCALE, value.toFloat()) }
    }

    /** Onthouden noten-schaal (blijft bewaard na herstart). */
    fun noteScale(context: Context, default: Double): Double =
        prefs(context).getFloat(KEY_NOTE_SCALE, default.toFloat()).toDouble()

    fun setNoteScale(context: Context, value: Double) {
        prefs(context).edit { putFloat(KEY_NOTE_SCALE, value.toFloat()) }
    }

    /** Themavoorkeur (0=systeem, 1=licht, 2=donker). Bladmuziek zelf blijft altijd licht.
     *  Standaard = licht. */
    fun themeMode(context: Context): Int =
        prefs(context).getInt(KEY_THEME_MODE, THEME_SYSTEM)

    fun setThemeMode(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_THEME_MODE, value) }
    }

    /** Standaard 'alleen tekst' tonen (geen notenbalk) bij het openen van een vers. */
    fun textOnly(context: Context): Boolean =
        displayMode(context) == DISPLAY_TEXT

    fun showChords(context: Context): Boolean =
        displayMode(context) == DISPLAY_TEXT_CHORDS || displayMode(context) == DISPLAY_BOTH_CHORDS

    fun textWithChords(context: Context): Boolean =
        displayMode(context) == DISPLAY_TEXT_CHORDS

    fun showFourPart(context: Context): Boolean =
        isFourPartDisplayMode(displayMode(context))

    internal fun isFourPartDisplayMode(mode: Int): Boolean =
        mode in DISPLAY_FOUR_PART_LYRICS..DISPLAY_FOUR_PART_DISCANT

    internal fun isDiscantPedalDisplayMode(mode: Int): Boolean =
        mode == DISPLAY_FOUR_PART_DISCANT_LYRICS || mode == DISPLAY_FOUR_PART_DISCANT

    fun discantPedalMode(context: Context): Boolean =
        isDiscantPedalDisplayMode(displayMode(context))

    internal fun availableDisplayModes(): List<Int> = buildList {
        add(DISPLAY_BOTH)
        add(DISPLAY_TEXT)
        add(DISPLAY_NOTES)
        add(DISPLAY_TEXT_CHORDS)
        add(DISPLAY_BOTH_CHORDS)
        add(DISPLAY_FOUR_PART_LYRICS)
        add(DISPLAY_FOUR_PART)
        add(DISPLAY_FOUR_PART_DISCANT_LYRICS)
        add(DISPLAY_FOUR_PART_DISCANT)
    }

    internal fun effectiveDisplayMode(mode: Int): Int = when (mode) {
        DISPLAY_TEXT_CHORDS,
        DISPLAY_BOTH_CHORDS,
        DISPLAY_FOUR_PART_LYRICS,
        DISPLAY_FOUR_PART,
        DISPLAY_FOUR_PART_DISCANT_LYRICS,
        DISPLAY_FOUR_PART_DISCANT -> mode
        DISPLAY_BOTH, DISPLAY_TEXT, DISPLAY_NOTES -> mode
        else -> DISPLAY_BOTH
    }

    /** Migreert de oude 'alleen tekst'-schakelaar naar de weergavekeuze. */
    fun displayMode(context: Context): Int {
        val p = prefs(context)
        val default = if (p.getBoolean(KEY_TEXT_ONLY, false)) DISPLAY_TEXT else DISPLAY_BOTH
        return effectiveDisplayMode(p.getInt(KEY_DISPLAY_MODE, default))
    }

    fun setDisplayMode(context: Context, value: Int) {
        val allowed = effectiveDisplayMode(value)
        prefs(context).edit { putInt(KEY_DISPLAY_MODE, allowed) }
    }

    /** Lettergrepen onder de noten tonen (weergave 'beide'); bij 'noten' verborgen. */
    fun showLyrics(context: Context): Boolean =
        displayMode(context) != DISPLAY_NOTES &&
            displayMode(context) != DISPLAY_FOUR_PART &&
            displayMode(context) != DISPLAY_FOUR_PART_DISCANT

    /** Scherm aan laten tijdens het lezen van een vers (geen automatische time-out). */
    fun keepScreenOn(context: Context): Boolean =
        prefs(context).getBoolean(KEY_KEEP_SCREEN_ON, false)

    fun setKeepScreenOn(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_KEEP_SCREEN_ON, value) }
    }

    /** Bestaande gebruikers behouden hun afzonderlijk ingeschakelde bundels. */
    fun showBetaContent(context: Context): Boolean {
        val p = prefs(context)
        val legacyLiederen = p.getBoolean(KEY_SHOW_LIEDEREN, false)
        val legacyEnabled = p.getBoolean(KEY_SHOW_SCHRIFTLIEDEREN, false) ||
            p.getBoolean(KEY_SHOW_PSALTERS, false) ||
            (legacyLiederen && p.getBoolean(KEY_LIEDEREN_UNLOCKED, legacyLiederen))
        return p.getBoolean(KEY_BETA_CONTENT, legacyEnabled)
    }

    fun setShowBetaContent(context: Context, value: Boolean) {
        prefs(context).edit {
            putBoolean(KEY_BETA_CONTENT, value)
            if (!value) {
                putBoolean(KEY_SHOW_SCHRIFTLIEDEREN, false)
                putBoolean(KEY_SHOW_PSALTERS, false)
                putBoolean(KEY_SHOW_LIEDEREN, false)
            }
        }
    }

    fun showSchriftliederen(context: Context): Boolean =
        showBetaContent(context) && prefs(context).getBoolean(KEY_SHOW_SCHRIFTLIEDEREN, false)

    fun setShowSchriftliederen(context: Context, value: Boolean) {
        setBetaCollection(context, KEY_SHOW_SCHRIFTLIEDEREN, value)
    }

    fun showPsalters(context: Context): Boolean =
        showBetaContent(context) && prefs(context).getBoolean(KEY_SHOW_PSALTERS, false)

    fun setShowPsalters(context: Context, value: Boolean) {
        setBetaCollection(context, KEY_SHOW_PSALTERS, value)
    }

    fun showLiederen(context: Context): Boolean {
        val p = prefs(context)
        val enabled = p.getBoolean(KEY_SHOW_LIEDEREN, false)
        return showBetaContent(context) && enabled && p.getBoolean(KEY_LIEDEREN_UNLOCKED, enabled)
    }

    fun setShowLiederen(context: Context, value: Boolean) {
        setBetaCollection(context, KEY_SHOW_LIEDEREN, value)
    }

    private fun setBetaCollection(context: Context, key: String, value: Boolean) {
        val betaEnabled = showBetaContent(context)
        prefs(context).edit {
            putBoolean(KEY_BETA_CONTENT, betaEnabled)
            putBoolean(key, value && betaEnabled)
            if (key == KEY_SHOW_LIEDEREN) putBoolean(KEY_LIEDEREN_UNLOCKED, true)
        }
    }

    /** Gekozen melodie (index in "tunes") voor een lied met meerdere wijzen, bv. Psalter 2. */
    fun tuneIndex(context: Context, type: String, number: Int): Int =
        prefs(context).getInt("tune_${type}_$number", 0)

    fun setTuneIndex(context: Context, type: String, number: Int, index: Int) {
        prefs(context).edit { putInt("tune_${type}_$number", index) }
    }

    /** Aantal kolommen in het psalmoverzicht. */
    const val MIN_PSALM_GRID_COLUMNS = 4
    const val MAX_PSALM_GRID_COLUMNS = 12
    const val DEFAULT_PSALM_GRID_COLUMNS = 7

    fun psalmGridColumns(context: Context): Int =
        prefs(context)
            .getInt(KEY_PSALM_GRID_COLUMNS, DEFAULT_PSALM_GRID_COLUMNS)
            .coerceIn(MIN_PSALM_GRID_COLUMNS, MAX_PSALM_GRID_COLUMNS)

    fun setPsalmGridColumns(context: Context, value: Int) {
        prefs(context).edit {
            putInt(KEY_PSALM_GRID_COLUMNS, value.coerceIn(MIN_PSALM_GRID_COLUMNS, MAX_PSALM_GRID_COLUMNS))
        }
    }

    /** Regelafbreking toestaan: lange notenregel over 2 rijen (2e rij rechts uitgelijnd),
     *  zodat de tekst groter blijft i.p.v. sterk terug te schalen. */
    fun allowLineWrap(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ALLOW_LINE_WRAP, false)

    fun setAllowLineWrap(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_ALLOW_LINE_WRAP, value) }
    }

    /** Bladmuziek ook donker maken wanneer het donkere thema actief is.
     *  Standaard uit: het blad blijft normaal altijd licht ('papier'). */
    fun darkSheet(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DARK_SHEET, false)

    fun setDarkSheet(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_DARK_SHEET, value) }
    }

    /** Rusttekens (rusten) in de bladmuziek tonen. Standaard uit voor maximale regelbreedte.
     *  Bij achtste-nootmuziek worden rusten alsnog getoond door de renderer. */
    fun showRests(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SHOW_RESTS, false)

    fun setShowRests(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_SHOW_RESTS, value) }
    }

    /** Tekstuitlijning in de bladmuziek (0=links, 1=centrisch, 2=vullend, 3=doorlopend). Standaard centrisch. */
    fun textAlign(context: Context): Int =
        prefs(context).getInt(KEY_TEXT_ALIGN, ALIGN_CENTER)

    fun setTextAlign(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_TEXT_ALIGN, value) }
    }

    /** Twee opeenvolgende (korte) tekstregels op één notenregel combineren als ze passen
     *  (handig in landscape / op tablets). Standaard uit. */
    fun combineLines(context: Context): Boolean =
        prefs(context).getBoolean(KEY_COMBINE_LINES, false)

    fun setCombineLines(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_COMBINE_LINES, value) }
    }

    /** Psalmberijming voor de psalmen. Gezangen blijven ongewijzigd. */
    fun psalmVersion(context: Context): Int =
        prefs(context).getInt(KEY_PSALM_VERSION, PSALM_VERSION_1773)

    fun setPsalmVersion(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_PSALM_VERSION, value) }
    }

    /** Ritmische of iso-ritmische notatie. */
    fun rhythmMode(context: Context): Int =
        prefs(context).getInt(KEY_RHYTHM_MODE, RHYTHM_RHYTHMIC)

    fun setRhythmMode(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_RHYTHM_MODE, value) }
    }

    fun topBarActionIcon(context: Context): Int =
        prefs(context).getInt(KEY_TOPBAR_ACTION_ICON, TOPBAR_ACTION_PLAY)

    fun setTopBarActionIcon(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_TOPBAR_ACTION_ICON, value) }
    }

    fun playbackTempo(context: Context): Int =
        prefs(context)
            .getInt(KEY_PLAYBACK_TEMPO, DEFAULT_PLAYBACK_TEMPO)
            .coerceIn(MIN_PLAYBACK_TEMPO, MAX_PLAYBACK_TEMPO)

    fun setPlaybackTempo(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_PLAYBACK_TEMPO, value.coerceIn(MIN_PLAYBACK_TEMPO, MAX_PLAYBACK_TEMPO)) }
    }

    fun playbackVoicing(context: Context): Int =
        prefs(context).getInt(KEY_PLAYBACK_VOICING, PLAYBACK_VOICING_DISCANT)
            .coerceIn(PLAYBACK_VOICING_DISCANT, PLAYBACK_VOICING_CHORDS)

    fun setPlaybackVoicing(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_PLAYBACK_VOICING, value.coerceIn(PLAYBACK_VOICING_DISCANT, PLAYBACK_VOICING_CHORDS)) }
    }

    fun playbackHighlightColor(context: Context): Int =
        prefs(context).getInt(KEY_PLAYBACK_HIGHLIGHT_COLOR, 0)
            .coerceIn(0, PLAYBACK_HIGHLIGHT_COLORS.lastIndex)

    fun setPlaybackHighlightColor(context: Context, value: Int) {
        prefs(context).edit {
            putInt(KEY_PLAYBACK_HIGHLIGHT_COLOR, value.coerceIn(0, PLAYBACK_HIGHLIGHT_COLORS.lastIndex))
        }
    }

    /** Hex van de gekozen highlight-kleur (voor WebView/afspelen). */
    fun playbackHighlightColorHex(context: Context): String =
        PLAYBACK_HIGHLIGHT_COLORS[playbackHighlightColor(context)].hex

    fun showFourPartScore(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SHOW_FOUR_PART_SCORE, false)

    fun setShowFourPartScore(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_SHOW_FOUR_PART_SCORE, value) }
    }

    fun playbackRegistration(context: Context): Int {
        val p = prefs(context)
        val stored = if (p.contains(KEY_PLAYBACK_REGISTRATION)) {
            p.getInt(KEY_PLAYBACK_REGISTRATION, DEFAULT_PLAYBACK_REGISTRATION)
        } else {
            registrationFromLegacyTimbre(p.getInt(KEY_PLAYBACK_TIMBRE, 0))
        }
        return coercePlaybackRegistration(stored)
    }

    fun setPlaybackRegistration(context: Context, value: Int) {
        prefs(context).edit { putInt(KEY_PLAYBACK_REGISTRATION, coercePlaybackRegistration(value)) }
    }

    private fun registrationFromLegacyTimbre(value: Int): Int = when (value.coerceIn(0, 7)) {
        1 -> REGISTER_HOLPIJP8
        2 -> REGISTER_FLUIT_SOLO
        3 -> REGISTER_ORCHESTRAL_STRINGS
        4 -> REGISTER_BOURDON16 or REGISTER_PRESTANT8 or REGISTER_OCTAAF4 or REGISTER_FLUIT4
        5 -> REGISTER_ROERFLUIT8
        6 -> REGISTER_PRESTANT8 or REGISTER_OCTAAF4
        7 -> REGISTER_GEDEKT8 or REGISTER_FLUIT4
        else -> DEFAULT_PLAYBACK_REGISTRATION
    }

    private fun coercePlaybackRegistration(value: Int): Int {
        val masked = value and ALL_PLAYBACK_REGISTERS
        if (masked == 0) return 0
        var result = 0
        var weight = 0
        for (register in PLAYBACK_REGISTRATION_ORDER) {
            if (masked and register == 0) continue
            val registerWeight = playbackRegisterWeight(register)
            if (weight + registerWeight <= MAX_PLAYBACK_REGISTRATION_WEIGHT) {
                result = result or register
                weight += registerWeight
            }
        }
        return result
    }

    /** Gewicht van een register in de registratie-limiet. Enige bron; ook door de UI gebruikt. */
    fun playbackRegisterWeight(register: Int): Int = when (register) {
        REGISTER_TREMULANT -> 0
        REGISTER_ORCHESTRAL_STRINGS -> 2
        else -> 1
    }

    /** Past de opgeslagen themavoorkeur toe (recreëert actieve schermen indien nodig). */
    fun applyThemeMode(context: Context) {
        val mode = when (themeMode(context)) {
            THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }
}
