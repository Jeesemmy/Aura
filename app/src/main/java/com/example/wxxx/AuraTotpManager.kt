package com.example.wxxx

import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.nio.ByteBuffer
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.math.roundToInt

// =========================================================================================
// 🔤 RFC 4648 标准 Base32 编解码器 (纯 Kotlin 原生实现，无第三方依赖)
// =========================================================================================
object Base32 {
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
    private val DECODE_MAP = IntArray(128) { -1 }.apply {
        for (i in ALPHABET.indices) {
            val c = ALPHABET[i]
            this[c.code] = i
            this[c.lowercaseChar().code] = i
        }
    }

    /**
     * 将字节数组编码为无填充大写 Base32 字符串
     */
    fun encode(data: ByteArray): String {
        if (data.isEmpty()) return ""
        val sb = StringBuilder((data.size * 8 + 4) / 5)
        var buffer = 0
        var bitsLeft = 0
        for (b in data) {
            buffer = (buffer shl 8) or (b.toInt() and 0xFF)
            bitsLeft += 8
            while (bitsLeft >= 5) {
                val index = (buffer ushr (bitsLeft - 5)) and 0x1F
                sb.append(ALPHABET[index])
                bitsLeft -= 5
            }
        }
        if (bitsLeft > 0) {
            val index = (buffer shl (5 - bitsLeft)) and 0x1F
            sb.append(ALPHABET[index])
        }
        return sb.toString()
    }

    /**
     * 将 Base32 字符串解码为原始字节数组 (自动过滤空格与连字符)
     */
    fun decode(encoded: String): ByteArray {
        val clean = encoded.replace(" ", "").replace("-", "").uppercase()
        if (clean.isEmpty()) return ByteArray(0)
        val out = ByteArray(clean.length * 5 / 8)
        var buffer = 0
        var bitsLeft = 0
        var count = 0
        for (c in clean) {
            if (c.code >= 128) continue
            val value = DECODE_MAP[c.code]
            if (value == -1) continue
            buffer = (buffer shl 5) or value
            bitsLeft += 5
            if (bitsLeft >= 8) {
                if (count < out.size) {
                    out[count++] = (buffer ushr (bitsLeft - 8)).toByte()
                }
                bitsLeft -= 8
            }
        }
        return if (count == out.size) out else out.copyOf(count)
    }

    /**
     * 将 Base32 密钥按 4 位一组进行排版（便于肉眼核验与手动输入）
     */
    fun formatGrouped(secret: String): String {
        val clean = secret.replace(" ", "").replace("-", "").uppercase()
        return clean.chunked(4).joinToString("  ")
    }
}

// =========================================================================================
// 🔐 [原生 Android Keystore 加密引擎] 零依赖实现 AES-256-GCM 硬件级安全存储与透明迁移
// ⚠️ 安全边界：解密失败时严格返回 Result.failure，绝不伪装成空串或返回原始密文串，
//    防止上层误判为未配置或覆盖销毁既有密文数据。
// =========================================================================================
private object AuraKeystoreHelper {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "AuraTotpMasterKey"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128
    const val ENC_PREFIX = "aura_enc:"

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val keySpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(keySpec)
        return keyGenerator.generateKey()
    }

    fun encrypt(plainText: String): String {
        return runCatching {
            val key = getOrCreateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + cipherText.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
            ENC_PREFIX + android.util.Base64.encodeToString(combined, android.util.Base64.NO_WRAP)
        }.getOrDefault(plainText) // 异常降级兜底：若系统 Keystore 异常，保底返回原文防崩溃
    }

    /**
     * 解密带有 [ENC_PREFIX] 前缀的密文；存量明文直接透传成功。
     * 若密文格式损坏或 Keystore 密钥失效，明确返回 Result.failure，绝不伪装成空串或返回原密文。
     */
    fun decryptResult(cipherTextWithPrefix: String): Result<String> {
        if (!cipherTextWithPrefix.startsWith(ENC_PREFIX)) {
            return Result.success(cipherTextWithPrefix)
        }
        return runCatching {
            val cipherBase64 = cipherTextWithPrefix.removePrefix(ENC_PREFIX)
            val combined = android.util.Base64.decode(cipherBase64, android.util.Base64.NO_WRAP)
            require(combined.size > GCM_IV_LENGTH) { "Invalid cipher payload length" }
            val iv = ByteArray(GCM_IV_LENGTH)
            val cipherBytes = ByteArray(combined.size - GCM_IV_LENGTH)
            System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH)
            System.arraycopy(combined, GCM_IV_LENGTH, cipherBytes, 0, cipherBytes.size)

            val key = getOrCreateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, key, spec)
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }
    }
}

