package com.liubai.guard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 统一设计 Token —— 来自仓库根目录 DESIGN.md（Stringers「Cumulus Tile」）。
 * 颜色、字体、间距、圆角、阴影/描边都只从这里取；界面里不要再写零散的色值。
 * iOS pt 按 1pt = 1dp / 1sp 映射。「外观」页里用户改过的颜色/圆角仍然优先，这里只是默认值。
 */
object Tk {
    /** 一套配色（DESIGN.md 的 light / dark 两组）。 */
    class Palette(
        val canvas: Color, val surface: Color, val tile: Color, val tileEdge: Color, val well: Color, val hairline: Color,
        val ink: Color, val text: Color, val secondary: Color, val tertiary: Color, val gold: Color, val goldSoft: Color,
        val skyTop: Color, val skyMid: Color, val skyDeep: Color, val cloud: Color, val cloudShade: Color
    )

    val Light = Palette(
        canvas = Color(0xFFFBF8F0), surface = Color(0xFFFFFFFF), tile = Color(0xFFFAF6EC), tileEdge = Color(0xFFD8C2A0),
        well = Color(0xFFF3EDE0), hairline = Color(0xFFE9E0CF), ink = Color(0xFF5E4330), text = Color(0xFF3D2E22),
        secondary = Color(0xFF8B7A69), tertiary = Color(0xFFB8AB9A), gold = Color(0xFFE6B53A), goldSoft = Color(0xFFF7E7B8),
        skyTop = Color(0xFF3C7DBE), skyMid = Color(0xFF4F8FCB), skyDeep = Color(0xFF1F5A99),
        cloud = Color(0xFFFBF4E2), cloudShade = Color(0xFF8FB0D4)
    )

    /** 深色组：DESIGN.md 定义了，留白目前只有浅色界面，先备好不启用（见 DESIGN.md Project overrides）。 */
    val Dark = Palette(
        canvas = Color(0xFF17130F), surface = Color(0xFF221C16), tile = Color(0xFFEFE8D8), tileEdge = Color(0xFFB79F7C),
        well = Color(0xFF2C241C), hairline = Color(0xFF3A3026), ink = Color(0xFFEADCC8), text = Color(0xFFF1E8DA),
        secondary = Color(0xFFA89886), tertiary = Color(0xFF6F6254), gold = Color(0xFFEBBE4C), goldSoft = Color(0xFF4A3C1A),
        skyTop = Color(0xFF1E3F66), skyMid = Color(0xFF28507F), skyDeep = Color(0xFF102A49),
        cloud = Color(0xFFD9D3C4), cloudShade = Color(0xFF4A6485)
    )

    /** 当前用的一组。 */
    val P: Palette get() = Light

    /** cloud-shade 30% 叠在白底上：小部件里「普通课」标签的浅蓝底。 */
    val SkyWash = Color(0xFFDDE7F2)

    /** 「已开启 / 已就绪」状态字：设置页文案写着「绿色的是已经就绪的」，所以保留一个沉稳的绿（DESIGN.md 未定义，见 Project overrides）。 */
    val Ready = Color(0xFF4E7A5D)

