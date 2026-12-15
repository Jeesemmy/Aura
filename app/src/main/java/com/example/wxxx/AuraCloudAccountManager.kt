package com.example.wxxx

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicInteger

data class AuraCloudSessionState(
    val accessToken: String = "",
    val refreshToken: String = "",
    val userId: String = "",
    val email: String = "",
    val lastSyncAt: String = "",
    val cloudAvatarUrl: String = ""
) {
    val isLoggedIn: Boolean
        get() = accessToken.isNotBlank() && userId.isNotBlank()
}

data class AuraCloudProfile(
    val id: String,
    val nickname: String?,
    val avatarUrl: String?,
    val medals: Map<String, String>,
    val equippedMedals: List<String> = emptyList(),
    val updatedAt: String?
)

/**
 * ☁️ [Aura 云端账号与 Supabase 同步管理中心]
 * - 通过 [sessionLock] 串行化本地会话读写，并以 [sessionEpoch] 隔离登出/切号时的在途请求延迟回写；
 * - 不在本地持久化或回显用户明文密码，加载历史数据时自动清除残留的 `saved_password` 键；
 * - 支持 401 鉴权失败自动串行刷新 `refresh_token`，若刷新凭证已失效则清理过期会话引导重新登录；
 * - 账号注销按「清理云端头像 -> 调用 `delete_own_account` RPC -> 清理本地会话」顺序执行，确保云端成功后才落盘清理本地状态。
 */
object AuraCloudAccountManager {
    private const val PREFS_NAME = "aura_cloud_account_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_EMAIL = "email"
    private const val KEY_LAST_SYNC_AT = "last_sync_at"
    private const val KEY_CLOUD_AVATAR_URL = "cloud_avatar_url"
    private const val LEGACY_KEY_SAVED_PASSWORD = "saved_password"

    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 15_000

    private val refreshMutex = Mutex()
    /** 串行化会话读写与登出清理，防止并发 read-modify-write 覆盖更新 */
    private val sessionLock = Any()
    /** 会话代际号：每次登录建连或 signOut 时递增，在途请求写回前须校验代际一致性 */
    private val sessionEpoch = AtomicInteger(0)
    private val _sessionState = MutableStateFlow(AuraCloudSessionState())
    @Volatile
    private var isInitialized = false

    fun sessionFlow(context: Context): StateFlow<AuraCloudSessionState> {
        ensureInitialized(context)
        return _sessionState.asStateFlow()
    }

    fun currentSession(context: Context): AuraCloudSessionState {
        ensureInitialized(context)
        return _sessionState.value
    }

    private fun ensureInitialized(context: Context) {
        if (isInitialized) return
        synchronized(sessionLock) {
            if (isInitialized) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (prefs.contains(LEGACY_KEY_SAVED_PASSWORD)) {
                prefs.edit().remove(LEGACY_KEY_SAVED_PASSWORD).apply()
            }
            _sessionState.value = AuraCloudSessionState(
                accessToken = prefs.getString(KEY_ACCESS_TOKEN, "") ?: "",
                refreshToken = prefs.getString(KEY_REFRESH_TOKEN, "") ?: "",
                userId = prefs.getString(KEY_USER_ID, "") ?: "",
                email = prefs.getString(KEY_EMAIL, "") ?: "",
                lastSyncAt = prefs.getString(KEY_LAST_SYNC_AT, "") ?: "",
                cloudAvatarUrl = prefs.getString(KEY_CLOUD_AVATAR_URL, "") ?: ""
            )
            isInitialized = true
        }
    }