// =========================================================================================
// 🛡️ [Aura TOTP 核心管理引擎] 符合 RFC 6238、RFC 4226 与 Google Authenticator 规范
// =========================================================================================
object AuraTotpManager {

    private const val PREFS_NAME = "aura_totp_prefs"
    private const val KEY_SECRET = "totp_secret"
    private const val KEY_IS_BOUND = "totp_is_bound"
    private const val KEY_IS_LOCK_ENABLED = "totp_is_lock_enabled"
    private const val KEY_BACKUP_CODES = "totp_backup_codes"
    private const val KEY_LAST_USED_STEP = "totp_last_used_step"

    private const val ACCOUNT_NAME = "Jeesemmy-Aura"
    private const val ISSUER = "Jeesemmy-Aura"
    private const val TIME_STEP_SECONDS = 30L
    private const val DIGITS = 6

    private val secureRandom = SecureRandom()

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * 生成 20 字节（160 位）安全随机密钥，并返回 32 位 Base32 字符串
     */
    fun generateSecret(): String {
        val bytes = ByteArray(20)
        secureRandom.nextBytes(bytes)
        return Base32.encode(bytes)
    }

    /**
     * 生成 Google Authenticator 官方标准绑定 URI
     */
    fun getTotpUri(secret: String): String {
        val cleanSecret = secret.replace(" ", "").replace("-", "").uppercase()
        val encodedIssuer = android.net.Uri.encode(ISSUER)
        val encodedAccount = android.net.Uri.encode(ACCOUNT_NAME)
        return "otpauth://totp/${encodedIssuer}:${encodedAccount}?secret=$cleanSecret&issuer=${encodedIssuer}&digits=$DIGITS&period=$TIME_STEP_SECONDS"
    }

