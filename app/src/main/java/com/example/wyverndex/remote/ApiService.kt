package com.example.wyverndex.remote

import com.example.wyverndex.model.*
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Autentikasi
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<BasicResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<BasicResponse>

    // Seri Game (CRUDS)
    @GET("series")
    suspend fun getSeries(@Query("search") search: String? = null): Response<List<GameSeriesDto>>

    @POST("series")
    suspend fun createSeries(@Body request: GameSeriesRequest): Response<GameSeriesDto>

    @PUT("series/{id}")
    suspend fun updateSeries(@Path("id") id: Int, @Body request: GameSeriesRequest): Response<GameSeriesDto>

    @DELETE("series/{id}")
    suspend fun deleteSeries(@Path("id") id: Int): Response<BasicResponse>

    // Monster (CRUDS)
    @GET("monsters")
    suspend fun getMonsters(
        @Query("search") search: String? = null,
        @Query("series_id") seriesId: Int? = null
    ): Response<List<MonsterDto>>

    @GET("monsters/{id}")
    suspend fun getMonsterDetail(@Path("id") id: Int): Response<MonsterDto>

    @POST("monsters")
    suspend fun createMonster(@Body request: MonsterRequest): Response<MonsterDto>

    @PUT("monsters/{id}")
    suspend fun updateMonster(@Path("id") id: Int, @Body request: MonsterRequest): Response<MonsterDto>

    @DELETE("monsters/{id}")
    suspend fun deleteMonster(@Path("id") id: Int): Response<BasicResponse>

    // Hunt Loadouts (CRUDS)
    @GET("loadouts")
    suspend fun getLoadouts(@Query("search") search: String? = null): Response<List<HuntLoadoutDto>>

    @POST("loadouts")
    suspend fun createLoadout(@Body request: HuntLoadoutRequest): Response<HuntLoadoutDto>

    @PUT("loadouts/{id}")
    suspend fun updateLoadout(@Path("id") id: Int, @Body request: HuntLoadoutRequest): Response<HuntLoadoutDto>

    @DELETE("loadouts/{id}")
    suspend fun deleteLoadout(@Path("id") id: Int): Response<BasicResponse>

    // Hunt Logs (CRUDS)
    @GET("hunt-logs")
    suspend fun getHuntLogs(@Query("search") search: String? = null): Response<List<HuntLogDto>>

    @POST("hunt-logs")
    suspend fun createHuntLog(@Body request: HuntLogRequest): Response<HuntLogDto>

    @PUT("hunt-logs/{id}")
    suspend fun updateHuntLog(@Path("id") id: Int, @Body request: HuntLogRequest): Response<HuntLogDto>

    @DELETE("hunt-logs/{id}")
    suspend fun deleteHuntLog(@Path("id") id: Int): Response<BasicResponse>

    // Users & Profile (CRUDS)
    @GET("users/profile")
    suspend fun getProfile(): Response<UserDto>

    @PUT("users/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserDto>

    @GET("users")
    suspend fun getUsers(@Query("search") search: String? = null): Response<List<UserDto>>

    @POST("users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<UserDto>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body request: UpdateUserRequest): Response<UserDto>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<BasicResponse>
}
