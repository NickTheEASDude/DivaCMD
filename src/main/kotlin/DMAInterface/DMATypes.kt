package com.robert.DMAInterface

import kotlinx.serialization.Contextual
import java.time.OffsetDateTime
import kotlinx.serialization.Serializable

@Serializable
data class PvSearch (
    val pvs: List<Pv>,
    val ncSongs: Map<Int, NcSong>,
    val posts: Map<Int, Post>
)

@Serializable
data class Pv (
    val uid: String,
    val post: Int?,
    val id: Int,
    val name: String,
    val nameEn: String,
    val songInfo: SongInfo?
)

@Serializable
data class SongInfo (
    val music: String?,
    val illustrator: String?,
    val lyrics: String?,
    val arranger: String?,
    val pvEditor: String?,
    val guitarPlayer: String?,
    val exInfo: List<ExInfo>?
)

@Serializable
data class ExInfo (
    val key: String,
    val `val`: String
)

@Serializable
data class NcSong (
    val ui: String,
    val post: Int,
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
data class Post (
    val id: Int,
    val name: String,
    val text: String,
    val images: List<String>,
    val files: List<String>,
    @Contextual
    val time: OffsetDateTime,
    val postType: PostType,
    val downloadCount: Int,
    val likeCount: Int,
    val authors: List<User>,
    val dependencies: List<Post>?,
    val dependencyDescriptions: Map<Int, String>?,
    // I don't think I have to model Comments since it's "ignored" from the schema
    val fileNames: List<String>,
    val fileSizes: List<Int>,
    // Since we're literally getting this from the API, there's no reason this should ever be true
    val private: Boolean,
    val explicit: Boolean,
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
data class User (
    val id: Int,
    val name: String,
    val avatar: String,
    val displayName: String
)
