package com.example.wxxx

import android.graphics.BitmapFactory
import android.media.ExifInterface
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

// 🖼️ 贴纸图片实际宽高比内存级缓存 (以 "path_lastModified" 为 Key)，杜绝主线程反复 I/O 与滑动重组抖动
private val stickerDimensionCache = ConcurrentHashMap<String, Pair<Float, Float>>()

/**
 * 🃏 [Aura 纪念卡片全能渲染组件：MemorialCardView]
 * 严格执行全系大圆角（24.dp）、毛玻璃质感、1dp 微光细描边与 120Hz 零冗余渲染。
 */
@Composable
fun MemorialCardView(
    card: MemorialCard,
    modifier: Modifier = Modifier,
    isPreview: Boolean = false
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val isPolaroid = card.type == MemorialCardType.STICKER && card.frameStyle == StickerFrameStyle.POLAROID
    val isFrostedGlass = card.type == MemorialCardType.STICKER && card.frameStyle == StickerFrameStyle.FROSTED_GLASS

    // 拍立得相纸 18.dp，毛玻璃相框 22.dp，经典全能大圆角 24.dp
    val cardShape = when {
        isPolaroid -> RoundedCornerShape(18.dp)
        isFrostedGlass -> RoundedCornerShape(22.dp)
        else -> RoundedCornerShape(24.dp)
    }

    // 基础尺寸比例适配：2×2 为 1:1 正方形；4×2 为标准桌面小组件 2:1 宽幅卡片
    val sizeModifier = when (card.size) {
        MemorialCardSize.SIZE_2X2 -> modifier.aspectRatio(1f)
        MemorialCardSize.SIZE_4X2 -> modifier
            .fillMaxWidth()
            .aspectRatio(2.0f)
    }

    // 阴影与悬浮感精修：解决拍立得在纯白背景下融为一体的问题，增强毛玻璃体块感
    val cardElevation = if (isPolaroid || isFrostedGlass) 6.dp else if (isDarkTheme) 6.dp else 4.dp
    val spotColor = when {
        isPolaroid -> Color.Black.copy(alpha = if (isDarkTheme) 0.35f else 0.18f)
        isFrostedGlass -> Color.Black.copy(alpha = if (isDarkTheme) 0.35f else 0.16f)
        else -> Color.Black.copy(alpha = if (isDarkTheme) 0.35f else 0.08f)
    }
    val ambientColor = when {
        isPolaroid -> Color.Black.copy(alpha = if (isDarkTheme) 0.08f else 0.14f)
        isFrostedGlass -> Color.Black.copy(alpha = if (isDarkTheme) 0.08f else 0.12f)
        else -> Color.Black.copy(alpha = 0.03f)
    }

    // 外沿描边：拍立得保留相纸裁切描边，毛玻璃保留镜面高光，倒数日与常规贴纸彻底移除微光描边，实现纯粹无边框
    val borderModifier = when {
        isPolaroid -> Modifier.border(
            width = 1.dp,
            color = if (isDarkTheme) Color.White.copy(alpha = 0.18f) else Color(0xFFCBD5E1).copy(alpha = 0.75f),
            shape = cardShape
        )
        isFrostedGlass -> Modifier.border(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFF94A3B8).copy(alpha = 0.45f),
                    Color.White.copy(alpha = 0.85f)
                ),
                start = Offset.Zero,
                end = Offset.Infinite
            ),
            shape = cardShape
        )
        else -> Modifier
    }

    Box(
        modifier = sizeModifier
            .shadow(
                elevation = cardElevation,
                shape = cardShape,
                spotColor = spotColor,
                ambientColor = ambientColor
            )
            .clip(cardShape)
            .background(Color.Transparent)
            .then(borderModifier)
    ) {
        when (card.type) {
            MemorialCardType.STICKER -> {
                StickerCardContent(card = card, isPreview = isPreview)
            }
            MemorialCardType.COUNTDOWN -> {
                CountdownCardContent(card = card)
            }
        }
    }
}

