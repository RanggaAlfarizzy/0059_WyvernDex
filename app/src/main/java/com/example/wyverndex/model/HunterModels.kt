package com.example.wyverndex.data.model

data class HuntLoadoutDto(
    val id: Int,
    val user_id: Int,
    val monster_id: Int,
    val monster_name: String? = null,
    val loadout_name: String,
    val recommended_weapon: String,
    val item_pouch_list: String,
    val canteen_food_buff: String,
    val updated_at: String? = null
)

data class HuntLoadoutRequest(
    val monster_id: Int,
    val loadout_name: String,
    val recommended_weapon: String,
    val item_pouch_list: String,
    val canteen_food_buff: String
)

data class HuntLogDto(
    val id: Int,
    val user_id: Int,
    val username: String? = null,
    val monster_id: Int,
    val monster_name: String? = null,
    val weapon_used: String,
    val clear_time: String, // Format MM:SS
    val hunt_status: String, // "SLAYED" atau "CAPTURED"
    val strategy_notes: String? = null,
    val local_proof_image_path: String? = null,
    val hunted_at: String? = null
)

data class HuntLogRequest(
    val monster_id: Int,
    val weapon_used: String,
    val clear_time: String,
    val hunt_status: String,
    val strategy_notes: String? = null,
    val local_proof_image_path: String? = null
)