    /** 天空上的白字 / 白胶囊按钮。 */
    val OnSky = Color.White
    val OnSkySoft = Color.White.copy(alpha = 0.82f)
    /** 天空上的白字带一点 sky-deep 柔影，防止碰到云边时看不清。 */
    val SkyText = TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color(0xFF1F5A99).copy(alpha = 0.45f), Offset(0f, 1.5f), 8f))
    /** 白胶囊按钮上的黑字（DESIGN.md：black glyph and label）。 */
    val CapsuleInk = Color(0xFF111111)
    /** 阴影色：纸面卡片用 umber 5%，天空上用深蓝。 */
    val ShadowPaper = Color(0xFF5E4330).copy(alpha = 0.10f)
    val ShadowSky = Color(0xFF123A68).copy(alpha = 0.28f)
    val ShadowCapsule = Color(0xFF0E2F57).copy(alpha = 0.25f)
    /** 弹窗下的遮罩。 */
    val Scrim = Color(0xFF17130F).copy(alpha = 0.55f)

    // ---- 字体 ----
    /** New York → 安卓系统衬线（Noto Serif）。中文没有衬线字形时系统回落到思源黑体，靠字重和字号拉开层次。 */
    val Serif: FontFamily = FontFamily.Serif
    /** SF Pro → 系统无衬线（Roboto + 思源黑体）。 */
    val Sans: FontFamily = FontFamily.SansSerif

    object T {
        val wordmark = TextStyle(fontFamily = Tk.Serif, fontSize = 50.sp, fontWeight = FontWeight.Normal, lineHeight = 50.sp)
        val figure = TextStyle(fontFamily = Tk.Serif, fontSize = 68.sp, fontWeight = FontWeight.Normal, lineHeight = 68.sp)
        val display = TextStyle(fontFamily = Tk.Serif, fontSize = 31.sp, fontWeight = FontWeight.Medium, lineHeight = 36.sp)
        val verse = TextStyle(fontFamily = Tk.Serif, fontSize = 25.sp, fontWeight = FontWeight.Normal, lineHeight = 33.sp)
        val section = TextStyle(fontFamily = Tk.Serif, fontSize = 21.sp, fontWeight = FontWeight.Medium, lineHeight = 26.sp)
        val rowTitle = TextStyle(fontFamily = Tk.Serif, fontSize = 17.sp, fontWeight = FontWeight.Medium, lineHeight = 22.sp)
        val reply = TextStyle(fontFamily = Tk.Serif, fontSize = 16.5.sp, fontWeight = FontWeight.Normal, lineHeight = 24.sp)
        val button = TextStyle(fontFamily = Tk.Sans, fontSize = 17.5.sp, fontWeight = FontWeight.Medium, lineHeight = 18.sp)
        val body = TextStyle(fontFamily = Tk.Sans, fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 22.sp)
        val meta = TextStyle(fontFamily = Tk.Sans, fontSize = 13.5.sp, fontWeight = FontWeight.Normal, lineHeight = 18.sp)
        val eyebrow = TextStyle(fontFamily = Tk.Sans, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp)
        val tab = TextStyle(fontFamily = Tk.Sans, fontSize = 11.sp, fontWeight = FontWeight.Medium, lineHeight = 11.sp)
    }

    /** MaterialTheme 的字体表：标题走衬线，正文 / 按钮走无衬线。 */
    val Type by lazy { Typography(
        displayLarge = T.figure, displayMedium = T.wordmark, displaySmall = T.display,
        headlineLarge = T.display, headlineMedium = T.verse, headlineSmall = T.section,
        titleLarge = T.section, titleMedium = T.rowTitle, titleSmall = T.rowTitle.copy(fontSize = 15.sp),
        bodyLarge = T.body, bodyMedium = T.body.copy(fontSize = 14.sp, lineHeight = 20.sp), bodySmall = T.meta,
        labelLarge = T.button, labelMedium = T.eyebrow, labelSmall = T.tab
    ) }

    // ---- 间距 ----
    object S {
        val margin = 20.dp
        val cardPad = 20.dp
        val cardGap = 14.dp
        val sectionGap = 30.dp
        val titleToCard = 20.dp
        val buttonHeight = 54.dp
        val tabHeight = 64.dp
        val capsuleSide = 28.dp
        /** 瓷砖下沿厚度占边长比例。 */
        const val tileDepth = 0.055f
    }

    // ---- 圆角 ----
    object R {
        val skyCard = 30.dp
        val card = 26.dp
        val bubble = 22.dp
        val quote = 14.dp
        /** 输入框、点按高亮：沿用 quote 的 14。 */
        val field = 14.dp
        const val tileFrac = 0.235f
        const val miniTileFrac = 0.30f
        val Card: Shape = RoundedCornerShape(card)
        val SkyCard: Shape = RoundedCornerShape(skyCard)
        val Bubble: Shape = RoundedCornerShape(bubble)
        val Field: Shape = RoundedCornerShape(field)
        val Pill: Shape = CircleShape
    }

    // ---- 阴影 / 描边 ----
    object E {
        val hairline = 0.5.dp
        val ring = 1.dp
        val card = 6.dp
        val sky = 12.dp
        val capsule = 8.dp
    }

    /** 天空渐变：左上 → 右下，略带对角。 */
    fun sky(p: Palette = P) = Brush.linearGradient(
        0f to p.skyTop, 0.55f to p.skyMid, 1f to p.skyDeep,
        start = Offset(0f, 0f), end = Offset(600f, 2200f)
    )
}

/** 一朵积云在画布里的位置（按宽高比例），w 为相对宽度。 */
private class Cloud(val x: Float, val y: Float, val w: Float)

/** 整页天空的云：贴着四边和下半部，正中留出一条空天给白字（标题、说明都在上半部中间）。 */
private val COVER_CLOUDS = listOf(Cloud(0.10f, 0.015f, 0.62f), Cloud(1.10f, 0.12f, 0.46f), Cloud(-0.12f, 0.47f, 0.44f),
    Cloud(1.12f, 0.62f, 0.50f), Cloud(0.02f, 0.80f, 0.58f), Cloud(0.98f, 0.96f, 0.62f))