/**
 * 🖼️ 贴纸图片渲染容器：
 * - 结合逐图独立取景记忆参数 [ImageCropSpec]，以零拉伸真实原图比例精准还原裁剪缩放与位移
 * - 照片加载失败或未指定照片时，无缝平滑回退渲染原生矢量日系插画 [DefaultStickerDemoArtwork]
 * - 轮播切换时使用 Crossfade(tween(450)) 呈现丝滑无缝淡入淡出转场
 */
@Composable
private fun StickerImageContent(
    imageFile: File?,
    cropMap: Map<String, ImageCropSpec>,
    isDark: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = imageFile?.absolutePath,
        animationSpec = tween(450),
        label = "StickerImageCrossfade",
        modifier = modifier
    ) { path ->
        val file = path?.let { File(it) }?.takeIf { it.exists() }
        val cropSpec = path?.let { cropMap[it] } ?: ImageCropSpec()
        if (file != null) {
            val cacheKey = remember(file.absolutePath, file.lastModified()) {
                "${file.absolutePath}_${file.lastModified()}"
            }
            var imageDimensions by remember(cacheKey) {
                mutableStateOf(stickerDimensionCache[cacheKey] ?: (1000f to 1000f))
            }

            if (stickerDimensionCache[cacheKey] == null) {
                LaunchedEffect(cacheKey) {
                    val dims = withContext(Dispatchers.IO) {
                        try {
                            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            BitmapFactory.decodeFile(file.absolutePath, options)
                            val rawW = options.outWidth.toFloat()
                            val rawH = options.outHeight.toFloat()
                            val exif = ExifInterface(file.absolutePath)
                            val orientation = exif.getAttributeInt(
                                ExifInterface.TAG_ORIENTATION,
                                ExifInterface.ORIENTATION_NORMAL
                            )
                            val isRotated = orientation == ExifInterface.ORIENTATION_ROTATE_90 ||
                                    orientation == ExifInterface.ORIENTATION_ROTATE_270 ||
                                    orientation == ExifInterface.ORIENTATION_TRANSPOSE ||
                                    orientation == ExifInterface.ORIENTATION_TRANSVERSE
                            val finalW = if (isRotated) rawH else rawW
                            val finalH = if (isRotated) rawW else rawH
                            (finalW.takeIf { it > 0 } ?: 1000f) to (finalH.takeIf { it > 0 } ?: 1000f)
                        } catch (_: Exception) {
                            1000f to 1000f
                        }
                    }
                    stickerDimensionCache[cacheKey] = dims
                    imageDimensions = dims
                }
            }

            val (imgWidth, imgHeight) = imageDimensions

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {
                val vpWidth = constraints.maxWidth.toFloat()
                val vpHeight = constraints.maxHeight.toFloat()
                val density = LocalDensity.current

                val imageAspect = (imgWidth / imgHeight).takeIf { it > 0 } ?: 1f
                val cropAspect = (vpWidth / vpHeight).takeIf { it > 0 } ?: 1f
                val (baseWidth, baseHeight) = if (imageAspect > cropAspect) {
                    (vpHeight * imageAspect) to vpHeight
                } else {
                    vpWidth to (vpWidth / imageAspect)
                }

                val totalWidth = baseWidth * cropSpec.scale
                val totalHeight = baseHeight * cropSpec.scale
                val maxPanX = (totalWidth - vpWidth).coerceAtLeast(0f) / 2f
                val maxPanY = (totalHeight - vpHeight).coerceAtLeast(0f) / 2f
                val translationX = cropSpec.offsetX.coerceIn(-1f, 1f) * maxPanX
                val translationY = cropSpec.offsetY.coerceIn(-1f, 1f) * maxPanY

                val baseWidthDp = with(density) { baseWidth.toDp() }
                val baseHeightDp = with(density) { baseHeight.toDp() }

                val context = LocalContext.current
                val imageRequest = remember(file.absolutePath, file.lastModified()) {
                    ImageRequest.Builder(context)
                        .data(file)
                        .size(coil.size.Size(1080, 1080))
                        .allowHardware(true)
                        .crossfade(true)
                        .build()
                }

                SubcomposeAsyncImage(
                    model = imageRequest,
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .requiredSize(baseWidthDp, baseHeightDp)
                        .align(Alignment.Center)
                        .graphicsLayer {
                            scaleX = cropSpec.scale
                            scaleY = cropSpec.scale
                            this.translationX = translationX
                            this.translationY = translationY
                        },
                    contentScale = ContentScale.Fit
                ) {
                    val state = painter.state
                    if (state is AsyncImagePainter.State.Error) {
                        DefaultStickerDemoArtwork(isDark = isDark)
                    } else {
                        SubcomposeAsyncImageContent()
                    }
                }
            }
        } else {
            DefaultStickerDemoArtwork(isDark = isDark, modifier = Modifier.fillMaxSize())
        }
    }
}

