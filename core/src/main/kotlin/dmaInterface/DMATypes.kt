package com.robert.dmaInterface

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@Serializable
@ExperimentalSerializationApi
data class PvSearch (
    val pvs: List<Pv>,
    @JsonNames("nc_songs") val ncSongs: Map<Int, NcSong>,
    val posts: Map<Int, Post>
)

@Serializable
@ExperimentalSerializationApi
data class Pv (
    val uid: String,
    val post: Int?,
    val id: Int,
    val name: String,
    @JsonNames("name_en")
    val nameEn: String,
    @JsonNames("song_info")
    val songInfo: SongInfo?,
    @JsonNames("song_info_en")
    val songInfoEn: SongInfo?,
    val levels: List<Level?>
)

@Serializable
@ExperimentalSerializationApi
data class SongInfo (
    val music: String?,
    val illustrator: String?,
    val lyrics: String?,
    val arranger: String?,
    @JsonNames("pv_editor")
    val pvEditor: String?,
    @JsonNames("guitar_player")
    val guitarPlayer: String?,
    val manipulator: String?,
    @JsonNames("ex_info")
    val exInfo: List<ExInfo>?
)

@Serializable
data class ExInfo (
    val key: String,
    val `val`: String
)

@Serializable
@ExperimentalSerializationApi
data class NcSong (
    val ui: String,
    val post: Int,
    @JsonNames("pv_id")
    val pvId: Int,
    val difficulties: List<MeilisearchNcDifficulty>
)

@Serializable
data class MeilisearchNcDifficulty (
    val arcade: MeilisearchNcChart?,
    val console: MeilisearchNcChart?,
    val mixed: MeilisearchNcChart?
)

@Serializable
data class MeilisearchNcChart (
    val level: Level?
)

@Serializable
enum class Level {
    PV_LV_00_0,
    PV_LV_00_5,
    PV_LV_01_0,
    PV_LV_01_5,
    PV_LV_02_0,
    PV_LV_02_5,
    PV_LV_03_0,
    PV_LV_03_5,
    PV_LV_04_0,
    PV_LV_04_5,
    PV_LV_05_0,
    PV_LV_05_5,
    PV_LV_06_0,
    PV_LV_06_5,
    PV_LV_07_0,
    PV_LV_07_5,
    PV_LV_08_0,
    PV_LV_08_5,
    PV_LV_09_0,
    PV_LV_09_5,
    PV_LV_10_0;

    override fun toString(): String = when (this) {
        PV_LV_00_0 -> "0"
        PV_LV_00_5 -> "0.5"
        PV_LV_01_0 -> "1"
        PV_LV_01_5 -> "1.5"
        PV_LV_02_0 -> "2"
        PV_LV_02_5 -> "2.5"
        PV_LV_03_0 -> "3"
        PV_LV_03_5 -> "3.5"
        PV_LV_04_0 -> "4"
        PV_LV_04_5 -> "4.5"
        PV_LV_05_0 -> "5"
        PV_LV_05_5 -> "5.5"
        PV_LV_06_0 -> "6"
        PV_LV_06_5 -> "6.5"
        PV_LV_07_0 -> "7"
        PV_LV_07_5 -> "7.5"
        PV_LV_08_0 -> "8"
        PV_LV_08_5 -> "8.5"
        PV_LV_09_0 -> "9"
        PV_LV_09_5 -> "9.5"
        PV_LV_10_0 -> "10"
    }
}

@Serializable
@ExperimentalSerializationApi
data class Post (
    val id: Int,
    val name: String,
    val text: String,
    val images: List<String>,
    val files: List<String>,
    val time: String?,
    @JsonNames("post_type")
    val postType: PostType,
    @JsonNames("download_count")
    val downloadCount: Int,
    @JsonNames("like_count")
    val likeCount: Int,
    val authors: List<User>,
    val dependencies: List<Post>?,
    @JsonNames("dependency_descriptions")
    val dependencyDescriptions: Map<Int, String>?,
    // I don't think I have to model Comments since it's "ignored" from the schema
    @JsonNames("file_names")
    val fileNames: List<String>,
    @JsonNames("file_sizes")
    val fileSizes: List<Long>,
    // Since we're literally getting this from the API, there's no reason this should ever be true
    val private: Boolean,
    val explicit: Boolean,
    @JsonNames("explicit_reason")
    val explicitReason: String?
)

@Serializable
enum class PostType {
    Plugin,
    Module,
    Song,
    Cover,
    Ui,
    Other
}

@Serializable
@ExperimentalSerializationApi
data class User (
    val id: Long,
    val name: String,
    val avatar: String,
    @JsonNames("display_name")
    val displayName: String
)
