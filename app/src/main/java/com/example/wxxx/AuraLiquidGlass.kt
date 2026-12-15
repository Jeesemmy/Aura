package com.example.wxxx

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot

/**
 * 🌟 [Aura Liquid Glass 底层画面状态容器]
 * - 持有离屏录制图层 `graphicsLayer` 及根容器 / 导航栏在根节点坐标系中的原语偏移量；
 * - 全部坐标均以 `mutableFloatStateOf` 原语保存，避免 120Hz 滚动与拖拽帧内分配 `Offset` 对象。
 */
@Stable
class LiquidBackdropState(
    val graphicsLayer: GraphicsLayer
) {
    var rootOffsetX by mutableFloatStateOf(0f)
    var rootOffsetY by mutableFloatStateOf(0f)
    var barOffsetX by mutableFloatStateOf(0f)
    var barOffsetY by mutableFloatStateOf(0f)
}

@Composable
fun rememberLiquidBackdropState(): LiquidBackdropState {
    val graphicsLayer = rememberGraphicsLayer()
    return remember(graphicsLayer) { LiquidBackdropState(graphicsLayer) }
}

/**
 * 🌟 [底层页面画面实时录制修饰符]
 * - 记录根容器在窗口坐标系中的偏移，并在 Draw 阶段同步录制底层内容至离屏 `GraphicsLayer` 后正常上屏；
 * - 当 `enabled == false`（如底栏已彻底退场隐藏）时直通 `drawContent()`，跳过离屏录制与额外绘制开销。
 */
fun Modifier.captureLiquidBackdrop(
    state: LiquidBackdropState,
    enabled: Boolean = true
): Modifier = this
    .onGloballyPositioned { coordinates ->
        val pos = coordinates.positionInRoot()
        state.rootOffsetX = pos.x
        state.rootOffsetY = pos.y
    }
    .drawWithContent {
        if (enabled) {
            state.graphicsLayer.record {
                this@drawWithContent.drawContent()
            }
            drawLayer(state.graphicsLayer)
        } else {
            drawContent()
        }
    }

/**
 * 🌟 [iOS Liquid Glass AGSL 着色器源码]
 * - 基于圆角胶囊有向距离场（sdRoundedBox）与解析法线（sdRoundedBoxNormal）；
 * - 支持厚玻璃边缘向内弯曲折射、中心凸透镜放大（magnification < 1.0）、RGB 棱镜微色散与顶部菲涅尔高光。
 */
private const val LIQUID_GLASS_AGSL = """
uniform shader content;
uniform float2 resolution;
uniform float cornerRadius;
uniform float refractionHeight;
uniform float refractionAmount;
uniform float magnification;
uniform float dispersion;
uniform float vibrancy;
uniform float4 tintColor;
uniform float4 rimHighlightColor;
uniform float4 rimShadowColor;

float sdRoundedBox(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + float2(r);
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

float2 sdRoundedBoxNormal(float2 p, float2 b, float r) {
    float2 s = float2(p.x >= 0.0 ? 1.0 : -1.0, p.y >= 0.0 ? 1.0 : -1.0);
    float2 q = abs(p) - b + float2(r);
    float2 n;
    if (q.x > 0.0 && q.y > 0.0) {
        n = normalize(q);
    } else if (q.x > q.y) {
        n = float2(1.0, 0.0);
    } else {
        n = float2(0.0, 1.0);
    }
    return n * s;
}

half4 main(float2 fragCoord) {
    float2 halfSize = resolution * 0.5;
    float r = min(cornerRadius, min(halfSize.x, halfSize.y));
    float2 p = fragCoord - halfSize;

    float sdf = sdRoundedBox(p, halfSize, r);
    float distInside = max(-sdf, 0.0);
    float2 normal = sdRoundedBoxNormal(p, halfSize, r);

    // 三次方边缘弯曲折射：中心光学区保持纯净无畸变，仅在外圈斜坡急剧弯曲折射
    float edgeT = clamp(1.0 - distInside / max(refractionHeight, 1.0), 0.0, 1.0);
    float bend = edgeT * edgeT * edgeT;

    // 中心凸透镜放大 + 边缘向内折射采样
    float2 centerZoomed = halfSize + p * magnification;
    float2 sampleCoord = centerZoomed - normal * (bend * refractionAmount);

    float2 minCoord = float2(0.5);
    float2 maxCoord = max(resolution - float2(0.5), float2(0.5));

    // 边缘棱镜色散（集中于外圈玻璃斜坡，中心保持纯净清晰）
    float2 radialDisp = (p / max(halfSize.x, 1.0)) * max(1.0 - magnification, 0.0) * dispersion * 0.08;
    float2 dispOffset = -normal * (bend * dispersion) + radialDisp;

    half4 sampleR = content.eval(clamp(sampleCoord + dispOffset, minCoord, maxCoord));
    half4 sampleG = content.eval(clamp(sampleCoord, minCoord, maxCoord));
    half4 sampleB = content.eval(clamp(sampleCoord - dispOffset, minCoord, maxCoord));

    half baseAlpha = sampleG.a;
    half3 refractedRgb = half3(sampleR.r, sampleG.g, sampleB.b);

    // 轻度饱和度提鲜（保留预乘 Alpha 正确性，还原 iOS 26 晶莹透亮色彩）
    half luma = dot(refractedRgb, half3(0.299, 0.587, 0.114));
    refractedRgb = clamp(mix(half3(luma), refractedRgb, half(vibrancy)), half3(0.0), half3(baseAlpha));

    // 极轻玻璃通透染色
    half3 glassRgb = mix(refractedRgb, tintColor.rgb * baseAlpha, half(tintColor.a));

    // iOS 26 45° 对角双峰菲涅尔镜面高光（左上主光 + 右下内反射）与外缘锐利高光线
    float rimSoft = clamp(1.0 - distInside / max(refractionHeight * 0.45, 1.0), 0.0, 1.0);
    rimSoft = rimSoft * rimSoft;
    float crispWire = smoothstep(3.2, 0.0, distInside);

    float diagPrimary = clamp(dot(normal, float2(-0.62, -0.78)) * 0.65 + 0.35, 0.0, 1.0);
    float diagSecondary = clamp(dot(normal, float2(0.62, 0.78)) * 0.60 + 0.20, 0.0, 1.0);
    float specularLobe = max(diagPrimary * diagPrimary, diagSecondary * diagSecondary * 0.75);
    float shadowLobe = clamp(normal.y * 0.55 + 0.25, 0.0, 1.0) * (1.0 - specularLobe * 0.65);

    float highlightWeight = clamp((rimSoft * 0.55 + crispWire * 0.65) * specularLobe * rimHighlightColor.a, 0.0, 1.0);
    float shadowWeight = clamp(rimSoft * shadowLobe * rimShadowColor.a, 0.0, 1.0);

    glassRgb = mix(glassRgb, rimHighlightColor.rgb * baseAlpha, half(highlightWeight));
    glassRgb = mix(glassRgb, rimShadowColor.rgb * baseAlpha, half(shadowWeight));

    return half4(glassRgb, baseAlpha);
}
"""