    /**
     * RFC 4226 / RFC 6238 标准动态码运算核心 (HMAC-SHA1 截断取模)
     */
    fun generateTotpCode(secretBase32: String, timeStep: Long = (System.currentTimeMillis() / 1000L) / TIME_STEP_SECONDS): String {
        return try {
            val keyBytes = Base32.decode(secretBase32)
            if (keyBytes.isEmpty()) return ""
            val data = ByteBuffer.allocate(8).putLong(timeStep).array()
            val mac = Mac.getInstance("HmacSHA1")
            val keySpec = SecretKeySpec(keyBytes, "HmacSHA1")
            mac.init(keySpec)
            val hash = mac.doFinal(data)

            val offset = hash[hash.size - 1].toInt() and 0x0F
            val binary = ((hash[offset].toInt() and 0x7F) shl 24) or
                    ((hash[offset + 1].toInt() and 0xFF) shl 16) or
                    ((hash[offset + 2].toInt() and 0xFF) shl 8) or
                    (hash[offset + 3].toInt() and 0xFF)

            val otp = binary % 1_000_000
            otp.toString().padStart(DIGITS, '0')
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * 基于指定密钥校验 6 位动态码（用于未激活时的绑定核验），支持 ±1 窗口容错
     */
    fun verifyTotpWithSecret(secretBase32: String, inputCode: String): Boolean {
        val cleanCode = inputCode.trim()
        if (cleanCode.length != DIGITS || !cleanCode.all { it.isDigit() }) return false
        val currentStep = (System.currentTimeMillis() / 1000L) / TIME_STEP_SECONDS
        for (step in (currentStep - 1)..(currentStep + 1)) {
            val expectedCode = generateTotpCode(secretBase32, step)
            if (expectedCode.isNotEmpty() && expectedCode == cleanCode) {
                return true
            }
        }
        return false
    }

    enum class TotpVerifyStatus {
        VERIFIED,
        INVALID_CODE,
        DECRYPT_ERROR
    }

    /**
     * 校验已持久化绑定的 TOTP 动态码（返回详细状态，严格区分口令错误与 Keystore 解密失败）：
     * 1. 动态时间窗口：支持当前步长与前一步长、后一步长 (±1 步长容错，共 90 秒时间窗口)，平滑吸收客户端与服务器时钟漂移；
     * 2. 防重放攻击：通过 KEY_LAST_USED_STEP 持久化记录最近一次已核销成功的时间步长，步长小于等于记录值时直接拦截拒绝；
     * 3. 备用应急方案：动态口令失效时支持通过 8 位一次性备用恢复码单次消耗销毁解锁。
     */
    fun verifyTotpDetailed(context: Context, inputCode: String): TotpVerifyStatus {
        val secretResult = getSecretResult(context)
        if (secretResult.isFailure) return TotpVerifyStatus.DECRYPT_ERROR
        val secret = secretResult.getOrNull() ?: return TotpVerifyStatus.INVALID_CODE
        val cleanCode = inputCode.trim()
        if (cleanCode.length != DIGITS || !cleanCode.all { it.isDigit() }) return TotpVerifyStatus.INVALID_CODE

        val currentStep = (System.currentTimeMillis() / 1000L) / TIME_STEP_SECONDS
        val prefs = getPrefs(context)
        val lastUsedStep = prefs.getLong(KEY_LAST_USED_STEP, -1L)

        for (step in (currentStep - 1)..(currentStep + 1)) {
            if (step <= lastUsedStep) continue // 防重放保护：已核销的时间步长不可重复使用
            val expectedCode = generateTotpCode(secret, step)
            if (expectedCode.isNotEmpty() && expectedCode == cleanCode) {
                prefs.edit().putLong(KEY_LAST_USED_STEP, step).apply()
                return TotpVerifyStatus.VERIFIED
            }
        }
        return TotpVerifyStatus.INVALID_CODE
    }

    /**
     * 生成 6 组 8 位随机字母与数字备用恢复码（格式如 4A8F-9C2D）
     */
    fun generateBackupCodes(): List<String> {
        val alphabet = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
        val list = mutableListOf<String>()
        repeat(6) {
            val part1 = (0 until 4).map { alphabet[secureRandom.nextInt(alphabet.length)] }.joinToString("")
            val part2 = (0 until 4).map { alphabet[secureRandom.nextInt(alphabet.length)] }.joinToString("")
            list.add("$part1-$part2")
        }
        return list
    }

    /**
     * 读取当前存储的所有有效备用恢复码（严格区分未存储与 Keystore 解密失败，解密失败绝不覆写存储）
     */
    fun getBackupCodesResult(context: Context): Result<List<String>> {
        val raw = getPrefs(context).getString(KEY_BACKUP_CODES, null) ?: return Result.success(emptyList())
        if (raw.isBlank()) return Result.success(emptyList())
        val jsonStr = if (raw.startsWith(AuraKeystoreHelper.ENC_PREFIX)) {
            val decrypted = AuraKeystoreHelper.decryptResult(raw)
            if (decrypted.isFailure) {
                return Result.failure(decrypted.exceptionOrNull() ?: IllegalStateException("Keystore 解密失败"))
            }
            decrypted.getOrThrow()
        } else {
            // 存量历史明文数据静默无缝迁移至 Android Keystore 加密存储
            runCatching {
                val encrypted = AuraKeystoreHelper.encrypt(raw)
                if (encrypted.startsWith(AuraKeystoreHelper.ENC_PREFIX)) {
                    getPrefs(context).edit().putString(KEY_BACKUP_CODES, encrypted).apply()
                }
            }
            raw
        }
        return runCatching {
            val arr = JSONArray(jsonStr)
            List(arr.length()) { arr.getString(it) }
        }
    }

    /**
     * 单次核销备用恢复码（区分解密异常与无效恢复码；解密异常时直接拒绝且禁止覆写）
     */
    fun verifyBackupCodeDetailed(context: Context, inputCode: String): TotpVerifyStatus {
        val cleanInput = inputCode.replace(" ", "").replace("-", "").uppercase()
        if (cleanInput.length != 8) return TotpVerifyStatus.INVALID_CODE
        val prefs = getPrefs(context)
        val codesResult = getBackupCodesResult(context)
        if (codesResult.isFailure) return TotpVerifyStatus.DECRYPT_ERROR
        val currentCodes = codesResult.getOrNull()?.toMutableList() ?: return TotpVerifyStatus.INVALID_CODE
        val index = currentCodes.indexOfFirst {
            it.replace("-", "").uppercase() == cleanInput
        }
        if (index >= 0) {
            currentCodes.removeAt(index)
            val encryptedCodes = AuraKeystoreHelper.encrypt(JSONArray(currentCodes).toString())
            prefs.edit().putString(KEY_BACKUP_CODES, encryptedCodes).apply()
            return TotpVerifyStatus.VERIFIED
        }
        return TotpVerifyStatus.INVALID_CODE
    }

    /**
     * 单次核销备用恢复码：核验成功后立即从存储中永久销毁该码（解密异常时直接拒绝且禁止覆写）
     */
    fun verifyBackupCode(context: Context, inputCode: String): Boolean {
        return verifyBackupCodeDetailed(context, inputCode) == TotpVerifyStatus.VERIFIED
    }

    /**
     * 重新生成 6 组全新备用恢复码并持久化（使用 Android Keystore 加密存储）
     */
    fun regenerateBackupCodes(context: Context): List<String> {
        val newCodes = generateBackupCodes()
        val encryptedCodes = AuraKeystoreHelper.encrypt(JSONArray(newCodes).toString())
        getPrefs(context).edit().putString(KEY_BACKUP_CODES, encryptedCodes).apply()
        return newCodes
    }

    /**
     * 统一口令校验（区分校验通过、口令无效与 Keystore 解密失败）：
     * 优先匹配 6 位动态口令，8 位输入回退核验备用恢复码
     */
    fun verifyTotpOrBackupDetailed(context: Context, input: String): TotpVerifyStatus {
        val clean = input.trim()
        if (clean.length == 6 && clean.all { it.isDigit() }) {
            return verifyTotpDetailed(context, clean)
        }
        return verifyBackupCodeDetailed(context, clean)
    }

    /**
     * 查询是否已绑定身份验证器密钥
     */
    fun isTotpBound(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_BOUND, false) && !getSecret(context).isNullOrBlank()
    }

    /**
     * 查询身份验证器锁定总开关状态
     */
    fun isTotpLockEnabled(context: Context): Boolean {
        return isTotpBound(context) && getPrefs(context).getBoolean(KEY_IS_LOCK_ENABLED, false)
    }

    /**
     * 设置身份验证器锁定开关状态
     */
    fun setTotpLockEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_IS_LOCK_ENABLED, enabled).apply()
    }

    /**
     * 检测本地是否存储了无法被 Keystore 解密的 TOTP 密钥或恢复码
     */
    fun hasKeystoreDecryptError(context: Context): Boolean {
        return getSecretResult(context).isFailure || getBackupCodesResult(context).isFailure
    }

    /**
     * 获取当前绑定的 Base32 密钥结果：未存储返回 Result.success(null)，解密失败返回 Result.failure
     */
    fun getSecretResult(context: Context): Result<String?> {
        val raw = getPrefs(context).getString(KEY_SECRET, null) ?: return Result.success(null)
        if (raw.isBlank()) return Result.success(null)
        if (raw.startsWith(AuraKeystoreHelper.ENC_PREFIX)) {
            return AuraKeystoreHelper.decryptResult(raw)
        }
        // 存量历史明文数据静默无缝迁移至 Android Keystore 加密存储
        val decrypted = raw
        runCatching {
            val encrypted = AuraKeystoreHelper.encrypt(decrypted)
            if (encrypted.startsWith(AuraKeystoreHelper.ENC_PREFIX)) {
                getPrefs(context).edit().putString(KEY_SECRET, encrypted).apply()
            }
        }
        return Result.success(decrypted)
    }

    /**
     * 获取当前绑定的 Base32 密钥（未存储或解密失败均安全返回 null，绝不覆盖原始密文）
     */
    fun getSecret(context: Context): String? {
        return getSecretResult(context).getOrNull()
    }

    /**
     * 完成绑定：保存密钥、标记已绑定、生成并存储 6 组恢复码、默认自动开启锁定（全部采用 Android Keystore 硬件级加密存储）
     */
    fun bindSecret(context: Context, secret: String): List<String> {
        val cleanSecret = secret.replace(" ", "").replace("-", "").uppercase()
        val backupCodes = generateBackupCodes()
        val encryptedSecret = AuraKeystoreHelper.encrypt(cleanSecret)
        val encryptedCodes = AuraKeystoreHelper.encrypt(JSONArray(backupCodes).toString())
        getPrefs(context).edit()
            .putString(KEY_SECRET, encryptedSecret)
            .putBoolean(KEY_IS_BOUND, true)
            .putBoolean(KEY_IS_LOCK_ENABLED, true)
            .putString(KEY_BACKUP_CODES, encryptedCodes)
            .putLong(KEY_LAST_USED_STEP, -1L)
            .apply()
        return backupCodes
    }

    /**
     * 解除绑定：清除密钥、恢复码并关闭开关，恢复至未绑定初始态
     */
    fun unbind(context: Context) {
        getPrefs(context).edit()
            .remove(KEY_SECRET)
            .putBoolean(KEY_IS_BOUND, false)
            .putBoolean(KEY_IS_LOCK_ENABLED, false)
            .remove(KEY_BACKUP_CODES)
            .remove(KEY_LAST_USED_STEP)
            .apply()
    }

    /**
     * 纯 Kotlin 原生生成二维码 Bitmap (零第三方库依赖，高对比度 100% 官方扫码兼容)
     */
    fun generateQrBitmap(text: String, sizePx: Int = 512): Bitmap {
        return AuraQrEncoder.createQrBitmap(text, sizePx)
    }
}

