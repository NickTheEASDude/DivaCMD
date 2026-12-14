package com.robert.FileParser

import java.time.LocalDate

data class SongDb(
    val songs: Map<Int, Song> = emptyMap(),
)

data class Song(
    val id: Int,
    val name: Localized = Localized(),           // song_name, song_name_en
    val nameReading: String? = null,
    val info: SongInfo = SongInfo(),             // songinfo.*
    val infoEn: SongInfo = SongInfo(),           // songinfo_en.*
    val bpm: Int? = null,
    val date: LocalDate? = null,                 // yyyyMMdd
    val songFile: String? = null,
    val movie: Movie = Movie(),
    val preview: Preview? = null,                // sabi.*
    val difficulties: Difficulties = Difficulties(),
    val performers: List<Performer> = emptyList(),
    val alternateSongs: List<AlternateSong> = emptyList(), // another_song.N.*
    val lyrics: Map<Int, String> = emptyMap(),   // lyric.NNN
    val lyricsEn: Map<Int, String> = emptyMap(), // lyric_en.NNN
    val sounds: Sounds = Sounds(),
    val hiddenTiming: Double? = null,
    val suddenTiming: Double? = null,
    val highSpeedRate: Double? = null,
    /** Keys you don't model (e.g. motion.01), stored without the "pv_N." prefix. */
    val extra: Map<String, String> = emptyMap(),
)

data class Localized(
    val ja: String? = null,
    val en: String? = null,
)

data class SongInfo(
    val music: String? = null,
    val lyrics: String? = null,
    val arranger: String? = null,
    val illustrator: String? = null,
    val pvEditor: String? = null,
)

data class Movie(
    val file: String? = null,     // movie_file_name (.usm or .mp4)
    val surface: String? = null,  // movie_surface
    val pvType: String? = null,   // movie_pv_type
)

data class Preview(
    val startSeconds: Double,
    val playSeconds: Double,
)

enum class Difficulty { EASY, NORMAL, HARD, EXTREME }

data class Difficulties(
    /** EXTREME can hold two charts: the normal one and the extra one. */
    val charts: Map<Difficulty, List<Chart>> = emptyMap(),
    val original: Boolean = false, // difficulty.attribute.original
    val slide: Boolean = false,    // difficulty.attribute.slide
)

data class Chart(
    val index: Int,
    val edition: Int = 0,
    val level: Level? = null,
    val levelSortIndex: Int? = null,
    val scriptFile: String? = null,
    val scriptFormat: Int? = null,   // hex in the file, e.g. 0x15122517
    val version: Int? = null,        // missing on some charts
    val extra: Boolean = false,      // attribute.extra
    val original: Boolean? = null,   // attribute.original
    val slide: Boolean? = null,      // attribute.slide
)

data class Level(val stars: Int, val half: Boolean) {
    override fun toString() = if (half) "$stars.5" else "$stars"

    companion object {
        private val pattern = Regex("""PV_LV_(\d{2})_([05])""")

        fun parse(raw: String): Level? = pattern.matchEntire(raw)?.let {
            val (stars, half) = it.destructured
            Level(stars.toInt(), half == "5")
        }
    }
}

data class Performer(
    val chara: String,           // MIK, RIN, LEN, LUK, TET...
    val type: String? = null,    // VOCAL
    val pvCostume: Int? = null,
)

data class AlternateSong(
    val index: Int,
    val name: Localized = Localized(),
    val vocalName: Localized = Localized(), // vocal_disp_name(_en)
    val songFile: String? = null,           // null means use Song.songFile
)

data class Sounds(
    val se: String? = null,
    val slide: String? = null,
    val sliderTouch: String? = null,
    val chainSlideFirst: String? = null,
    val chainSlideSub: String? = null,
    val chainSlideSuccess: String? = null,
    val chainSlideFailure: String? = null,
    val pvBranchSuccess: String? = null,    // pvbranch_success_se_name
)