package com.example.wyverndex.model

data class BasicResponse(
    val message: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val favorite_weapon: String
)

data class RefreshTokenRequest(
    val refresh_token: String
)

data class AuthResponse(
    val message: String? = null,
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

data class UserDto(
    val id: Int,
    val username: String,
    val email: String,
    val role: String, // "ADMIN" atau "HUNTER"
    val favorite_weapon: String? = "Great Sword",
    val created_at: String? = null
)

data class UpdateProfileRequest(
    val username: String,
    val favorite_weapon: String
)

data class CreateUserRequest(
    val username: String,
    val email: String,
    val password: String,
    val role: String,
    val favorite_weapon: String? = "Great Sword"
)

data class UpdateUserRequest(
    val username: String,
    val role: String,
    val favorite_weapon: String
)