@RequiresApi(Build.VERSION_CODES.S)
private fun createBlurRenderEffectApi31(blurRadiusPx: Float): RenderEffect {
    return AndroidRenderEffect.createBlurEffect(
        blurRadiusPx,
        blurRadiusPx,
        Shader.TileMode.CLAMP
    ).asComposeRenderEffect()
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createLiquidShaderEffectApi33(
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    refractionHeightPx: Float,
    refractionAmountPx: Float,
    magnification: Float,
    dispersionPx: Float,
    vibrancy: Float,
    tintColor: Color,
    rimHighlightColor: Color,
    rimShadowColor: Color
): AndroidRenderEffect {
    val shader = RuntimeShader(LIQUID_GLASS_AGSL).apply {
        setFloatUniform("resolution", widthPx, heightPx)
        setFloatUniform("cornerRadius", cornerRadiusPx)
        setFloatUniform("refractionHeight", refractionHeightPx)
        setFloatUniform("refractionAmount", refractionAmountPx)
        setFloatUniform("magnification", magnification)
        setFloatUniform("dispersion", dispersionPx)
        setFloatUniform("vibrancy", vibrancy)
        setFloatUniform(
            "tintColor",
            tintColor.red,
            tintColor.green,
            tintColor.blue,
            tintColor.alpha
        )
        setFloatUniform(
            "rimHighlightColor",
            rimHighlightColor.red,
            rimHighlightColor.green,
            rimHighlightColor.blue,
            rimHighlightColor.alpha
        )
        setFloatUniform(
            "rimShadowColor",
            rimShadowColor.red,
            rimShadowColor.green,
            rimShadowColor.blue,
            rimShadowColor.alpha
        )
    }
    return AndroidRenderEffect.createRuntimeShaderEffect(shader, "content")
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createLiquidTrackRenderEffectApi33(
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    blurRadiusPx: Float,
    refractionHeightPx: Float,
    refractionAmountPx: Float,
    dispersionPx: Float,
    isDarkTheme: Boolean
): RenderEffect {
    val blurEffect = AndroidRenderEffect.createBlurEffect(
        blurRadiusPx,
        blurRadiusPx,
        Shader.TileMode.CLAMP
    )
    val tintColor = if (isDarkTheme) {
        Color(0xFF0A0F1A).copy(alpha = 0.30f)
    } else {
        Color.White.copy(alpha = 0.05f)
    }
    val rimHighlightColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.48f)
    } else {
        Color.White.copy(alpha = 0.94f)
    }
    val rimShadowColor = if (isDarkTheme) {
        Color.Black.copy(alpha = 0.35f)
    } else {
        Color(0xFF475569).copy(alpha = 0.16f)
    }
    val shaderEffect = createLiquidShaderEffectApi33(
        widthPx = widthPx,
        heightPx = heightPx,
        cornerRadiusPx = cornerRadiusPx,
        refractionHeightPx = refractionHeightPx,
        refractionAmountPx = refractionAmountPx,
        magnification = 0.975f,
        dispersionPx = dispersionPx,
        vibrancy = 1.12f,
        tintColor = tintColor,
        rimHighlightColor = rimHighlightColor,
        rimShadowColor = rimShadowColor
    )
    return AndroidRenderEffect.createChainEffect(shaderEffect, blurEffect).asComposeRenderEffect()
}