/**
 * 🖼️ 贴纸卡片渲染：支持「无边框纯图」、「拍立得留白」、「Aura 毛玻璃相框」三种圆角风格
 * 支持多图时间片确定性轮换与 450ms Crossfade 丝滑自动切换
 */
@Composable
private fun StickerCardContent(
    card: MemorialCard,
    isPreview: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val validPaths = remember(card.stickerImagePaths) {
        card.stickerImagePaths.filter { File(it).exists() }
    }
    val isRotating = !isPreview && card.isRotationEnabled && validPaths.size >= 2

    // 确定性时间片轮播索引计算 (仅在非编辑预览态下轮播)
    var activeRotatedIndex by remember(card.id, card.rotationAnchorMillis, card.rotationIntervalMinutes, validPaths) {
        val intervalMillis = (card.rotationIntervalMinutes.coerceAtLeast(1) * 60_000L)
        val elapsed = (System.currentTimeMillis() - card.rotationAnchorMillis).coerceAtLeast(0L)
        val initialIdx = if (validPaths.isNotEmpty()) ((elapsed / intervalMillis) % validPaths.size).toInt() else 0
        mutableIntStateOf(initialIdx)
    }

    if (isRotating) {
        LaunchedEffect(card.id, card.rotationAnchorMillis, card.rotationIntervalMinutes, validPaths) {
            val intervalMillis = (card.rotationIntervalMinutes.coerceAtLeast(1) * 60_000L)
            while (true) {
                val now = System.currentTimeMillis()
                val elapsed = (now - card.rotationAnchorMillis).coerceAtLeast(0L)
                activeRotatedIndex = ((elapsed / intervalMillis) % validPaths.size).toInt()

                // 计算当前时间片剩余毫秒数，挂起唤醒，零后台耗电
                val timeIntoSlice = elapsed % intervalMillis
                val remainingMillis = (intervalMillis - timeIntoSlice).coerceAtLeast(100L)
                delay(remainingMillis)
            }
        }
    }

    // 🎯 关键修复：编辑页大预览框 (isPreview = true) 绝对优先实时展示当前点选的图片 (card.imagePath)！
    val activePath = if (isPreview) {
        card.imagePath ?: validPaths.firstOrNull()
    } else if (isRotating && validPaths.isNotEmpty()) {
        validPaths.getOrNull(activeRotatedIndex) ?: card.imagePath ?: validPaths.firstOrNull()
    } else {
        card.imagePath ?: validPaths.firstOrNull()
    }
    val imageFile = activePath?.let { File(it) }?.takeIf { it.exists() }
    val cropMap = card.stickerCropMap

    when (card.frameStyle) {
        StickerFrameStyle.BORDERLESS -> {
            // 风格 1：无边框纯图，全铺满并大圆角裁切 (统一使用 Transparent 避免圆角抗锯齿露白)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                StickerImageContent(
                    imageFile = imageFile,
                    cropMap = cropMap,
                    isDark = isDark,
                    contentDescription = "贴纸照片",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        StickerFrameStyle.POLAROID -> {
            // 风格 2：深化「拍立得留白」立体相纸质感 + 底部微型相机图标
            val polaroidPaperColor = if (isDark) Color(0xFF222428) else Color(0xFFFCFCFA)
            val textColor = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(polaroidPaperColor)
                    .padding(top = 10.dp, start = 10.dp, end = 10.dp, bottom = 10.dp)
            ) {
                // 上半部照片区 (带 12.dp 圆角裁切与 0.6.dp 内凹压痕边线)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF181818) else Color(0xFFE2E8F0))
                        .border(
                            width = 0.6.dp,
                            color = Color.Black.copy(alpha = if (isDark) 0.25f else 0.08f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    StickerImageContent(
                        imageFile = imageFile,
                        cropMap = cropMap,
                        isDark = isDark,
                        contentDescription = "拍立得照片",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(7.dp))

                // 下半部留白栏：左侧微型相机图标 + 居中手写感寄语文字
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 左侧微型相机图标 (复古取景器微底托)
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDark) Color.White.copy(alpha = 0.08f)
                                else Color.Black.copy(alpha = 0.05f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = "拍立得相机",
                            tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = card.polaroidCaption.ifBlank { "拍立得底部寄语" },
                        fontSize = if (card.size == MemorialCardSize.SIZE_2X2) 12.sp else 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.SansSerif,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    // 右侧视觉平衡占位
                    Spacer(modifier = Modifier.width(26.dp))
                }
            }
        }

        StickerFrameStyle.FROSTED_GLASS -> {
            // 风格 3：增强「边框毛玻璃」磨砂厚度与 45° 双层镜面高光
            val frostedGlassBrush = if (isDark) {
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2E3543).copy(alpha = 0.82f),
                        Color(0xFF1E2430).copy(alpha = 0.72f)
                    )
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFEFF4FA).copy(alpha = 0.85f),
                        Color(0xFFDCE5F2).copy(alpha = 0.72f)
                    )
                )
            }

            // 玻璃表面斜向反光层笔触 (左上角纯白高光淡出至透明)
            val reflectionBrush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.22f else 0.55f),
                    Color.White.copy(alpha = if (isDark) 0.06f else 0.16f),
                    Color.Transparent
                ),
                start = Offset.Zero,
                end = Offset(x = 180f, y = 180f)
            )

            // 内部照片与玻璃交界处 0.8.dp 倒角高光框 (白光渐变至深色阴影)
            val innerChamferBrush = Brush.linearGradient(
                colors = if (isDark) {
                    listOf(Color.White.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.35f))
                } else {
                    listOf(Color.White.copy(alpha = 0.80f), Color.Black.copy(alpha = 0.12f))
                },
                start = Offset.Zero,
                end = Offset.Infinite
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(frostedGlassBrush)
            ) {
                // 玻璃表面斜向镜面反光带
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(reflectionBrush)
                )

                // 照片四周留出 9.dp 均匀玻璃边框带，内部照片圆角 14.dp，带 0.8.dp 细腻内沿高光框
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(9.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) Color(0xFF121212) else Color(0xFFF1F5F9))
                        .border(
                            width = 0.8.dp,
                            brush = innerChamferBrush,
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    StickerImageContent(
                        imageFile = imageFile,
                        cropMap = cropMap,
                        isDark = isDark,
                        contentDescription = "毛玻璃相框照片",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

/**
 * ⏳ 倒数日卡片渲染：支持柔和渐变与自定义壁纸底纹，支持 2×2 / 4×2 差异化高信息密度排版
 */
@Composable
private fun CountdownCardContent(
    card: MemorialCard
) {
    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current
    var currentDayKey by remember {
        mutableLongStateOf(System.currentTimeMillis() / 86_400_000L)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentDayKey = System.currentTimeMillis() / 86_400_000L
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 跨午夜零点定时自动刷新
    LaunchedEffect(currentDayKey) {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 1)
            set(Calendar.MILLISECOND, 0)
        }
        val delayMillis = (cal.timeInMillis - System.currentTimeMillis()).coerceAtLeast(1000L)
        delay(delayMillis)
        currentDayKey = System.currentTimeMillis() / 86_400_000L
    }

    val countdown = remember(card, currentDayKey) { calculateCountdown(card) }
    val customBgFile = card.bgImagePath?.let { File(it) }?.takeIf { it.exists() }
    val gradientPreset = auraCountdownGradients.getOrElse(card.gradientIndex) { auraCountdownGradients[1] }
    val textColor = remember(card.textColorHex) { parseAuraTextColor(card.textColorHex) }
    val titleColor = if (card.bgImagePath.isNullOrBlank() && card.gradientIndex == 0) {
        Color(0xFF334155)
    } else {
        Color.White
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. 底层背景 (自定义照片 或 预设主题渐变)
        if (customBgFile != null) {
            val (imgWidth, imgHeight) = remember(customBgFile.absolutePath) {
                try {
                    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(customBgFile.absolutePath, options)
                    val rawW = options.outWidth.toFloat()
                    val rawH = options.outHeight.toFloat()
                    val exif = ExifInterface(customBgFile.absolutePath)
                    val orientation = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                    val isRotated = orientation == ExifInterface.ORIENTATION_ROTATE_90 ||
                            orientation == ExifInterface.ORIENTATION_ROTATE_270 ||
                            orientation == ExifInterface.ORIENTATION_TRANSPOSE ||
                            orientation == ExifInterface.ORIENTATION_TRANSVERSE
                    val finalW = if (isRotated) rawH else rawW
                    val finalH = if (isRotated) rawW else rawH
                    (finalW.takeIf { it > 0 } ?: 1000f) to (finalH.takeIf { it > 0 } ?: 1000f)
                } catch (e: Exception) {
                    1000f to 1000f
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {
                val vpWidth = constraints.maxWidth.toFloat()
                val vpHeight = constraints.maxHeight.toFloat()
                val density = LocalDensity.current

                val imageAspect = (imgWidth / imgHeight).takeIf { it > 0 } ?: 1f
                val cropAspect = (vpWidth / vpHeight).takeIf { it > 0 } ?: 1f
                val (baseWidth, baseHeight) = if (imageAspect > cropAspect) {
                    (vpHeight * imageAspect) to vpHeight
                } else {
                    vpWidth to (vpWidth / imageAspect)
                }

                val totalWidth = baseWidth * card.imageCropScale
                val totalHeight = baseHeight * card.imageCropScale
                val maxPanX = (totalWidth - vpWidth).coerceAtLeast(0f) / 2f
                val maxPanY = (totalHeight - vpHeight).coerceAtLeast(0f) / 2f
                val translationX = card.imageCropOffsetX.coerceIn(-1f, 1f) * maxPanX
                val translationY = card.imageCropOffsetY.coerceIn(-1f, 1f) * maxPanY

                val baseWidthDp = with(density) { baseWidth.toDp() }
                val baseHeightDp = with(density) { baseHeight.toDp() }

                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(customBgFile)
                        .crossfade(true)
                        .build(),
                    contentDescription = "倒数日背景",
                    modifier = Modifier
                        .requiredSize(baseWidthDp, baseHeightDp)
                        .align(Alignment.Center)
                        .graphicsLayer {
                            scaleX = card.imageCropScale
                            scaleY = card.imageCropScale
                            this.translationX = translationX
                            this.translationY = translationY
                        },
                    contentScale = ContentScale.Fit
                )
            }
            // 🌟 2×2 & 4×2: 彻底移除所有黑色半透明遮罩与压暗层，直接呈现 100% 原始亮度与色彩的原图画质
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradientPreset.brush)
            )
        }

        // 2. 前景图文排版
        if (card.size == MemorialCardSize.SIZE_2X2) {
            // 2×2 极简大数字布局 (1:1 复刻系统内置「倒计时」黄金构图与字重)
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                // 将 [事件标题 + 紧凑间距 + 主数字] 合并为一个整体视觉组，在卡片正中央垂直居中
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-16).dp)
                        .padding(horizontal = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 元素 1 — 标题：17.5sp Bold，无阴影，单行省略（奶油米白无图背景自动切换深炭灰）
                    Text(
                        text = card.eventName.ifBlank { "倒数日" },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // 紧凑间距：Spacer(2.dp) 配合文字内边距，呈现 6dp~8dp 紧致黄金间距
                    Spacer(modifier = Modifier.height(2.dp))

                    // 元素 2 & 3 — 80sp Bold 主数字（3 位以上数字自适应降级字号防折行）+ 右下角 "天" (15sp Bold，自定义文案颜色无阴影，基线严格齐平)
                    val isPast = !countdown.isFuture && countdown.days > 0L
                    val daysString = if (countdown.days == 0L) "今" else "${countdown.days}"
                    val baseNumberRowHeight = with(LocalDensity.current) { 80.sp.toDp() }
                    Box(
                        modifier = Modifier.height(baseNumberRowHeight),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = when {
                                isPast -> Modifier.offset(y = 15.dp)
                                daysString.length >= 3 -> Modifier.offset(x = 7.dp, y = 15.dp)
                                else -> Modifier.offset(x = 7.dp)
                            },
                            horizontalArrangement = Arrangement.Center
                        ) {
                            val fontSize = if (isPast) {
                                when {
                                    daysString.length >= 4 -> 34.sp
                                    daysString.length == 3 -> 44.sp
                                    daysString.length == 2 -> 64.sp
                                    else -> 80.sp
                                }
                            } else {
                                when {
                                    daysString.length <= 2 -> 80.sp
                                    daysString.length == 3 -> 56.sp
                                    else -> 40.sp
                                }
                            }
                            if (isPast) {
                                Text(
                                    text = "已过",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.alignByBaseline()
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = daysString,
                                fontSize = fontSize,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = textColor,
                                letterSpacing = if (daysString.length > 1) (-2.5).sp else (-0.5).sp,
                                lineHeight = fontSize,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.alignByBaseline()
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "天",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                modifier = Modifier.alignByBaseline()
                            )
                        }
                    }
                }
            }
        } else {
            // 4×2 宽幅大卡片布局：标准桌面小组件 2:1 左右舒展排布 (100% 还原原图通透度，纯净扁平排版)
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val cardWidth = maxWidth
                val isNarrow = cardWidth < 340.dp
                val hPad = if (isNarrow) 16.dp else 20.dp
                val isPast = !countdown.isFuture && countdown.days > 0L
                val daysString = if (countdown.days == 0L) "今" else "${countdown.days}"
                val numFontSize = if (isPast) {
                    when {
                        daysString.length >= 4 -> if (isNarrow) 30.sp else 34.sp
                        daysString.length == 3 -> if (isNarrow) 36.sp else 40.sp
                        daysString.length == 2 -> if (isNarrow) 42.sp else 46.sp
                        else -> if (isNarrow) 48.sp else 50.sp
                    }
                } else {
                    when {
                        daysString.length <= 3 -> if (isNarrow) 48.sp else 50.sp
                        daysString.length == 4 -> if (isNarrow) 38.sp else 42.sp
                        else -> if (isNarrow) 30.sp else 34.sp
                    }
                }
                val unitFontSize = when {
                    daysString.length <= 3 -> 15.sp
                    daysString.length == 4 -> 14.sp
                    else -> 13.sp
                }
                val unitBottomPad = when {
                    daysString.length <= 3 -> 6.dp
                    daysString.length == 4 -> 5.dp
                    else -> 4.dp
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = hPad, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // 左半区：事件详情与日期标签
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        // 事件名称 (无阴影，奶油米白无图背景自动切换深炭灰)
                        Text(
                            text = card.eventName.ifBlank { "倒数日" },
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = titleColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(7.dp))

                        // 目标日期胶囊 (纯白文字 + 纯白图标，依托半透明胶囊底色，强制单行锁定绝不折行变形)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.24f))
                                .padding(horizontal = 8.5.dp, vertical = 3.5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Event,
                                contentDescription = "日期",
                                tint = Color.White,
                                modifier = Modifier.size(12.5.dp)
                            )
                            Spacer(modifier = Modifier.width(3.5.dp))
                            Text(
                                text = countdown.formattedTargetDate,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        val repeatText = when {
                            card.repeatWeekly -> "每周重复"
                            card.repeatMonthly -> "每月重复"
                            card.repeatAnnually -> "每年重复"
                            else -> null
                        }
                        if (repeatText != null) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 2.5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Repeat,
                                    contentDescription = repeatText,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = repeatText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // 右半区：大字天数视觉聚焦 (超大主数字与单位"天" 纯净扁平无阴影，强制单行锁定)
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {
                            if (isPast) {
                                Text(
                                    text = "已过",
                                    fontSize = unitFontSize,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(bottom = unitBottomPad)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = daysString,
                                fontSize = numFontSize,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif,
                                color = textColor,
                                letterSpacing = if (daysString.length >= 4) (-1.5).sp else (-1).sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = " 天",
                                fontSize = unitFontSize,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(bottom = unitBottomPad, start = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 🎨 [Aura 默认贴纸演示画卷：DefaultStickerDemoArtwork]
 * 使用纯原生 Compose Canvas 绘制的日系手绘水彩渐变风景画卷：
 * - 翡翠绿至晴空蓝的梦幻晨曦/静夜天际线
 * - 柔和微光暖阳 / 静谧弦月与晨曦星斑
 * - 远山重峦叠嶂、中景青峦起伏、近景茵茵草坡与微风光晕
 * - 完美自适应 2×2 (1:1) 与 4×2 (2:1) 比例，零体积膨胀，无多余文字与尺寸角标干扰。
 */
@Composable
fun DefaultStickerDemoArtwork(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        val w = size.width
        val h = size.height
        val minDim = minOf(w, h)

        // 1. 天空渐变底色 (翡翠绿向晴空蓝自然晕染)
        val skyGradient = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0F172A), // 深邃午夜蓝
                    Color(0xFF0C4A6E), // 暮色幽蓝
                    Color(0xFF064E3B)  // 幽谷深墨绿
                ),
                startY = 0f,
                endY = h * 0.85f
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFBAE6FD), // 晴空澄蓝
                    Color(0xFFD1FAE5), // 清晨晨曦绿
                    Color(0xFFF0FDF4)  // 柔和白露微光
                ),
                startY = 0f,
                endY = h * 0.85f
            )
        }
        drawRect(brush = skyGradient)

        // 2. 暖阳 / 弦月与微光光晕 (使用 minDim 保证宽高比变化时正圆不拉伸)
        val sunCenter = Offset(w * 0.74f, h * 0.28f)
        val sunRadius = minDim * 0.14f

        if (isDark) {
            // 暗色模式：一轮皎洁清辉月轮与夜空幽蓝光晕
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.25f),
                        Color(0xFF38BDF8).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = sunRadius * 2.2f
                ),
                center = sunCenter,
                radius = sunRadius * 2.2f
            )
            drawCircle(
                color = Color(0xFFF8FAFC).copy(alpha = 0.92f),
                center = sunCenter,
                radius = sunRadius
            )
            // 剪切出清秀弦月感
            drawCircle(
                color = Color(0xFF0C4A6E).copy(alpha = 0.88f),
                center = Offset(sunCenter.x - sunRadius * 0.42f, sunCenter.y - sunRadius * 0.22f),
                radius = sunRadius * 0.88f
            )
        } else {
            // 亮色模式：温润旭日与金色晨光微晕
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFDE68A).copy(alpha = 0.40f),
                        Color(0xFFFEF3C7).copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = sunRadius * 2.5f
                ),
                center = sunCenter,
                radius = sunRadius * 2.5f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFFEF08A)
                    ),
                    center = Offset(sunCenter.x - sunRadius * 0.2f, sunCenter.y - sunRadius * 0.2f),
                    radius = sunRadius
                ),
                center = sunCenter,
                radius = sunRadius
            )
        }

        // 3. 散落于天际的梦幻星斑微粒 (星点光斑)
        val sparklePoints = listOf(
            Triple(0.16f, 0.22f, 2.0f),
            Triple(0.32f, 0.14f, 1.6f),
            Triple(0.48f, 0.25f, 2.4f),
            Triple(0.88f, 0.16f, 1.8f),
            Triple(0.24f, 0.36f, 1.4f),
            Triple(0.60f, 0.18f, 2.0f)
        )
        val sparkleColor = if (isDark) Color(0xFF93C5FD).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.75f)
        for ((sx, sy, sr) in sparklePoints) {
            drawCircle(
                color = sparkleColor,
                center = Offset(w * sx, h * sy),
                radius = sr * (minDim / 180f).coerceIn(1.0f, 2.5f)
            )
        }

        // 4. 远山剪影 (层次 1：薄雾远黛)
        val distantMountainPath = Path().apply {
            moveTo(0f, h * 0.66f)
            cubicTo(
                w * 0.18f, h * 0.52f,
                w * 0.28f, h * 0.46f,
                w * 0.42f, h * 0.50f
            )
            cubicTo(
                w * 0.56f, h * 0.54f,
                w * 0.70f, h * 0.44f,
                w, h * 0.56f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val distantColor = if (isDark) {
            Color(0xFF1E293B).copy(alpha = 0.85f)
        } else {
            Color(0xFFA5B4FC).copy(alpha = 0.42f)
        }
        drawPath(distantMountainPath, color = distantColor)

        // 5. 中景起伏青峦 (层次 2：柔和苍峦)
        val midHillsPath = Path().apply {
            moveTo(0f, h * 0.64f)
            cubicTo(
                w * 0.25f, h * 0.60f,
                w * 0.45f, h * 0.68f,
                w * 0.68f, h * 0.58f
            )
            cubicTo(
                w * 0.82f, h * 0.52f,
                w * 0.92f, h * 0.62f,
                w, h * 0.66f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val midHillsBrush = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0xFF047857).copy(alpha = 0.90f), Color(0xFF064E3B)),
                startY = h * 0.52f,
                endY = h
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0xFF6EE7B7).copy(alpha = 0.75f), Color(0xFF34D399).copy(alpha = 0.85f)),
                startY = h * 0.52f,
                endY = h
            )
        }
        drawPath(midHillsPath, brush = midHillsBrush)

        // 6. 近景翡翠绿茵草坡 (层次 3：丰饶前坡与微风曲线)
        val foregroundPath = Path().apply {
            moveTo(0f, h * 0.76f)
            cubicTo(
                w * 0.32f, h * 0.72f,
                w * 0.65f, h * 0.82f,
                w, h * 0.74f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        val foregroundBrush = if (isDark) {
            Brush.verticalGradient(
                colors = listOf(Color(0xFF065F46), Color(0xFF022C22)),
                startY = h * 0.72f,
                endY = h
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(Color(0xFF10B981), Color(0xFF059669)),
                startY = h * 0.72f,
                endY = h
            )
        }
        drawPath(foregroundPath, brush = foregroundBrush)

        // 7. 近景草坡微光萤火微粒 (营造静谧呼吸感)
        val fireflyPoints = listOf(
            Triple(0.18f, 0.84f, 1.8f),
            Triple(0.42f, 0.88f, 2.2f),
            Triple(0.72f, 0.82f, 1.6f),
            Triple(0.85f, 0.90f, 2.0f)
        )
        val fireflyColor = if (isDark) Color(0xFF6EE7B7).copy(alpha = 0.70f) else Color(0xFFFEF08A).copy(alpha = 0.80f)
        for ((fx, fy, fr) in fireflyPoints) {
            drawCircle(
                color = fireflyColor,
                center = Offset(w * fx, h * fy),
                radius = fr * (minDim / 180f).coerceIn(1.0f, 2.2f)
            )
        }
    }
}