    private fun saveSessionLocked(context: Context, state: AuraCloudSessionState) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, state.accessToken)
            .putString(KEY_REFRESH_TOKEN, state.refreshToken)
            .putString(KEY_USER_ID, state.userId)
            .putString(KEY_EMAIL, state.email)
            .putString(KEY_LAST_SYNC_AT, state.lastSyncAt)
            .putString(KEY_CLOUD_AVATAR_URL, state.cloudAvatarUrl)
            .remove(LEGACY_KEY_SAVED_PASSWORD)
            .apply()
        _sessionState.value = state
        isInitialized = true
    }

    /** 原子建立新登录会话并递增代际号，隔离旧会话在途请求的延迟回写 */
    private fun establishSession(context: Context, state: AuraCloudSessionState) {
        synchronized(sessionLock) {
            sessionEpoch.incrementAndGet()
            saveSessionLocked(context, state)
        }
    }

    /** 在 sessionLock 内执行会话字段更新；若代际已变更（如已登出/切换账号）则丢弃回写 */
    private inline fun updateSessionIfEpoch(
        context: Context,
        expectedEpoch: Int,
        transform: (AuraCloudSessionState) -> AuraCloudSessionState
    ): Boolean {
        synchronized(sessionLock) {
            if (sessionEpoch.get() != expectedEpoch) return false
            ensureInitialized(context)
            val current = _sessionState.value
            if (!current.isLoggedIn) return false
            saveSessionLocked(context, transform(current))
            return true
        }
    }

    /** 若代际未变更，清理已彻底过期失效的本地登录凭证，避免陷入假登录 401 死循环 */
    private fun clearExpiredSessionIfEpoch(context: Context, expectedEpoch: Int) {
        synchronized(sessionLock) {
            if (sessionEpoch.get() != expectedEpoch) return
            sessionEpoch.incrementAndGet()
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
            _sessionState.value = AuraCloudSessionState()
            isInitialized = true
        }
    }

    fun signOut(context: Context) {
        synchronized(sessionLock) {
            sessionEpoch.incrementAndGet()
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
            _sessionState.value = AuraCloudSessionState()
            isInitialized = true
        }
    }

    suspend fun signUp(
        context: Context,
        email: String,
        password: String
    ): Result<AuraCloudSessionState?> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        if (baseUrl.isEmpty() || anonKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("云端服务未配置，请检查 Supabase 凭证"))
        }
        val cleanEmail = email.trim()
        val body = JSONObject().apply {
            put("email", cleanEmail)
            put("password", password)
        }.toString()

        try {
            val response = executeRequest(
                urlStr = "$baseUrl/auth/v1/signup",
                method = "POST",
                anonKey = anonKey,
                bearerToken = null,
                jsonBody = body
            )
            if (response.code in 200..299) {
                val json = JSONObject(response.body)
                val userObj = json.optJSONObject("user")
                val identities = json.optJSONArray("identities") ?: userObj?.optJSONArray("identities")
                if (identities != null && identities.length() == 0) {
                    return@withContext Result.failure(IllegalStateException("该邮箱已注册，请返回登录页登录"))
                }
                val accessToken = json.optString("access_token", "").trim()
                val refreshToken = json.optString("refresh_token", "").trim()
                val userId = userObj?.optString("id", "")?.trim().orEmpty()
                val resolvedEmail = userObj?.optString("email", cleanEmail)?.trim().orEmpty().ifEmpty { cleanEmail }

                if (accessToken.isNotEmpty() && userId.isNotEmpty()) {
                    val existingSync = currentSession(context).lastSyncAt
                    val newState = AuraCloudSessionState(
                        accessToken = accessToken,
                        refreshToken = refreshToken,
                        userId = userId,
                        email = resolvedEmail,
                        lastSyncAt = existingSync
                    )
                    establishSession(context, newState)
                    Result.success(newState)
                } else {
                    Result.success(null)
                }
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(response.code, response.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun verifySignUpOtp(
        context: Context,
        email: String,
        token: String,
        password: String = ""
    ): Result<AuraCloudSessionState> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        if (baseUrl.isEmpty() || anonKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("云端服务未配置，请检查 Supabase 凭证"))
        }
        val cleanEmail = email.trim()
        val cleanToken = token.trim()
        val body = JSONObject().apply {
            put("type", "signup")
            put("email", cleanEmail)
            put("token", cleanToken)
        }.toString()

        try {
            val response = executeRequest(
                urlStr = "$baseUrl/auth/v1/verify",
                method = "POST",
                anonKey = anonKey,
                bearerToken = null,
                jsonBody = body
            )
            if (response.code in 200..299) {
                val json = JSONObject(response.body)
                val accessToken = json.optString("access_token", "").trim()
                val refreshToken = json.optString("refresh_token", "").trim()
                val userObj = json.optJSONObject("user")
                val userId = userObj?.optString("id", "")?.trim().orEmpty()
                val resolvedEmail = userObj?.optString("email", cleanEmail)?.trim().orEmpty().ifEmpty { cleanEmail }

                if (accessToken.isNotEmpty() && userId.isNotEmpty()) {
                    val existingSync = currentSession(context).lastSyncAt
                    val newState = AuraCloudSessionState(
                        accessToken = accessToken,
                        refreshToken = refreshToken,
                        userId = userId,
                        email = resolvedEmail,
                        lastSyncAt = existingSync
                    )
                    establishSession(context, newState)
                    Result.success(newState)
                } else {
                    Result.failure(IllegalStateException("验证失败，未能获取登录凭证"))
                }
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(response.code, response.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun resendSignUpOtp(
        email: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        if (baseUrl.isEmpty() || anonKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("云端服务未配置，请检查 Supabase 凭证"))
        }
        val cleanEmail = email.trim()
        val body = JSONObject().apply {
            put("type", "signup")
            put("email", cleanEmail)
        }.toString()

        try {
            val response = executeRequest(
                urlStr = "$baseUrl/auth/v1/resend",
                method = "POST",
                anonKey = anonKey,
                bearerToken = null,
                jsonBody = body
            )
            if (response.code in 200..299) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(response.code, response.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun sendPasswordResetOtp(
        email: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        if (baseUrl.isEmpty() || anonKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("云端服务未配置，请检查 Supabase 凭证"))
        }
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("请输入有效的邮箱地址"))
        }
        val body = JSONObject().apply {
            put("email", cleanEmail)
        }.toString()

        try {
            val response = executeRequest(
                urlStr = "$baseUrl/auth/v1/recover",
                method = "POST",
                anonKey = anonKey,
                bearerToken = null,
                jsonBody = body
            )
            if (response.code in 200..299) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(response.code, response.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun verifyRecoveryOtpAndResetPassword(
        context: Context,
        email: String,
        token: String,
        newPassword: String
    ): Result<AuraCloudSessionState> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        if (baseUrl.isEmpty() || anonKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("云端服务未配置，请检查 Supabase 凭证"))
        }
        val cleanEmail = email.trim()
        val cleanToken = token.trim()
        val verifyBody = JSONObject().apply {
            put("type", "recovery")
            put("email", cleanEmail)
            put("token", cleanToken)
        }.toString()

        try {
            val verifyResponse = executeRequest(
                urlStr = "$baseUrl/auth/v1/verify",
                method = "POST",
                anonKey = anonKey,
                bearerToken = null,
                jsonBody = verifyBody
            )
            if (verifyResponse.code !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException(mapSupabaseError(verifyResponse.code, verifyResponse.body))
                )
            }
            val verifyJson = JSONObject(verifyResponse.body)
            val accessToken = verifyJson.optString("access_token", "").trim()
            val refreshToken = verifyJson.optString("refresh_token", "").trim()
            val userObj = verifyJson.optJSONObject("user")
            val userId = userObj?.optString("id", "")?.trim().orEmpty()
            val resolvedEmail = userObj?.optString("email", cleanEmail)?.trim().orEmpty().ifEmpty { cleanEmail }

            if (accessToken.isEmpty() || userId.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("验证失败，未能获取重置凭证"))
            }

            val updateBody = JSONObject().apply {
                put("password", newPassword)
            }.toString()
            val updateResponse = executeRequest(
                urlStr = "$baseUrl/auth/v1/user",
                method = "PUT",
                anonKey = anonKey,
                bearerToken = accessToken,
                jsonBody = updateBody
            )
            if (updateResponse.code !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException(mapSupabaseError(updateResponse.code, updateResponse.body))
                )
            }

            val existingSync = currentSession(context).lastSyncAt
            val newState = AuraCloudSessionState(
                accessToken = accessToken,
                refreshToken = refreshToken,
                userId = userId,
                email = resolvedEmail,
                lastSyncAt = existingSync
            )
            establishSession(context, newState)
            Result.success(newState)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun updatePassword(
        context: Context,
        newPassword: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        if (baseUrl.isEmpty() || anonKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("云端服务未配置，请检查 Supabase 凭证"))
        }
        var session = currentSession(context)
        val requestEpoch = sessionEpoch.get()
        if (!session.isLoggedIn || session.accessToken.isBlank()) {
            return@withContext Result.failure(IllegalStateException("请先登录云端账号"))
        }
        if (newPassword.length < 6) {
            return@withContext Result.failure(IllegalStateException("密码长度至少需要 6 位"))
        }

        val urlStr = "$baseUrl/auth/v1/user"
        val body = JSONObject().apply {
            put("password", newPassword)
        }.toString()

        try {
            var response = executeRequest(
                urlStr = urlStr,
                method = "PUT",
                anonKey = anonKey,
                bearerToken = session.accessToken,
                jsonBody = body
            )
            if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED && refreshSessionIfNeeded(context)) {
                session = currentSession(context)
                response = executeRequest(
                    urlStr = urlStr,
                    method = "PUT",
                    anonKey = anonKey,
                    bearerToken = session.accessToken,
                    jsonBody = body
                )
            }
            if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                clearExpiredSessionIfEpoch(context, requestEpoch)
            }
            if (response.code in 200..299) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(response.code, response.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun deleteAccount(context: Context): Result<Unit> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        if (baseUrl.isEmpty() || anonKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("云端服务未配置，请检查 Supabase 凭证"))
        }
        var session = currentSession(context)
        val requestEpoch = sessionEpoch.get()
        if (!session.isLoggedIn || session.accessToken.isBlank() || session.userId.isBlank()) {
            return@withContext Result.failure(IllegalStateException("请先登录云端账号"))
        }

        val avatarDeleteUrl = "$baseUrl/storage/v1/object/avatars/${session.userId}/avatar.jpg"
        val rpcDeleteUrl = "$baseUrl/rest/v1/rpc/delete_own_account"

        try {
            var avatarResp = executeRequest(
                urlStr = avatarDeleteUrl,
                method = "DELETE",
                anonKey = anonKey,
                bearerToken = session.accessToken,
                jsonBody = null
            )
            if (avatarResp.code == HttpURLConnection.HTTP_UNAUTHORIZED && refreshSessionIfNeeded(context)) {
                session = currentSession(context)
                avatarResp = executeRequest(
                    urlStr = avatarDeleteUrl,
                    method = "DELETE",
                    anonKey = anonKey,
                    bearerToken = session.accessToken,
                    jsonBody = null
                )
            }
            if (avatarResp.code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                clearExpiredSessionIfEpoch(context, requestEpoch)
                return@withContext Result.failure(IllegalStateException(mapSupabaseError(avatarResp.code, avatarResp.body)))
            }
            // 云端可能尚未上传过自定义头像，400/404 视为无残留对象可删并继续执行账号注销 RPC
            if (avatarResp.code !in 200..299 &&
                avatarResp.code != HttpURLConnection.HTTP_NOT_FOUND &&
                avatarResp.code != HttpURLConnection.HTTP_BAD_REQUEST
            ) {
                return@withContext Result.failure(
                    IllegalStateException(mapSupabaseError(avatarResp.code, avatarResp.body))
                )
            }

            var rpcResp = executeRequest(
                urlStr = rpcDeleteUrl,
                method = "POST",
                anonKey = anonKey,
                bearerToken = session.accessToken,
                jsonBody = "{}"
            )
            if (rpcResp.code == HttpURLConnection.HTTP_UNAUTHORIZED && refreshSessionIfNeeded(context)) {
                session = currentSession(context)
                rpcResp = executeRequest(
                    urlStr = rpcDeleteUrl,
                    method = "POST",
                    anonKey = anonKey,
                    bearerToken = session.accessToken,
                    jsonBody = "{}"
                )
            }
            if (rpcResp.code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                clearExpiredSessionIfEpoch(context, requestEpoch)
            }
            if (rpcResp.code in 200..299) {
                signOut(context)
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(rpcResp.code, rpcResp.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun signIn(
        context: Context,
        email: String,
        password: String
    ): Result<AuraCloudSessionState> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        if (baseUrl.isEmpty() || anonKey.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("云端服务未配置，请检查 Supabase 凭证"))
        }
        val cleanEmail = email.trim()
        val body = JSONObject().apply {
            put("email", cleanEmail)
            put("password", password)
        }.toString()

        try {
            val response = executeRequest(
                urlStr = "$baseUrl/auth/v1/token?grant_type=password",
                method = "POST",
                anonKey = anonKey,
                bearerToken = null,
                jsonBody = body
            )
            if (response.code in 200..299) {
                val json = JSONObject(response.body)
                val accessToken = json.optString("access_token", "").trim()
                val refreshToken = json.optString("refresh_token", "").trim()
                val userObj = json.optJSONObject("user")
                val userId = userObj?.optString("id", "")?.trim().orEmpty()
                val resolvedEmail = userObj?.optString("email", cleanEmail)?.trim().orEmpty().ifEmpty { cleanEmail }

                if (accessToken.isNotEmpty() && userId.isNotEmpty()) {
                    val existingSync = currentSession(context).lastSyncAt
                    val newState = AuraCloudSessionState(
                        accessToken = accessToken,
                        refreshToken = refreshToken,
                        userId = userId,
                        email = resolvedEmail,
                        lastSyncAt = existingSync
                    )
                    establishSession(context, newState)
                    Result.success(newState)
                } else {
                    Result.failure(IllegalStateException("登录响应异常，请稍后重试"))
                }
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(response.code, response.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun refreshSessionIfNeeded(context: Context): Boolean = refreshMutex.withLock {
        withContext(Dispatchers.IO) {
            val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
            val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
            val session = currentSession(context)
            val refreshEpoch = sessionEpoch.get()
            if (baseUrl.isEmpty() || anonKey.isEmpty() || !session.isLoggedIn) {
                return@withContext false
            }
            if (session.refreshToken.isBlank()) {
                clearExpiredSessionIfEpoch(context, refreshEpoch)
                return@withContext false
            }

            val body = JSONObject().apply {
                put("refresh_token", session.refreshToken)
            }.toString()

            try {
                val response = executeRequest(
                    urlStr = "$baseUrl/auth/v1/token?grant_type=refresh_token",
                    method = "POST",
                    anonKey = anonKey,
                    bearerToken = null,
                    jsonBody = body
                )
                if (response.code in 200..299) {
                    val json = JSONObject(response.body)
                    val newAccess = json.optString("access_token", "").trim()
                    val newRefresh = json.optString("refresh_token", "").trim().ifEmpty { session.refreshToken }
                    val userObj = json.optJSONObject("user")
                    val newUserId = userObj?.optString("id", "")?.trim().orEmpty().ifEmpty { session.userId }
                    val newEmail = userObj?.optString("email", "")?.trim().orEmpty().ifEmpty { session.email }
                    if (newAccess.isNotEmpty() && newUserId.isNotEmpty()) {
                        return@withContext updateSessionIfEpoch(context, refreshEpoch) { current ->
                            current.copy(
                                accessToken = newAccess,
                                refreshToken = newRefresh,
                                userId = newUserId,
                                email = newEmail
                            )
                        }
                    }
                } else if (response.code == HttpURLConnection.HTTP_BAD_REQUEST ||
                    response.code == HttpURLConnection.HTTP_UNAUTHORIZED ||
                    response.code == HttpURLConnection.HTTP_FORBIDDEN
                ) {
                    // 仅当刷新令牌明确被服务端吊销或过期时才清空会话；临时断网或 5xx 保留本地态
                    clearExpiredSessionIfEpoch(context, refreshEpoch)
                }
                false
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                false
            }
        }
    }

    /**
     * 拉取并解析云端档案（包含 nickname、avatar_url 及 medals / equipped_medals 勋章集合），
     * 供上层 performCloudSyncAndMerge 与本地 DataStore/SharedPreferences 执行双向合并。
     */
    suspend fun fetchAndMergeProfile(context: Context): Result<AuraCloudProfile?> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        var session = currentSession(context)
        val requestEpoch = sessionEpoch.get()
        if (baseUrl.isEmpty() || anonKey.isEmpty() || !session.isLoggedIn) {
            return@withContext Result.failure(IllegalStateException("请先登录云端账号"))
        }

        val encodedUserId = URLEncoder.encode(session.userId, "UTF-8")
        val urlStr = "$baseUrl/rest/v1/user_profiles?id=eq.$encodedUserId&select=id,nickname,avatar_url,medals,equipped_medals,updated_at"

        try {
            var response = executeRequest(
                urlStr = urlStr,
                method = "GET",
                anonKey = anonKey,
                bearerToken = session.accessToken,
                jsonBody = null
            )
            if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED && refreshSessionIfNeeded(context)) {
                session = currentSession(context)
                response = executeRequest(
                    urlStr = urlStr,
                    method = "GET",
                    anonKey = anonKey,
                    bearerToken = session.accessToken,
                    jsonBody = null
                )
            }
            if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                clearExpiredSessionIfEpoch(context, requestEpoch)
            }

            if (response.code in 200..299) {
                val arr = JSONArray(response.body.ifBlank { "[]" })
                if (arr.length() == 0) {
                    return@withContext Result.success(null)
                }
                val obj = arr.getJSONObject(0)
                val id = obj.optString("id", session.userId)
                val rawNickname = if (obj.isNull("nickname")) null else obj.optString("nickname", "").trim().takeIf { it.isNotEmpty() }
                val rawAvatarUrl = if (obj.isNull("avatar_url")) null else obj.optString("avatar_url", "").trim().takeIf { it.isNotEmpty() }
                val rawUpdatedAt = if (obj.isNull("updated_at")) null else obj.optString("updated_at", "").trim().takeIf { it.isNotEmpty() }
                val medalsMap = LinkedHashMap<String, String>()
                val medalsObj = obj.optJSONObject("medals")
                if (medalsObj != null) {
                    val keys = medalsObj.keys()
                    while (keys.hasNext()) {
                        val medalId = keys.next().trim()
                        val dateVal = medalsObj.optString(medalId, "").trim()
                        if (medalId.isNotEmpty()) {
                            medalsMap[medalId] = dateVal
                        }
                    }
                }
                val equippedArr = obj.optJSONArray("equipped_medals")
                val equippedMedalsList = if (equippedArr != null) {
                    val seen = LinkedHashSet<String>()
                    for (i in 0 until equippedArr.length()) {
                        val medalId = equippedArr.optString(i, "").trim()
                        if (medalId.isNotEmpty() && seen.add(medalId) && seen.size >= 5) {
                            break
                        }
                    }
                    seen.toList()
                } else {
                    emptyList()
                }
                if (!rawAvatarUrl.isNullOrBlank()) {
                    updateSessionIfEpoch(context, requestEpoch) { it.copy(cloudAvatarUrl = rawAvatarUrl) }
                }
                Result.success(
                    AuraCloudProfile(
                        id = id,
                        nickname = rawNickname,
                        avatarUrl = rawAvatarUrl,
                        medals = medalsMap,
                        equippedMedals = equippedMedalsList,
                        updatedAt = rawUpdatedAt
                    )
                )
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(response.code, response.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun upsertProfile(
        context: Context,
        nickname: String,
        unlockedMedalIds: Set<String>,
        unlockedMedalDates: Map<String, String>,
        equippedMedalIds: List<String> = emptyList(),
        avatarUrl: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        var session = currentSession(context)
        val requestEpoch = sessionEpoch.get()
        if (baseUrl.isEmpty() || anonKey.isEmpty() || !session.isLoggedIn) {
            return@withContext Result.failure(IllegalStateException("请先登录云端账号"))
        }

        val nowIso = currentUtcIsoTimestamp()
        val medalsJson = JSONObject().apply {
            val today = SimpleDateFormat("yyyy.M.d", Locale.US).format(Date())
            unlockedMedalIds.sorted().forEach { medalId ->
                val cleanId = medalId.trim()
                if (cleanId.isNotEmpty()) {
                    val dateStr = unlockedMedalDates[cleanId]?.takeIf { it.isNotBlank() } ?: today
                    put(cleanId, dateStr)
                }
            }
        }
        val equippedMedalsJson = JSONArray().apply {
            equippedMedalIds.asSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(5)
                .forEach { put(it) }
        }
        val resolvedAvatarUrl = avatarUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: session.cloudAvatarUrl.trim().takeIf { it.isNotEmpty() }
        val body = JSONObject().apply {
            put("id", session.userId)
            put("nickname", nickname.trim().take(32))
            if (resolvedAvatarUrl != null) {
                put("avatar_url", resolvedAvatarUrl)
            }
            put("medals", medalsJson)
            put("equipped_medals", equippedMedalsJson)
            put("updated_at", nowIso)
        }.toString()

        val urlStr = "$baseUrl/rest/v1/user_profiles?on_conflict=id"
        val extraHeaders = mapOf("Prefer" to "resolution=merge-duplicates,return=minimal")

        try {
            var response = executeRequest(
                urlStr = urlStr,
                method = "POST",
                anonKey = anonKey,
                bearerToken = session.accessToken,
                jsonBody = body,
                extraHeaders = extraHeaders
            )
            if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED && refreshSessionIfNeeded(context)) {
                session = currentSession(context)
                response = executeRequest(
                    urlStr = urlStr,
                    method = "POST",
                    anonKey = anonKey,
                    bearerToken = session.accessToken,
                    jsonBody = body,
                    extraHeaders = extraHeaders
                )
            }
            if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                clearExpiredSessionIfEpoch(context, requestEpoch)
            }

            if (response.code in 200..299) {
                updateSessionIfEpoch(context, requestEpoch) { it.copy(lastSyncAt = nowIso) }
                Result.success(nowIso)
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(response.code, response.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun uploadAvatarAndGetUrl(
        context: Context,
        localFile: File
    ): Result<String> = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        var session = currentSession(context)
        val requestEpoch = sessionEpoch.get()
        if (baseUrl.isEmpty() || anonKey.isEmpty() || !session.isLoggedIn) {
            return@withContext Result.failure(IllegalStateException("请先登录云端账号"))
        }
        if (!localFile.exists() || !localFile.isFile) {
            return@withContext Result.failure(IllegalStateException("本地头像文件不存在"))
        }

        val jpegBytes = runCatching { encodeAvatarToJpegBytes(localFile) }.getOrNull()
            ?: return@withContext Result.failure(IllegalStateException("无法解析头像图片"))

        val uploadUrl = "$baseUrl/storage/v1/object/avatars/${session.userId}/avatar.jpg"
        try {
            var response = executeBinaryPost(
                urlStr = uploadUrl,
                anonKey = anonKey,
                bearerToken = session.accessToken,
                bytes = jpegBytes
            )
            if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED && refreshSessionIfNeeded(context)) {
                session = currentSession(context)
                response = executeBinaryPost(
                    urlStr = uploadUrl,
                    anonKey = anonKey,
                    bearerToken = session.accessToken,
                    bytes = jpegBytes
                )
            }
            if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                clearExpiredSessionIfEpoch(context, requestEpoch)
            }

            if (response.code in 200..299) {
                val publicUrl = "$baseUrl/storage/v1/object/public/avatars/${session.userId}/avatar.jpg?t=${System.currentTimeMillis()}"
                updateSessionIfEpoch(context, requestEpoch) { it.copy(cloudAvatarUrl = publicUrl) }
                Result.success(publicUrl)
            } else {
                Result.failure(IllegalStateException(mapSupabaseError(response.code, response.body)))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(IllegalStateException(mapNetworkException(e)))
        }
    }

    suspend fun downloadAvatarToLocalFile(
        context: Context,
        avatarUrl: String
    ): String? = withContext(Dispatchers.IO) {
        val cleanUrl = avatarUrl.trim()
        if (cleanUrl.isEmpty()) return@withContext null
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                useCaches = false
            }
            if (conn.responseCode !in 200..299) return@withContext null
            val bytes = conn.inputStream.use { it.readBytes() }
            if (bytes.isEmpty() || bytes.size > 2 * 1024 * 1024) return@withContext null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            val profileDir = File(context.filesDir, "aura_profile").apply {
                if (!exists()) mkdirs()
            }
            val targetFile = File(profileDir, "avatar_cloud_${System.currentTimeMillis()}.jpg")
            targetFile.outputStream().use { out ->
                out.write(bytes)
                out.flush()
            }
            profileDir.listFiles()?.forEach { existing ->
                if (existing.isFile && existing != targetFile && existing.name.startsWith("avatar_")) {
                    runCatching { existing.delete() }
                }
            }
            targetFile.absolutePath
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun encodeAvatarToJpegBytes(localFile: File): ByteArray? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(localFile.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        val minSide = minOf(bounds.outWidth, bounds.outHeight)
        while (minSide / (sampleSize * 2) >= 512) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(localFile.absolutePath, decodeOpts) ?: return null
        val cropSize = minOf(decoded.width, decoded.height)
        val cropX = (decoded.width - cropSize) / 2
        val cropY = (decoded.height - cropSize) / 2
        val cropped = if (decoded.width == decoded.height) {
            decoded
        } else {
            Bitmap.createBitmap(decoded, cropX, cropY, cropSize, cropSize)
        }
        val scaled = if (cropSize > 512) {
            Bitmap.createScaledBitmap(cropped, 512, 512, true)
        } else {
            cropped
        }
        return try {
            ByteArrayOutputStream().use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
                out.toByteArray()
            }
        } finally {
            if (scaled !== cropped) scaled.recycle()
            if (cropped !== decoded) cropped.recycle()
            decoded.recycle()
        }
    }

    private fun executeBinaryPost(
        urlStr: String,
        anonKey: String,
        bearerToken: String,
        bytes: ByteArray
    ): HttpResponse {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            useCaches = false
            doOutput = true
            setRequestProperty("apikey", anonKey)
            setRequestProperty("Authorization", "Bearer $bearerToken")
            setRequestProperty("x-upsert", "true")
            setRequestProperty("Content-Type", "image/jpeg")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            conn.outputStream.use { out ->
                out.write(bytes)
                out.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else {
                ""
            }
            HttpResponse(code, body)
        } finally {
            conn.disconnect()
        }
    }

    fun formatRelativeSyncTime(isoTimestamp: String): String {
        if (isoTimestamp.isBlank()) return "暂未同步"
        return runCatching {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = parser.parse(isoTimestamp) ?: run {
                val fallbackParser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                fallbackParser.parse(isoTimestamp)
            } ?: return@runCatching "暂未同步"
            val diff = (System.currentTimeMillis() - parsed.time).coerceAtLeast(0L)
            when {
                diff < 60_000L -> "刚刚"
                diff < 3_600_000L -> "${diff / 60_000L} 分钟前"
                diff < 86_400_000L -> "${diff / 3_600_000L} 小时前"
                else -> "${diff / 86_400_000L} 天前"
            }
        }.getOrDefault("暂未同步")
    }

    private fun currentUtcIsoTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date())
    }

    private data class HttpResponse(val code: Int, val body: String)

    private fun executeRequest(
        urlStr: String,
        method: String,
        anonKey: String,
        bearerToken: String?,
        jsonBody: String?,
        extraHeaders: Map<String, String> = emptyMap()
    ): HttpResponse {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            useCaches = false
            setRequestProperty("apikey", anonKey)
            setRequestProperty("Accept", "application/json")
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
            extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
            if (jsonBody != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
        }

        return try {
            if (jsonBody != null) {
                conn.outputStream.use { out ->
                    out.write(jsonBody.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else {
                ""
            }
            HttpResponse(code, body)
        } finally {
            conn.disconnect()
        }
    }

    private fun mapSupabaseError(httpCode: Int, rawBody: String): String {
        val rawLower = rawBody.lowercase(Locale.US)
        val parsedMsg = runCatching {
            val json = JSONObject(rawBody)
            json.optString("msg", "")
                .ifBlank { json.optString("message", "") }
                .ifBlank { json.optString("error_description", "") }
                .ifBlank { json.optString("error", "") }
        }.getOrDefault("")
        val combined = "$parsedMsg $rawLower".lowercase(Locale.US)

        return when {
            "invalid login credentials" in combined -> "邮箱或密码错误，请检查后重试"
            "email not confirmed" in combined -> "该邮箱尚未完成验证，请先查收验证邮件"
            "user already registered" in combined || "already been registered" in combined -> "该邮箱已注册，请返回登录页登录"
            "same_password" in combined || "should be different from the old password" in combined -> "新密码不能与原密码相同"
            "password should be at least" in combined || "weak_password" in combined -> "密码长度至少需要 6 位"
            "unable to validate email" in combined || "invalid email" in combined -> "邮箱格式不正确，请重新输入"
            "otp_expired" in combined || "token has expired or is invalid" in combined || "invalid token" in combined -> "验证码错误或已过期，请核对后重试"
            "rate limit" in combined || httpCode == 429 -> "发送过于频繁，请稍后再试"
            httpCode == 401 -> "登录状态已过期，请重新登录"
            httpCode >= 500 -> "云端服务暂时不可用，请稍后重试"
            else -> "请求失败（$httpCode），请稍后重试"
        }
    }

    private fun mapNetworkException(e: Exception): String = when (e) {
        is UnknownHostException -> "网络连接失败，请检查网络设置"
        is SocketTimeoutException -> "连接超时，请稍后重试"
        else -> "网络请求异常，请检查网络后重试"
    }
}
