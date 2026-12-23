package com.example.wyverndex.data.model

data class GameSeriesDto(
    val id: Int,
    val title: String,
    val release_year: Int,
    val description: String? = null
)

data class GameSeriesRequest(
    val title: String,
    val release_year: Int,
    val description: String? = null
)

data class MonsterDto(
    val id: Int,
    val series_id: Int,
    val series_title: String? = null,
    val name: String,
    val species_type: String,
    val element_weakness: String,
    val ailment_weakness: String,
    val habitat: String,
    val danger_level: Int,
    val image_url: String? = null
)

data class MonsterRequest(
    val series_id: Int,
    val name: String,
    val species_type: String,
    val element_weakness: String,
    val ailment_weakness: String,
    val habitat: String,
    val danger_level: Int,
    val image_url: String? = null
)