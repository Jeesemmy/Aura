package com.example.wxxx

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * 🗄️ [Aura 纪念大树：轻量本地持久化仓库]
 * 采用 Android 原生 org.json 零第三方冗余依赖进行 JSON 文件存储，
 * 配合 StateFlow 与私有目录防丢图持久化拷贝机制。
 */
class MemorialRepository private constructor(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val dataFile = File(context.filesDir, "aura_memorial_cards.json")
    private val cardsDir = File(context.filesDir, "aura_cards").apply {
        if (!exists()) mkdirs()
    }
    private val stickersDir = File(context.filesDir, "memorial_stickers").apply {
        if (!exists()) mkdirs()
    }

    private val _cards = MutableStateFlow<List<MemorialCard>>(emptyList())
    val cards: StateFlow<List<MemorialCard>> = _cards.asStateFlow()

    init {
        scope.launch {
            loadCards()
        }
    }

    /**
     * 从本地 JSON 加载所有卡片数据
     */
    private suspend fun loadCards() = withContext(Dispatchers.IO) {
        if (!dataFile.exists()) {
            _cards.value = emptyList()
            return@withContext
        }
        try {
            val jsonStr = dataFile.readText(Charsets.UTF_8)
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<MemorialCard>()
            for (i in 0 until jsonArray.length()) {
                runCatching {
                    val obj = jsonArray.getJSONObject(i)
                    val stickerPathsArray = obj.optJSONArray("stickerImagePaths")
                    val stickerPaths = if (stickerPathsArray != null) {
                        List(stickerPathsArray.length()) { stickerPathsArray.getString(it) }
                    } else emptyList()
                    val isRotationEnabled = obj.optBoolean("isRotationEnabled", false)
                    val rotationIntervalMinutes = obj.optInt("rotationIntervalMinutes", 5)
                    val rotationAnchorMillis = obj.optLong("rotationAnchorMillis", 0L)

                    val stickerCropMapObj = obj.optJSONObject("stickerCropMap")
                    val stickerCropMap = mutableMapOf<String, ImageCropSpec>()
                    if (stickerCropMapObj != null) {
                        val keys = stickerCropMapObj.keys()
                        while (keys.hasNext()) {
                            val pathKey = keys.next()
                            val cropObj = stickerCropMapObj.optJSONObject(pathKey)
                            if (cropObj != null) {
                                stickerCropMap[pathKey] = ImageCropSpec(
                                    scale = cropObj.optDouble("scale", 1.0).toFloat().coerceIn(1.0f, 3.0f),
                                    offsetX = cropObj.optDouble("offsetX", 0.0).toFloat().coerceIn(-1.0f, 1.0f),
                                    offsetY = cropObj.optDouble("offsetY", 0.0).toFloat().coerceIn(-1.0f, 1.0f)
                                )
                            }
                        }
                    }

                    list.add(
                        MemorialCard(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            type = runCatching {
                                MemorialCardType.valueOf(obj.optString("type", MemorialCardType.STICKER.name))
                            }.getOrDefault(MemorialCardType.STICKER),
                            size = parseCardSize(obj.optString("size", MemorialCardSize.SIZE_2X2.name)),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            imagePath = obj.optString("imagePath").takeIf { it.isNotBlank() },
                            stickerImagePaths = stickerPaths,
                            isRotationEnabled = isRotationEnabled,
                            rotationIntervalMinutes = rotationIntervalMinutes,
                            rotationAnchorMillis = rotationAnchorMillis,
                            stickerCropMap = stickerCropMap,
                            eventName = obj.optString("eventName", ""),
                            targetDateMillis = obj.optLong("targetDateMillis", System.currentTimeMillis()),
                            autoMode = obj.optBoolean("autoMode", true),
                            manualMode = runCatching {
                                CountdownMode.valueOf(obj.optString("manualMode", CountdownMode.DAYS_REMAINING.name))
                            }.getOrDefault(CountdownMode.DAYS_REMAINING),
                            repeatWeekly = obj.optBoolean("repeatWeekly", false),
                            repeatMonthly = obj.optBoolean("repeatMonthly", false),
                            repeatAnnually = obj.optBoolean("repeatAnnually", false),
                            gradientIndex = obj.optInt("gradientIndex", 1),
                            bgImagePath = obj.optString("bgImagePath").takeIf { it.isNotBlank() },
                            imageCropScale = obj.optDouble("imageCropScale", 1.0).toFloat().coerceIn(1.0f, 3.0f),
                            imageCropOffsetX = obj.optDouble("imageCropOffsetX", 0.0).toFloat().coerceIn(-1.0f, 1.0f),
                            imageCropOffsetY = obj.optDouble("imageCropOffsetY", 0.0).toFloat().coerceIn(-1.0f, 1.0f),
                            textColorHex = obj.optString("textColorHex", "#FFFFFF").ifBlank { "#FFFFFF" }
                        )
                    )
                }.onFailure { e ->
                    e.printStackTrace()
                }
            }
            _cards.value = list
        } catch (e: Exception) {
            e.printStackTrace()
            _cards.value = emptyList()
        }
    }

    /**
     * 保存或更新卡片 (新增置顶或就地更新) 并清理被替换的旧私有图片文件
     */
    suspend fun saveCard(card: MemorialCard) = withContext(Dispatchers.IO) {
        val currentList = _cards.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == card.id }
        val oldCard = if (index >= 0) currentList[index] else null

        if (index >= 0) {
            currentList[index] = card
        } else {
            // 新卡片加入列表首位
            currentList.add(0, card)
        }
        _cards.value = currentList
        writeCardsToFile(currentList)
        com.example.wxxx.widget.AuraWidgetProvider.refreshAllWidgets(context, targetCardId = card.id)

        // 🌟 编辑替换图片后自动清理不再被引用的旧私有图片文件
        if (oldCard != null) {
            val oldPaths = mutableSetOf<String>()
            oldCard.imagePath?.takeIf { it.isNotBlank() }?.let { oldPaths.add(it) }
            oldCard.bgImagePath?.takeIf { it.isNotBlank() }?.let { oldPaths.add(it) }
            oldCard.stickerImagePaths.filter { it.isNotBlank() }.forEach { oldPaths.add(it) }
            oldCard.stickerCropMap.keys.filter { it.isNotBlank() }.forEach { oldPaths.add(it) }

            val newPaths = mutableSetOf<String>()
            card.imagePath?.takeIf { it.isNotBlank() }?.let { newPaths.add(it) }
            card.bgImagePath?.takeIf { it.isNotBlank() }?.let { newPaths.add(it) }
            card.stickerImagePaths.filter { it.isNotBlank() }.forEach { newPaths.add(it) }
            card.stickerCropMap.keys.filter { it.isNotBlank() }.forEach { newPaths.add(it) }

            val removedPaths = oldPaths - newPaths
            removedPaths.forEach { path ->
                cleanImageIfNotUsed(path, currentList)
            }
        }
        sweepOrphanedFilesAndCaches(currentList)
    }

    /**
     * 安全删除卡片并清理其私有目录孤立图片、桌面小组件绑定、缓存及历史孤儿文件
     */
    suspend fun deleteCard(cardId: String) = withContext(Dispatchers.IO) {
        val currentList = _cards.value.toMutableList()
        val cardToRemove = currentList.find { it.id == cardId } ?: return@withContext
        currentList.remove(cardToRemove)
        _cards.value = currentList
        writeCardsToFile(currentList)

        // 1. 提取该卡片关联的所有私有本地图片（封面、背景、轮播图集、独立裁剪项）
        val pathsToCheck = mutableSetOf<String>()
        cardToRemove.imagePath?.takeIf { it.isNotBlank() }?.let { pathsToCheck.add(it) }
        cardToRemove.bgImagePath?.takeIf { it.isNotBlank() }?.let { pathsToCheck.add(it) }
        cardToRemove.stickerImagePaths.filter { it.isNotBlank() }.forEach { pathsToCheck.add(it) }
        cardToRemove.stickerCropMap.keys.filter { it.isNotBlank() }.forEach { pathsToCheck.add(it) }

        // 逐一核验引用计数：仅当剩余卡片均不再引用时，在后台安全物理删除并驱逐 Coil 缓存
        pathsToCheck.forEach { path ->
            cleanImageIfNotUsed(path, currentList)
        }

        // 2. 移除桌面小组件映射记录、清空待安放队列中的遗留键，并清理对应位图缓存
        try {
            val unboundWidgetIds = com.example.wxxx.widget.WidgetBindingStore.unbindCard(context, cardId)
            com.example.wxxx.widget.AuraWidgetProvider.cleanWidgetCacheForIds(context, unboundWidgetIds)
            com.example.wxxx.widget.WidgetBindingStore.removeCardFromPinQueue(context, cardId)
        } catch (_: Exception) {}

        // 3. 静默兜底扫除：扫描专属私有目录的历史孤立图片文件与临时缓存
        sweepOrphanedFilesAndCaches(currentList)

        // 4. 通知桌面小组件全面刷新并广播通知
        com.example.wxxx.widget.AuraWidgetProvider.refreshAllWidgets(context)
    }

    /**
     * 持久化小组件列表新顺序（仅重排列表顺序并写入 JSON，不改动卡片属性与桌面绑定）
     */
    fun reorderCards(reorderedCards: List<MemorialCard>) {
        val currentList = _cards.value
        if (reorderedCards.size != currentList.size) return
        val currentIds = currentList.map { it.id }.toSet()
        val reorderedIds = reorderedCards.map { it.id }.toSet()
        if (currentIds != reorderedIds) return

        val snapshot = reorderedCards.toList()
        _cards.value = snapshot
        scope.launch {
            writeCardsToFile(snapshot)
        }
    }

    /**
     * 兼容解析卡片规格尺寸（支持历史存储的 "SIZE_4X4" / "4x4" / "4×4" 无损映射为 4x2 宽屏网格）
     */
    private fun parseCardSize(sizeStr: String): MemorialCardSize {
        return when (sizeStr.trim().uppercase()) {
            "SIZE_4X2", "4X2", "4×2" -> MemorialCardSize.SIZE_4X2
            "SIZE_4X4", "4X4", "4×4" -> MemorialCardSize.SIZE_4X2 // 历史 4×4 数据平滑无损兼容映射为 4×2
            "SIZE_2X2", "2X2", "2×2" -> MemorialCardSize.SIZE_2X2
            else -> runCatching { MemorialCardSize.valueOf(sizeStr) }.getOrDefault(MemorialCardSize.SIZE_2X2)
        }
    }

    private fun cleanImageIfNotUsed(path: String?, remainingCards: List<MemorialCard>) {
        if (path.isNullOrBlank()) return
        val targetFile = try { File(path).canonicalFile } catch (_: Exception) { File(path) }
        val isStillUsed = remainingCards.any { card ->
            val cardPaths = listOfNotNull(card.imagePath, card.bgImagePath) + card.stickerImagePaths + card.stickerCropMap.keys
            cardPaths.any { p ->
                if (p.isBlank()) false
                else {
                    try {
                        File(p).canonicalFile == targetFile
                    } catch (_: Exception) {
                        p == path
                    }
                }
            }
        }
        if (!isStillUsed) {
            deletePrivateFileSafely(targetFile)
        }
    }

    /**
     * 🛡️ 严格安全删除私有文件：
     * 1. 严格校验路径归属，仅允许删除位于 context.filesDir 与 context.cacheDir 下的私有缓存文件；
     * 2. 严禁误删外部存储 / 系统相册 / DCIM 原图；
     * 3. 同步驱逐 Coil 内存与磁盘缓存。
     */
    @OptIn(ExperimentalCoilApi::class)
    private fun deletePrivateFileSafely(file: File) {
        try {
            if (!file.exists() || !file.isFile) return
            val canonical = file.canonicalFile
            val filesDirCanonical = context.filesDir.canonicalFile
            val cacheDirCanonical = context.cacheDir.canonicalFile

            val isInsideFilesDir = canonical.path.startsWith(filesDirCanonical.path + File.separator) || canonical == filesDirCanonical
            val isInsideCacheDir = canonical.path.startsWith(cacheDirCanonical.path + File.separator) || canonical == cacheDirCanonical

            if (isInsideFilesDir || isInsideCacheDir) {
                // 从 Coil 内存与磁盘缓存中驱逐该条目
                try {
                    val imageLoader = context.imageLoader
                    imageLoader.memoryCache?.let { mc ->
                        val keysToRemove = mc.keys.filter { key ->
                            key.key.contains(canonical.absolutePath) || key.key.contains(canonical.name)
                        }
                        keysToRemove.forEach { mc.remove(it) }
                    }
                    imageLoader.diskCache?.let { dc ->
                        dc.remove(canonical.absolutePath)
                        dc.remove(canonical.toURI().toString())
                        dc.remove(Uri.fromFile(canonical).toString())
                    }
                } catch (_: Exception) {}

                // 物理删除私有文件
                canonical.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 🧹 后台静默兜底扫除：扫描小组件专属图片子目录，清除未被任何卡片引用的历史孤儿文件
     */
    private fun sweepOrphanedFilesAndCaches(remainingCards: List<MemorialCard>) {
        try {
            val activeCanonicalPaths = HashSet<String>()
            remainingCards.forEach { card ->
                val paths = listOfNotNull(card.imagePath, card.bgImagePath) + card.stickerImagePaths + card.stickerCropMap.keys
                paths.forEach { p ->
                    if (p.isNotBlank()) {
                        try {
                            activeCanonicalPaths.add(File(p).canonicalPath)
                        } catch (_: Exception) {}
                    }
                }
            }

            // ① 扫除 aura_cards 目录中的孤儿图片
            if (cardsDir.exists() && cardsDir.isDirectory) {
                cardsDir.listFiles()?.forEach { file ->
                    try {
                        if (file.isFile && !activeCanonicalPaths.contains(file.canonicalPath)) {
                            deletePrivateFileSafely(file)
                        }
                    } catch (_: Exception) {}
                }
            }

            // ② 扫除 memorial_stickers 目录中的孤儿图片
            if (stickersDir.exists() && stickersDir.isDirectory) {
                stickersDir.listFiles()?.forEach { file ->
                    try {
                        if (file.isFile && !activeCanonicalPaths.contains(file.canonicalPath)) {
                            deletePrivateFileSafely(file)
                        }
                    } catch (_: Exception) {}
                }
            }

            // ③ 扫除桌面小组件渲染缓存目录 (cacheDir/widgets) 中的孤立/过期文件
            com.example.wxxx.widget.AuraWidgetProvider.sweepOrphanedWidgetCache(context)

            // ④ 扫除 cacheDir 中的临时裁剪或临时生成缓存
            cleanTemporaryCropCaches()
        } catch (_: Exception) {}
    }

    /**
     * 清理临时裁剪与中间图片缓存
     */
    private fun cleanTemporaryCropCaches() {
        try {
            val cacheDir = context.cacheDir
            if (!cacheDir.exists() || !cacheDir.isDirectory) return
            cacheDir.listFiles()?.forEach { file ->
                try {
                    val name = file.name.lowercase()
                    if (file.isFile && (
                        name.startsWith("aura_crop_") ||
                        name.startsWith("crop_temp_") ||
                        name.startsWith("temp_sticker_") ||
                        name.startsWith("memorial_temp_") ||
                        name.endsWith(".tmp")
                    )) {
                        file.delete()
                    }
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }

    private fun writeCardsToFile(list: List<MemorialCard>) {
        try {
            val jsonArray = JSONArray()
            list.forEach { card ->
                val obj = JSONObject().apply {
                    put("id", card.id)
                    put("type", card.type.name)
                    put("size", card.size.name)
                    put("createdAt", card.createdAt)
                    put("imagePath", card.imagePath ?: "")
                    val stickerArr = JSONArray()
                    card.stickerImagePaths.forEach { stickerArr.put(it) }
                    put("stickerImagePaths", stickerArr)
                    put("isRotationEnabled", card.isRotationEnabled)
                    put("rotationIntervalMinutes", card.rotationIntervalMinutes)
                    put("rotationAnchorMillis", card.rotationAnchorMillis)

                    val cropMapObj = JSONObject()
                    card.stickerCropMap.forEach { (path, spec) ->
                        val specObj = JSONObject().apply {
                            put("scale", spec.scale.toDouble())
                            put("offsetX", spec.offsetX.toDouble())
                            put("offsetY", spec.offsetY.toDouble())
                        }
                        cropMapObj.put(path, specObj)
                    }
                    put("stickerCropMap", cropMapObj)

                    put("eventName", card.eventName)
                    put("targetDateMillis", card.targetDateMillis)
                    put("autoMode", card.autoMode)
                    put("manualMode", card.manualMode.name)
                    put("repeatWeekly", card.repeatWeekly)
                    put("repeatMonthly", card.repeatMonthly)
                    put("repeatAnnually", card.repeatAnnually)
                    put("gradientIndex", card.gradientIndex)
                    put("bgImagePath", card.bgImagePath ?: "")
                    put("imageCropScale", card.imageCropScale.toDouble())
                    put("imageCropOffsetX", card.imageCropOffsetX.toDouble())
                    put("imageCropOffsetY", card.imageCropOffsetY.toDouble())
                    put("textColorHex", card.textColorHex.ifBlank { "#FFFFFF" })
                }
                jsonArray.put(obj)
            }
            dataFile.writeText(jsonArray.toString(2), Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 批量导入贴纸图片并持久化存储到私有目录 (100% 字节级无损原图直存，仅对 >2048px 超大图做安全降采样防 OOM 保护)
     */
    suspend fun saveStickerImages(uris: List<Uri>): List<String> = withContext(Dispatchers.IO) {
        uris.mapNotNull { uri ->
            saveStickerImageInternal(uri)
        }
    }

    private fun saveStickerImageInternal(uri: Uri): String? {
        return try {
            // 读取源图片 EXIF 旋转角度
            val orientation = try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                } ?: ExifInterface.ORIENTATION_NORMAL
            } catch (e: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }

            val needsRotation = orientation != ExifInterface.ORIENTATION_NORMAL &&
                    orientation != ExifInterface.ORIENTATION_UNDEFINED &&
                    orientation != 0

            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, options)
            }
            if (options.outWidth <= 0 || options.outHeight <= 0) return null

            val maxSide = maxOf(options.outWidth, options.outHeight)
            val maxAllowedDimension = 2048
            val needsDownsample = maxSide > maxAllowedDimension

            val mimeType = context.contentResolver.getType(uri) ?: options.outMimeType
            val isPng = mimeType?.contains("png", ignoreCase = true) == true
            val isWebp = mimeType?.contains("webp", ignoreCase = true) == true

            // 🌟 1. 无需物理旋转且未超过 2048px：直接 100% 字节级文件流原样拷贝，杜绝任何有损压缩与重编码
            if (!needsRotation && !needsDownsample) {
                val ext = when {
                    isPng -> ".png"
                    isWebp -> ".webp"
                    else -> ".jpg"
                }
                val targetFile = File(stickersDir, "sticker_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}$ext")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                        output.flush()
                    }
                }
                return targetFile.absolutePath
            }

            // 🌟 2. 需物理旋转或超大图 (>2048px 防 OOM)：以 ARGB_8888 高清解码并根据透明通道智能分流保存
            var inSampleSize = 1
            while ((maxSide / inSampleSize) > maxAllowedDimension) {
                inSampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { decodeStream ->
                BitmapFactory.decodeStream(decodeStream, null, decodeOptions)
            } ?: return null

            val finalBitmap = if (needsRotation) {
                val matrix = Matrix()
                when (orientation) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                    ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                    ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                    ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                    ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                    ExifInterface.ORIENTATION_TRANSPOSE -> {
                        matrix.postRotate(90f)
                        matrix.postScale(-1f, 1f)
                    }
                    ExifInterface.ORIENTATION_TRANSVERSE -> {
                        matrix.postRotate(270f)
                        matrix.postScale(-1f, 1f)
                    }
                }
                val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                if (rotated != bitmap) bitmap.recycle()
                rotated
            } else {
                bitmap
            }

            // 🌟 严禁破坏透明贴纸：含 Alpha 通道使用 WebP，无 Alpha 通道使用高质量 JPEG
            val hasAlpha = finalBitmap.hasAlpha()
            val (compressFormat, ext) = if (hasAlpha) {
                val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
                format to ".webp"
            } else {
                Bitmap.CompressFormat.JPEG to ".jpg"
            }

            val targetFile = File(stickersDir, "sticker_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}$ext")
            FileOutputStream(targetFile).use { out ->
                finalBitmap.compress(compressFormat, 90, out)
                out.flush()
            }
            finalBitmap.recycle()

            targetFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 安全清理未被任何卡片引用的私有图片
     */
    suspend fun deleteImageFileIfUnused(path: String) = withContext(Dispatchers.IO) {
        cleanImageIfNotUsed(path, _cards.value)
    }

    /**
     * 将系统相册 URI 无损持久化存储到私有目录 (100% 字节级原图直存，仅对 >4096px 极端大图做安全防 OOM 保护)
     */
    suspend fun saveImageToPrivateStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            // 读取源图片 EXIF 旋转角度
            val orientation = try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                } ?: ExifInterface.ORIENTATION_NORMAL
            } catch (e: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }

            val needsRotation = orientation != ExifInterface.ORIENTATION_NORMAL &&
                    orientation != ExifInterface.ORIENTATION_UNDEFINED &&
                    orientation != 0

            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, options)
            }
            if (options.outWidth <= 0 || options.outHeight <= 0) return@withContext null

            val maxSide = maxOf(options.outWidth, options.outHeight)
            val maxAllowedDimension = 4096
            val needsDownsample = maxSide > maxAllowedDimension

            val mimeType = context.contentResolver.getType(uri) ?: options.outMimeType
            val isPng = mimeType?.contains("png", ignoreCase = true) == true
            val isWebp = mimeType?.contains("webp", ignoreCase = true) == true

            // 🌟 1. 无需物理旋转且未超过 4096px：直接 100% 字节级文件流原样拷贝，杜绝任何有损压缩与重编码
            if (!needsRotation && !needsDownsample) {
                val ext = when {
                    isPng -> ".png"
                    isWebp -> ".webp"
                    else -> ".jpg"
                }
                val targetFile = File(cardsDir, "aura_card_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}$ext")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                        output.flush()
                    }
                }
                return@withContext targetFile.absolutePath
            }

            // 🌟 2. 需物理旋转或极端超大图 (>4096px 防 OOM)：以 ARGB_8888 高清解码并以 100% 无损 PNG 保存
            var inSampleSize = 1
            while ((maxSide / inSampleSize) > maxAllowedDimension) {
                inSampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { decodeStream ->
                BitmapFactory.decodeStream(decodeStream, null, decodeOptions)
            } ?: return@withContext null

            val finalBitmap = if (needsRotation) {
                val matrix = Matrix()
                when (orientation) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                    ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                    ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                    ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                    ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                    ExifInterface.ORIENTATION_TRANSPOSE -> {
                        matrix.postRotate(90f)
                        matrix.postScale(-1f, 1f)
                    }
                    ExifInterface.ORIENTATION_TRANSVERSE -> {
                        matrix.postRotate(270f)
                        matrix.postScale(-1f, 1f)
                    }
                }
                val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                if (rotated != bitmap) bitmap.recycle()
                rotated
            } else {
                bitmap
            }

            val targetFile = File(cardsDir, "aura_card_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.png")
            FileOutputStream(targetFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }
            finalBitmap.recycle()

            targetFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    companion object {
        @Volatile
        private var instance: MemorialRepository? = null

        fun getInstance(context: Context): MemorialRepository {
            return instance ?: synchronized(this) {
                instance ?: MemorialRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
