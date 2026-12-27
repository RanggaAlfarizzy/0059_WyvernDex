package com.example.wyverndex.repository

import com.example.wyverndex.model.*
import com.example.wyverndex.remote.ApiService
import retrofit2.Response

class WyvernDexRepository(private val apiService: ApiService) {

    // --- Auth ---
    suspend fun register(request: RegisterRequest): Result<BasicResponse> = safeApiCall {
        apiService.register(request)
    }

    suspend fun login(request: LoginRequest): Result<AuthResponse> = safeApiCall {
        apiService.login(request)
    }

    suspend fun logout(): Result<BasicResponse> = safeApiCall {
        apiService.logout()
    }

    // --- Series ---
    suspend fun getSeries(search: String? = null): Result<List<GameSeriesDto>> = safeApiCall {
        apiService.getSeries(search)
    }

    suspend fun createSeries(request: GameSeriesRequest): Result<GameSeriesDto> = safeApiCall {
        apiService.createSeries(request)
    }

    suspend fun updateSeries(id: Int, request: GameSeriesRequest): Result<GameSeriesDto> = safeApiCall {
        apiService.updateSeries(id, request)
    }

    suspend fun deleteSeries(id: Int): Result<BasicResponse> = safeApiCall {
        apiService.deleteSeries(id)
    }

    // --- Monsters ---
    suspend fun getMonsters(search: String? = null, seriesId: Int? = null): Result<List<MonsterDto>> = safeApiCall {
        apiService.getMonsters(search, seriesId)
    }

    suspend fun getMonsterDetail(id: Int): Result<MonsterDto> = safeApiCall {
        apiService.getMonsterDetail(id)
    }

    suspend fun createMonster(request: MonsterRequest): Result<MonsterDto> = safeApiCall {
        apiService.createMonster(request)
    }

    suspend fun updateMonster(id: Int, request: MonsterRequest): Result<MonsterDto> = safeApiCall {
        apiService.updateMonster(id, request)
    }

    suspend fun deleteMonster(id: Int): Result<BasicResponse> = safeApiCall {
        apiService.deleteMonster(id)
    }

    // --- Hunt Loadouts ---
    suspend fun getLoadouts(search: String? = null): Result<List<HuntLoadoutDto>> = safeApiCall {
        apiService.getLoadouts(search)
    }

    suspend fun createLoadout(request: HuntLoadoutRequest): Result<HuntLoadoutDto> = safeApiCall {
        apiService.createLoadout(request)
    }

    suspend fun updateLoadout(id: Int, request: HuntLoadoutRequest): Result<HuntLoadoutDto> = safeApiCall {
        apiService.updateLoadout(id, request)
    }

    suspend fun deleteLoadout(id: Int): Result<BasicResponse> = safeApiCall {
        apiService.deleteLoadout(id)
    }

    // --- Hunt Logs ---
    suspend fun getHuntLogs(search: String? = null): Result<List<HuntLogDto>> = safeApiCall {
        apiService.getHuntLogs(search)
    }

    suspend fun createHuntLog(request: HuntLogRequest): Result<HuntLogDto> = safeApiCall {
        apiService.createHuntLog(request)
    }

    suspend fun updateHuntLog(id: Int, request: HuntLogRequest): Result<HuntLogDto> = safeApiCall {
        apiService.updateHuntLog(id, request)
    }

    suspend fun deleteHuntLog(id: Int): Result<BasicResponse> = safeApiCall {
        apiService.deleteHuntLog(id)
    }

    // --- Users & Profile ---
    suspend fun getProfile(): Result<UserDto> = safeApiCall {
        apiService.getProfile()
    }

    suspend fun updateProfile(request: UpdateProfileRequest): Result<UserDto> = safeApiCall {
        apiService.updateProfile(request)
    }

    suspend fun getUsers(search: String? = null): Result<List<UserDto>> = safeApiCall {
        apiService.getUsers(search)
    }

    suspend fun createUser(request: CreateUserRequest): Result<UserDto> = safeApiCall {
        apiService.createUser(request)
    }

    suspend fun updateUser(id: Int, request: UpdateUserRequest): Result<UserDto> = safeApiCall {
        apiService.updateUser(id, request)
    }

    suspend fun deleteUser(id: Int): Result<BasicResponse> = safeApiCall {
        apiService.deleteUser(id)
    }

    private suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    @Suppress("UNCHECKED_CAST")
                    val fallback = BasicResponse(message = response.message().ifBlank { "Success" }) as? T
                    if (fallback != null) {
                        Result.success(fallback)
                    } else {
                        Result.failure(Exception("Response body is null"))
                    }
                }
            } else {
                val errorMsg = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                    ?: response.message().takeIf { it.isNotBlank() }
                    ?: "Error code: ${response.code()}"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Network connection failed"))
        }
    }
}