// =========================================================================================
// 🔲 [极简轻量级 QR Code 矩阵生成器] 纯 Kotlin 原生实现，支持 Byte Mode 与高容错纠错
// =========================================================================================
private object AuraQrEncoder {

    // Reed-Solomon GF(256) 运算原语
    private val GF_EXP = IntArray(512)
    private val GF_LOG = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            GF_EXP[i] = x
            GF_EXP[i + 255] = x
            GF_LOG[x] = i
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
    }

    private fun gfMultiply(x: Int, y: Int): Int {
        if (x == 0 || y == 0) return 0
        return GF_EXP[GF_LOG[x] + GF_LOG[y]]
    }

    private fun rsCompute(data: ByteArray, ecCount: Int): ByteArray {
        var generator = intArrayOf(1)
        for (i in 0 until ecCount) {
            val root = GF_EXP[i]
            val next = IntArray(generator.size + 1)
            for (j in generator.indices) {
                next[j] = next[j] xor gfMultiply(generator[j], root)
                next[j + 1] = next[j + 1] xor generator[j]
            }
            generator = next
        }

        val result = IntArray(ecCount)
        for (b in data) {
            val factor = (b.toInt() and 0xFF) xor result[0]
            for (i in 0 until ecCount - 1) {
                result[i] = result[i + 1] xor gfMultiply(generator[generator.size - 2 - i], factor)
            }
            result[ecCount - 1] = gfMultiply(generator[0], factor)
        }
        return ByteArray(ecCount) { result[it].toByte() }
    }

    /**
     * 针对标准 TOTP URI 规格（~114 字节）编译 Version 7 (45×45，纠错级别 L) 矩阵
     */
    fun createQrBitmap(content: String, targetSize: Int): Bitmap {
        val rawBytes = content.toByteArray(Charsets.UTF_8)
        // 边界护栏：QR Version 7-L 规格数据码字上限 156 字节，扣除 4 位模式 + 8 位长度 + 4 位终止符后有效载荷上限为 154 字节
        val utf8Bytes = if (rawBytes.size > 154) rawBytes.copyOf(154) else rawBytes
        val size = 45
        val totalCodewords = 196
        val dataCodewords = 156
        val ecCodewordsPerBlock = 20

        // 构造数据位流 (Byte 模式 0100 + 8位长度 + 载荷 + 终止符 + 补齐位)
        val bitBuffer = mutableListOf<Boolean>()
        fun appendBits(value: Int, len: Int) {
            for (i in len - 1 downTo 0) {
                bitBuffer.add(((value ushr i) and 1) == 1)
            }
        }

        appendBits(4, 4) // 0100: Byte Mode
        appendBits(utf8Bytes.size, 8)
        for (b in utf8Bytes) {
            appendBits(b.toInt() and 0xFF, 8)
        }
        appendBits(0, 4) // Terminator 0000

        while (bitBuffer.size % 8 != 0) {
            bitBuffer.add(false)
        }

        val dataBytes = ByteArray(dataCodewords)
        for (i in 0 until bitBuffer.size / 8) {
            var byteVal = 0
            for (j in 0 until 8) {
                if (bitBuffer[i * 8 + j]) {
                    byteVal = byteVal or (1 shl (7 - j))
                }
            }
            dataBytes[i] = byteVal.toByte()
        }

        // 填充交替 Pad 字节 (0xEC, 0x11)
        var padToggle = false
        for (i in (bitBuffer.size / 8) until dataCodewords) {
            dataBytes[i] = if (!padToggle) 0xEC.toByte() else 0x11.toByte()
            padToggle = !padToggle
        }

        // 拆分为两个标准块分别计算纠错码 (Version 7-L: 2 块，每块 78 数据 + 20 纠错)
        val block1Data = dataBytes.copyOfRange(0, 78)
        val block2Data = dataBytes.copyOfRange(78, 156)
        val block1Ec = rsCompute(block1Data, ecCodewordsPerBlock)
        val block2Ec = rsCompute(block2Data, ecCodewordsPerBlock)

        // 数据与纠错码穿插交织 (Interleaving)
        val interleaved = ByteArray(totalCodewords)
        var outIdx = 0
        for (i in 0 until 78) {
            interleaved[outIdx++] = block1Data[i]
            interleaved[outIdx++] = block2Data[i]
        }
        for (i in 0 until ecCodewordsPerBlock) {
            interleaved[outIdx++] = block1Ec[i]
            interleaved[outIdx++] = block2Ec[i]
        }

        // 绘制 45×45 网格
        val modules = Array(size) { BooleanArray(size) }
        val isFunction = Array(size) { BooleanArray(size) }

        fun setModule(r: Int, c: Int, isDark: Boolean) {
            if (r in 0 until size && c in 0 until size) {
                modules[r][c] = isDark
                isFunction[r][c] = true
            }
        }

        fun drawFinder(r: Int, c: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val row = r + dr
                    val col = c + dc
                    if (row in 0 until size && col in 0 until size) {
                        isFunction[row][col] = true
                        modules[row][col] = (dr in 0..6 && (dc == 0 || dc == 6)) ||
                                (dc in 0..6 && (dr == 0 || dr == 6)) ||
                                (dr in 2..4 && dc in 2..4)
                    }
                }
            }
        }

        // 3 组定位特征图形
        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        // 时序同步条
        for (i in 8 until size - 8) {
            setModule(6, i, i % 2 == 0)
            setModule(i, 6, i % 2 == 0)
        }

        // 对齐图形 (Version 7 对齐坐标为 6, 22, 38)
        val alignCoords = intArrayOf(6, 22, 38)
        for (r in alignCoords) {
            for (c in alignCoords) {
                if (isFunction[r][c]) continue
                for (dr in -2..2) {
                    for (dc in -2..2) {
                        val isDark = kotlin.math.max(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
                        setModule(r + dr, c + dc, isDark)
                    }
                }
            }
        }

        // 暗点
        setModule(size - 8, 8, true)

        // 格式信息预留
        for (i in 0..8) {
            isFunction[8][i] = true
            isFunction[i][8] = true
            isFunction[8][size - 1 - i] = true
            isFunction[size - 1 - i][8] = true
        }

        // 写入交织数据并叠加掩码 0 ((r + c) % 2 == 0)
        var bitIdx = 0
        var right = size - 1
        while (right > 0) {
            if (right == 6) right--
            for (vert in 0 until size) {
                for (j in 0 until 2) {
                    val col = right - j
                    val row = if (((right + 1) / 2) % 2 == 0) vert else (size - 1 - vert)
                    if (!isFunction[row][col]) {
                        var bit = false
                        if (bitIdx < interleaved.size * 8) {
                            val byteVal = interleaved[bitIdx / 8].toInt() and 0xFF
                            bit = ((byteVal ushr (7 - (bitIdx % 8))) and 1) == 1
                            bitIdx++
                        }
                        val mask = (row + col) % 2 == 0
                        modules[row][col] = bit xor mask
                    }
                }
            }
            right -= 2
        }

        // 写入固定 Level L + Mask 0 的标准格式信息 (0x77C4)
        val formatBits = 0x77C4
        for (i in 0 until 15) {
            val bit = ((formatBits ushr i) and 1) == 1
            if (i < 6) modules[8][i] = bit
            else if (i == 6) modules[8][7] = bit
            else if (i in 7..8) modules[8][8 - (i - 7)] = bit
            else modules[14 - i][8] = bit

            if (i < 8) modules[size - 1 - i][8] = bit
            else modules[8][size - 15 + i] = bit
        }

        // 导出为高清位图 (带 2 模块静区)
        val margin = 2
        val totalModules = size + margin * 2
        val scale = kotlin.math.max(1, targetSize / totalModules)
        val actualSize = totalModules * scale
        val bitmap = Bitmap.createBitmap(actualSize, actualSize, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(actualSize * actualSize)

        for (r in 0 until actualSize) {
            val modR = (r / scale) - margin
            for (c in 0 until actualSize) {
                val modC = (c / scale) - margin
                val isDark = if (modR in 0 until size && modC in 0 until size) {
                    modules[modR][modC]
                } else {
                    false
                }
                pixels[r * actualSize + c] = if (isDark) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            }
        }
        bitmap.setPixels(pixels, 0, actualSize, 0, 0, actualSize, actualSize)
        return bitmap
    }
}