/** 卡片里的云只放右上、右下，让文字落在空的蓝天上。 */
private val CARD_CLOUDS = listOf(Cloud(0.94f, -0.12f, 0.36f), Cloud(1.06f, 1.22f, 0.40f))

private fun DrawScope.soft(c: Color, center: Offset, rx: Float, ry: Float) {
    // 用径向渐变画出柔边椭圆（不依赖 API 31 的模糊）
    val r = maxOf(rx, ry)
    drawOval(
        Brush.radialGradient(0f to c, 0.62f to c, 1f to c.copy(alpha = 0f), center = center, radius = r),
        topLeft = Offset(center.x - rx, center.y - ry), size = Size(rx * 2, ry * 2)
    )
}

private fun DrawScope.cloud(cl: Cloud, p: Tk.Palette) {
    val w = size.width * cl.w
    val cx = size.width * cl.x
    val cy = size.height * cl.y
    val h = w * 0.34f
    // 九个椭圆按正弦包络排开 + 底座，三遍：底部阴影、云体、受光的顶
    val puffs = (0 until 9).map { i ->
        val t = i / 8f
        val env = kotlin.math.sin(Math.PI * t).toFloat()
        Triple(cx - w / 2 + w * t, cy - h * 0.25f * env, h * (0.32f + 0.38f * env))
    }
    soft(p.cloudShade.copy(alpha = 0.55f), Offset(cx, cy + h * 0.32f), w * 0.55f, h * 0.30f)
    for ((x, y, r) in puffs) soft(p.cloud.copy(alpha = 0.94f), Offset(x, y), r * 1.15f, r)
    soft(p.cloud.copy(alpha = 0.94f), Offset(cx, cy + h * 0.12f), w * 0.56f, h * 0.30f)
    for ((x, y, r) in puffs.filterIndexed { i, _ -> i in 2..6 }) soft(Color.White.copy(alpha = 0.75f), Offset(x, y - r * 0.28f), r * 0.75f, r * 0.55f)
    // 拖尾
    soft(p.cloud.copy(alpha = 0.55f), Offset(cx + w * 0.42f, cy + h * 0.30f), w * 0.30f, h * 0.07f)
}

private fun DrawScope.streaks() {
    // 画笔留下的淡淡横纹
    val n = 14
    for (i in 0 until n) {
        val y = size.height * (i + 0.5f) / n
        val x0 = size.width * ((i * 37 % 100) / 100f) * 0.6f
        drawLine(Color.White.copy(alpha = 0.06f), Offset(x0, y), Offset(x0 + size.width * 0.35f, y), strokeWidth = 2.5f)
    }
}

/** 手绘感的天空：渐变 + 横纹 + 积云。 */
@Composable
fun SkyPaint(modifier: Modifier = Modifier, cover: Boolean = true) {
    val p = Tk.P
    Canvas(modifier.background(Tk.sky(p))) {
        streaks()
        for (cl in if (cover) COVER_CLOUDS else CARD_CLOUDS) cloud(cl, p)
    }
}

/** 天空卡片：30 圆角，内容压在左下的空天上。 */
@Composable
fun SkyCard(modifier: Modifier = Modifier, pad: Dp = Tk.S.cardPad, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.shadow(Tk.E.sky, Tk.R.SkyCard, ambientColor = Tk.ShadowSky, spotColor = Tk.ShadowSky).clip(Tk.R.SkyCard)) {
        SkyPaint(Modifier.matchParentSize(), cover = false)
        Column(Modifier.padding(pad), content = content)
    }
}

/**
 * 瓷砖：奶油色圆角方块 + 下面露出的棕褐色厚边，略微倾斜，上面放品牌标记。
 */
@Composable
fun SlabTile(size: Dp, tilt: Float = -9f, mini: Boolean = false, content: @Composable BoxScope.() -> Unit) {
    val p = Tk.P
    val shape = RoundedCornerShape(size * (if (mini) Tk.R.miniTileFrac else Tk.R.tileFrac))
    Box(Modifier.size(size, size * (1f + Tk.S.tileDepth)).rotate(tilt)) {
        Box(Modifier.size(size).offset(y = size * Tk.S.tileDepth)
            .shadow(size * 0.12f, shape, ambientColor = Tk.ShadowSky, spotColor = Tk.ShadowSky)
            .clip(shape).background(p.tileEdge))
        Box(Modifier.size(size).clip(shape).background(p.tile), contentAlignment = Alignment.Center, content = content)
    }
}