/**
 * 🌟 [外层液态玻璃轨道 RenderEffect 工厂]
 * - 按尺寸与深浅色主题缓存，严禁在帧内重复分配 RuntimeShader / RenderEffect；
 * - API 33+：中等高斯模糊 + 串联边缘折射与棱镜微色散；
 * - API 31–32：基础高斯模糊；API < 31 返回 null 并由外层提供多层琉璃描边降级。
 */
@Composable
fun rememberLiquidTrackRenderEffect(
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    blurRadiusPx: Float,
    refractionHeightPx: Float,
    refractionAmountPx: Float,
    dispersionPx: Float,
    isDarkTheme: Boolean
): RenderEffect? {
    return remember(
        widthPx,
        heightPx,
        cornerRadiusPx,
        blurRadiusPx,
        refractionHeightPx,
        refractionAmountPx,
        dispersionPx,
        isDarkTheme
    ) {
        if (widthPx <= 0f || heightPx <= 0f) {
            null
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            createLiquidTrackRenderEffectApi33(
                widthPx = widthPx,
                heightPx = heightPx,
                cornerRadiusPx = cornerRadiusPx,
                blurRadiusPx = blurRadiusPx,
                refractionHeightPx = refractionHeightPx,
                refractionAmountPx = refractionAmountPx,
                dispersionPx = dispersionPx,
                isDarkTheme = isDarkTheme
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            createBlurRenderEffectApi31(blurRadiusPx)
        } else {
            null
        }
    }
}

/**
 * 🌟 [静止态内层磨砂滑块 RenderEffect 工厂]
 * - 按模糊半径缓存基础高斯模糊效果（API 31+），确保动画过渡期间零逐帧对象创建；
 * - API < 31 返回 null 并回退为柔和半透明磨砂玻璃材质。
 */
@Composable
fun rememberRestingFrostedRenderEffect(blurRadiusPx: Float): RenderEffect? {
    return remember(blurRadiusPx) {
        if (blurRadiusPx > 0f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            createBlurRenderEffectApi31(blurRadiusPx)
        } else {
            null
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createLiquidLensRenderEffectApi33(
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    refractionHeightPx: Float,
    refractionAmountPx: Float,
    magnification: Float,
    dispersionPx: Float,
    isDarkTheme: Boolean
): RenderEffect {
    val tintColor = if (isDarkTheme) {
        Color(0xFF94A3B8).copy(alpha = 0.04f)
    } else {
        Color.White.copy(alpha = 0.02f)
    }
    val rimHighlightColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.78f)
    } else {
        Color.White.copy(alpha = 0.95f)
    }
    val rimShadowColor = if (isDarkTheme) {
        Color(0xFF020617).copy(alpha = 0.24f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.14f)
    }
    return createLiquidShaderEffectApi33(
        widthPx = widthPx,
        heightPx = heightPx,
        cornerRadiusPx = cornerRadiusPx,
        refractionHeightPx = refractionHeightPx,
        refractionAmountPx = refractionAmountPx,
        magnification = magnification,
        dispersionPx = dispersionPx,
        vibrancy = 1.10f,
        tintColor = tintColor,
        rimHighlightColor = rimHighlightColor,
        rimShadowColor = rimShadowColor
    ).asComposeRenderEffect()
}

/**
 * 🌟 [运动态悬浮凸透镜水滴 RenderEffect 工厂]
 * - 按最大运动尺寸与深浅色主题缓存，不叠加高斯模糊以保持全透明高清晰折射与镜面边缘高光；
 * - API < 33 返回 null 并回退为通透晶莹水滴降级材质。
 */
@Composable
fun rememberLiquidLensRenderEffect(
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    refractionHeightPx: Float,
    refractionAmountPx: Float,
    magnification: Float = 0.86f,
    dispersionPx: Float,
    isDarkTheme: Boolean
): RenderEffect? {
    return remember(
        widthPx,
        heightPx,
        cornerRadiusPx,
        refractionHeightPx,
        refractionAmountPx,
        magnification,
        dispersionPx,
        isDarkTheme
    ) {
        if (widthPx <= 0f || heightPx <= 0f) {
            null
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            createLiquidLensRenderEffectApi33(
                widthPx = widthPx,
                heightPx = heightPx,
                cornerRadiusPx = cornerRadiusPx,
                refractionHeightPx = refractionHeightPx,
                refractionAmountPx = refractionAmountPx,
                magnification = magnification,
                dispersionPx = dispersionPx,
                isDarkTheme = isDarkTheme
            )
        } else {
            null
        }
    }
}