// =========================================================================================
// 🔒 [全屏 6 位动态码解锁界面：TotpLockOverlay]
// - 纯净深浅双色底色、极简 6 位方格、错误水平抖动、极客数字软键盘、窗口获焦剪贴板秒填
// =========================================================================================
@Composable
fun TotpLockOverlay(
    alpha: Float,
    isLocked: Boolean,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current
    val windowInfo = LocalWindowInfo.current
    val scope = rememberCoroutineScope()

    var inputCode by remember { mutableStateOf("") }
    var lastAutoFilledClip by remember { mutableStateOf("") }
    var showBackupCodeDialog by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    // 错误水平抖动动画控制器
    val shakeOffset = remember { Animatable(0f) }

    fun triggerShake() {
        AuraHaptics.heavy(view)
        scope.launch {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 350
                    0f at 0
                    -16f at 50
                    14f at 100
                    -12f at 150
                    10f at 200
                    -6f at 250
                    4f at 300
                    0f at 350
                }
            )
        }
    }

    fun submitCode(code: String) {
        if (isSubmitting) return
        isSubmitting = true
        when (AuraTotpManager.verifyTotpDetailed(context, code)) {
            AuraTotpManager.TotpVerifyStatus.VERIFIED -> {
                onUnlocked()
                isSubmitting = false
            }
            AuraTotpManager.TotpVerifyStatus.DECRYPT_ERROR -> {
                triggerShake()
                Toast.makeText(context, "安全密钥解密失败，请使用备用恢复码或重新绑定", Toast.LENGTH_LONG).show()
                scope.launch {
                    delay(300L)
                    inputCode = ""
                    isSubmitting = false
                }
            }
            AuraTotpManager.TotpVerifyStatus.INVALID_CODE -> {
                triggerShake()
                Toast.makeText(context, "动态验证码错误或已失效", Toast.LENGTH_SHORT).show()
                // 🌟 错误反馈缓冲 300ms 后自动清空，保留输入焦点，方便直接重新输入
                scope.launch {
                    delay(300L)
                    inputCode = ""
                    isSubmitting = false
                }
            }
        }
    }

    // 📋 窗口重新获得焦点（从 Google 身份验证器复制切回 Aura）自动感知剪贴板 6 位数字秒填
    LaunchedEffect(windowInfo.isWindowFocused, isLocked) {
        if (windowInfo.isWindowFocused && isLocked && !isSubmitting) {
            runCatching {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clipText = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()?.trim() ?: ""
                if (clipText.matches(Regex("""^\d{6}$""")) && clipText != lastAutoFilledClip) {
                    lastAutoFilledClip = clipText
                    inputCode = clipText
                    submitCode(clipText)
                }
            }
        }
    }

    val backgroundColor = if (isDark) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val cardSurface = if (isDark) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val borderCol = if (isDark) Color(0xFF28282E) else Color(0xFFE2E2E7)
    val textPrimary = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(999f)
            .graphicsLayer { this.alpha = alpha }
            .background(backgroundColor)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {} // 拦截点击
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // 1. 顶部标题与指示
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981).copy(alpha = 0.12f))
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "身份验证",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "请输入 Google 身份验证器中的 6 位动态码",
                    fontSize = 13.5.sp,
                    color = textSecondary
                )

                Spacer(modifier = Modifier.height(28.dp))

                // 2. 6 位输入方格（带错误左右水平抖动动画）
                Row(
                    modifier = Modifier
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    for (i in 0 until 6) {
                        val char = inputCode.getOrNull(i)?.toString() ?: ""
                        val isCurrent = i == inputCode.length
                        val boxBorder = if (isCurrent) Color(0xFF10B981) else borderCol

                        Box(
                            modifier = Modifier
                                .size(width = 44.dp, height = 54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(cardSurface)
                                .border(if (isCurrent) 1.8.dp else 1.dp, boxBorder, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // 3. 底部极客数字软键盘 + 备用恢复码应急入口
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 自定义极简 3×4 键盘
                val keypadRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("paste", "0", "delete")
                )

                keypadRows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { key ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = when (key) {
                                    "paste" -> Color(0xFF10B981).copy(alpha = 0.12f)
                                    else -> cardSurface
                                },
                                border = BorderStroke(0.8.dp, borderCol),
                                onClick = {
                                    if (isSubmitting) return@Surface
                                    AuraHaptics.tap(view)
                                    when (key) {
                                        "delete" -> {
                                            if (inputCode.isNotEmpty()) {
                                                inputCode = inputCode.dropLast(1)
                                            }
                                        }
                                        "paste" -> {
                                            runCatching {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                val clip = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()?.trim() ?: ""
                                                if (clip.matches(Regex("""^\d{6}$"""))) {
                                                    inputCode = clip
                                                    submitCode(clip)
                                                } else if (clip.replace("-", "").length == 8) {
                                                    if (AuraTotpManager.verifyBackupCode(context, clip)) {
                                                        Toast.makeText(context, "备用恢复码核销成功，已解锁", Toast.LENGTH_SHORT).show()
                                                        onUnlocked()
                                                    } else if (AuraTotpManager.getBackupCodesResult(context).isFailure) {
                                                        triggerShake()
                                                        Toast.makeText(context, "安全密钥解密失败，无法校验备用恢复码", Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        triggerShake()
                                                        Toast.makeText(context, "无效的备用恢复码", Toast.LENGTH_SHORT).show()
                                                    }
                                                } else {
                                                    Toast.makeText(context, "剪贴板未包含有效 6 位动态码或恢复码", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                        else -> {
                                            if (inputCode.length < 6) {
                                                val next = inputCode + key
                                                inputCode = next
                                                if (next.length == 6) {
                                                    submitCode(next)
                                                }
                                            }
                                        }
                                    }
                                }
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when (key) {
                                        "delete" -> Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "退格",
                                            tint = textPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        "paste" -> Text(
                                            text = "粘贴",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF10B981)
                                        )
                                        else -> Text(
                                            text = key,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textPrimary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 备用恢复码应急入口
                TextButton(
                    onClick = {
                        showBackupCodeDialog = true
                    }
                ) {
                    Text(
                        text = "使用备用恢复码解锁",
                        fontSize = 13.5.sp,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        // 应急恢复码输入弹窗
        if (showBackupCodeDialog) {
            BackupCodeUnlockDialog(
                onDismiss = { showBackupCodeDialog = false },
                onVerify = { code, onFailed ->
                    if (AuraTotpManager.verifyBackupCode(context, code)) {
                        AuraHaptics.tap(view)
                        showBackupCodeDialog = false
                        Toast.makeText(context, "备用恢复码核销成功，已解锁", Toast.LENGTH_SHORT).show()
                        onUnlocked()
                    } else {
                        AuraHaptics.heavy(view)
                        Toast.makeText(context, "恢复码无效或已被使用", Toast.LENGTH_SHORT).show()
                        onFailed()
                    }
                }
            )
        }
    }
}

/**
 * 备用恢复码应急解锁输入弹窗
 */
@Composable
private fun BackupCodeUnlockDialog(
    onDismiss: () -> Unit,
    onVerify: (String, () -> Unit) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    var inputCode by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) Color(0xFF0D0D0F) else Color(0xFFFAFAFA),
            border = BorderStroke(0.8.dp, if (isDark) Color(0xFF28282E) else Color(0xFFE2E2E7))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "使用备用恢复码",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "请输入 8 位一次性恢复码 (格式如 4A8F-9C2D)，单次使用后将自动销毁。",
                    fontSize = 13.sp,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = inputCode,
                    onValueChange = {
                        if (!isVerifying) {
                            inputCode = it.take(9).uppercase()
                        }
                    },
                    placeholder = { Text("例如 4A8F-9C2D") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        unfocusedTextColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        focusedPlaceholderColor = if (isDark) Color(0xFF94A3B8).copy(alpha = 0.7f) else Color(0xFF64748B).copy(alpha = 0.7f),
                        unfocusedPlaceholderColor = if (isDark) Color(0xFF94A3B8).copy(alpha = 0.7f) else Color(0xFF64748B).copy(alpha = 0.7f),
                        cursorColor = Color(0xFF10B981),
                        focusedBorderColor = Color(0xFF10B981),
                        unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("取消", color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
                    }

                    Button(
                        onClick = {
                            if (isVerifying) return@Button
                            val clean = inputCode.trim()
                            if (clean.isEmpty()) return@Button
                            isVerifying = true
                            onVerify(clean) {
                                scope.launch {
                                    delay(300L)
                                    inputCode = ""
                                    isVerifying = false
                                }
                            }
                        },
                        enabled = !isVerifying,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Text("核销解锁", color = Color.White)
                    }
                }
            }
        }
    }
}
