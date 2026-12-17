package com.liubai.guard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate as rotateDraw
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 统一设计 Token —— 来自仓库根目录 DESIGN.md（Stringers「Butter Hatch」）。
 * 颜色、字体、间距、圆角、阴影/描边、钢笔画都只从这里取；界面里不要再写零散的色值。
 * iOS pt 按 1pt = 1dp / 1sp 映射（安卓常见 ~411dp 宽，按卡片说明大字号乘约 0.9）。
 * 「外观」页里用户改过的颜色/圆角仍然优先，这里只是默认值。
 */
object Tk {
    /** 一套配色（DESIGN.md 的浅色 + 卡片给出的深色）。 */
    class Palette(
        val paper: Color, val sheet: Color, val sticker: Color, val hairline: Color,
        val ink: Color, val warmInk: Color, val secondary: Color, val faint: Color,
        val butter: Color, val green: Color, val brick: Color,
        /** 按压 / 未选中的浅底：paper 与 hairline 之间（DESIGN.md 未给，见 Project overrides）。 */
        val well: Color,
        /** 六种盘子底色 + 一个暖黑（约六分之一用它）。 */
        val plates: List<Color>, val plateDark: Color
    )

    private val PLATES = listOf(
        Color(0xFF97A59A), Color(0xFFD3A48C), Color(0xFF9DAAB4), Color(0xFFB7A0AB), Color(0xFFE9D08A), Color(0xFFAEAA82)
    )

    val Light = Palette(
        paper = Color(0xFFF0EAD8), sheet = Color(0xFFF7F5EC), sticker = Color(0xFFFDFCF7), hairline = Color(0xFFD9D2BD),
        ink = Color(0xFF222322), warmInk = Color(0xFF38332C), secondary = Color(0xFF696457), faint = Color(0xFFABA38C),
        butter = Color(0xFFF8E098), green = Color(0xFF218871), brick = Color(0xFFB4533C),
        well = Color(0xFFE6DFC9), plates = PLATES, plateDark = Color(0xFF38332C)
    )

    /** 深色组：DESIGN.md 只在「产品需要时」给出；留白目前只有浅色界面，先备好不启用。 */
    val Dark = Palette(
        paper = Color(0xFF1E1C19), sheet = Color(0xFF262320), sticker = Color(0xFF2E2A26), hairline = Color(0xFF3A352F),
        ink = Color(0xFFEFE8D6), warmInk = Color(0xFFE2D9C4), secondary = Color(0xFFA69F8E), faint = Color(0xFF6F685A),
        butter = Color(0xFFF8E098), green = Color(0xFF218871), brick = Color(0xFFD27A62),
        well = Color(0xFF2B2824), plates = PLATES, plateDark = Color(0xFF554E43)
    )

    /** 当前用的一组。 */
    val P: Palette get() = Light

    /** 第 i 个盘子底色：相邻不同色，每 6 个里第 7 个用暖黑。 */
    fun plate(i: Int): Color { val k = ((i % 7) + 7) % 7; return if (k == 6) P.plateDark else P.plates[k] }

    /** 「已开启 / 已就绪 / 进行中」：瓶绿，只作为小小的活信号。 */
    val Ready get() = P.green
    /** 墨色底上的字（主按钮的字）：纸色。 */
    val OnInk get() = P.paper
    /** 阴影统一用暖墨色 #38332C。 */
    val ShadowWarm = Color(0xFF38332C).copy(alpha = 0.16f)
    val ShadowWarmSoft = Color(0xFF38332C).copy(alpha = 0.06f)
    /** 贴纸的 0.7 描边：墨色 7%。 */
    val StickerEdge = Color(0xFF222322).copy(alpha = 0.07f)
    /** 弹窗下的遮罩。 */
    val Scrim = Color(0xFF222322).copy(alpha = 0.45f)

    // ---- 字体 ----
    /** Georgia → 安卓系统衬线（Noto Serif）。拉丁文 / 数字用它。 */
    val SerifLatin: FontFamily = FontFamily.Serif
    /**
     * 标题字体：中日韩界面没有 Georgia 的汉字，按 DESIGN.md 改用系统黑体（PingFang SC → 思源黑体）加粗，
     * 不做假斜体；其他语言用衬线。
     */
    val Serif: FontFamily get() = if (Tr.cjk) FontFamily.SansSerif else FontFamily.Serif
    /** 数字永远用衬线（DESIGN.md：Latin digits stay in the serif）。 */
    val Num: FontFamily = FontFamily.Serif
    /** 系统无衬线：小号大写标签、时间。 */
    val Sans: FontFamily = FontFamily.SansSerif
    /** 手写体：Bradley Hand → 安卓 cursive；中日韩回落到斜体衬线的替身（常规黑体）。 */
    val Hand: FontFamily get() = if (Tr.cjk) FontFamily.SansSerif else FontFamily.Cursive
    /** 斜体旁白：中日韩不做假斜体。 */
    val AsideStyle: FontStyle get() = if (Tr.cjk) FontStyle.Normal else FontStyle.Italic

    object T {
        val cover get() = TextStyle(fontFamily = Tk.Serif, fontSize = 50.sp, fontWeight = FontWeight.Bold, lineHeight = 52.sp, letterSpacing = (-1).sp)
        val sheetTitle get() = TextStyle(fontFamily = Tk.Num, fontSize = 46.sp, fontWeight = FontWeight.Bold, lineHeight = 48.sp, letterSpacing = (-1).sp)
        val display get() = TextStyle(fontFamily = Tk.Serif, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp, letterSpacing = (if (Tr.cjk) 0.0 else -0.5).sp)
        val screen get() = TextStyle(fontFamily = Tk.Serif, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 27.sp)
        val section get() = TextStyle(fontFamily = Tk.Serif, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
        val figure get() = TextStyle(fontFamily = Tk.Num, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
        val button get() = TextStyle(fontFamily = Tk.Serif, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
        val rowTitle get() = TextStyle(fontFamily = Tk.Serif, fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 21.sp)
        val tab get() = TextStyle(fontFamily = Tk.Serif, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 19.sp)
        val item get() = TextStyle(fontFamily = Tk.Serif, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, lineHeight = 19.sp)
        val aside get() = TextStyle(fontFamily = Tk.Serif, fontSize = 13.5.sp, fontWeight = FontWeight.Normal, fontStyle = Tk.AsideStyle, lineHeight = 20.sp)
        val body get() = TextStyle(fontFamily = Tk.Sans, fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 22.sp)
        val small get() = TextStyle(fontFamily = Tk.Num, fontSize = 13.sp, fontWeight = FontWeight.Bold, lineHeight = 16.sp)
        /** 小号大写标签：拉丁文 13% 字距全大写；中日韩 Medium + 0.5 字距（字号略大一点保证可读）。 */
        val caps get() = if (Tr.cjk) TextStyle(fontFamily = Tk.Sans, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp, lineHeight = 15.sp)
            else TextStyle(fontFamily = Tk.Sans, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.3.sp, lineHeight = 14.sp)
        val meta get() = TextStyle(fontFamily = Tk.Sans, fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp)
        val pill get() = TextStyle(fontFamily = Tk.Sans, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, lineHeight = 15.sp)
        val tabBar get() = TextStyle(fontFamily = Tk.Sans, fontSize = 10.5.sp, fontWeight = FontWeight.Medium, lineHeight = 12.sp)
        val hand get() = TextStyle(fontFamily = Tk.Hand, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
    }

    /** MaterialTheme 的字体表：标题、按钮走粗衬线，正文走无衬线。 */
    fun type() = Typography(
        displayLarge = T.sheetTitle, displayMedium = T.cover, displaySmall = T.display,
        headlineLarge = T.display, headlineMedium = T.screen, headlineSmall = T.section,
        titleLarge = T.section, titleMedium = T.rowTitle, titleSmall = T.rowTitle.copy(fontSize = 15.sp),
        bodyLarge = T.body, bodyMedium = T.body.copy(fontSize = 14.sp, lineHeight = 20.sp), bodySmall = T.meta.copy(fontWeight = FontWeight.Normal),
        labelLarge = T.tab, labelMedium = T.caps, labelSmall = T.tabBar
    )

    // ---- 间距（2 的倍数：4 7 10 12 14 16 18 20 24 26） ----
    object S {
        val margin = 20.dp
        val cardPad = 16.dp
        val sheetPad = 16.dp
        val cardGap = 14.dp
        val sectionGap = 26.dp
        val headToContent = 14.dp
        val buttonHeight = 56.dp
        val roundKey = 42.dp
        val rowHeight = 62.dp
        val tabHeight = 64.dp
    }

    // ---- 圆角 ----
    object R {
        val rowPlate = 6.dp
        val plate = 8.dp
        val heroPlate = 10.dp
        val note = 14.dp
        val sticker = 18.dp
        val sheet = 20.dp
        /** 输入框、点按高亮。 */
        val field = 12.dp
        val Card: Shape = RoundedCornerShape(sheet)
        val Sheet: Shape = RoundedCornerShape(sheet)
        val Sticker: Shape = RoundedCornerShape(sticker)
        val Note: Shape = RoundedCornerShape(note)
        /** 旧名：弹出的小块（菜单、提示）。按 note 的 14。 */
        val Bubble: Shape = RoundedCornerShape(note)
        val Field: Shape = RoundedCornerShape(field)
        val Pill: Shape = CircleShape
    }

    // ---- 阴影 / 描边 ----
    object E {
        val hairline = 1.dp
        val stickerEdge = 0.7.dp
        val pen = 1.5.dp
        val ring = 1.5.dp
        val plate = 4.dp
        val sticker = 10.dp
    }
}

// ================================================================
//  Butter Hatch 组件：纸、贴纸、盘子、钢笔画、波浪线、大写标签
// ================================================================

/** 贴纸：近白、18 圆角、一层暖色软阴影 + 0.7 墨色描边，可以歪几度。 */
fun Modifier.sticker(tilt: Float = 0f, shape: Shape = Tk.R.Sticker, alpha: Float = 1f): Modifier =
    this.rotate(tilt)
        .shadow((Tk.E.sticker.value * alpha).dp, shape, clip = false, ambientColor = Tk.ShadowWarm, spotColor = Tk.ShadowWarm)
        .clip(shape).background(Tk.P.sticker.copy(alpha = alpha)).border(Tk.E.stickerEdge, Tk.StickerEdge, shape)

@Composable
fun Sticker(modifier: Modifier = Modifier, tilt: Float = 0f, shape: Shape = Tk.R.Sticker, pad: Dp = Tk.S.cardPad, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.sticker(tilt, shape).padding(pad), content = content)
}

/** Sheet：比纸亮一档的面板，20 圆角、1 发丝边、没有阴影、从不倾斜。 */
fun Modifier.sheet(alpha: Float = 1f, shape: Shape = Tk.R.Sheet): Modifier =
    this.clip(shape).background(Tk.P.sheet.copy(alpha = alpha)).border(Tk.E.hairline, Tk.P.hairline.copy(alpha = alpha), shape)

/** 小号大写标签（日期、单位、计数）。 */
@Composable
fun CapsLabel(text: String, modifier: Modifier = Modifier, color: Color = Tk.P.secondary, align: TextAlign? = null, maxLines: Int = Int.MAX_VALUE) {
    Text(if (Tr.cjk) text else text.uppercase(Tr.locale()), modifier = modifier, color = color, style = Tk.T.caps, textAlign = align, maxLines = maxLines)
}

/** 斜体旁白。 */
@Composable
fun Aside(text: String, modifier: Modifier = Modifier, color: Color = Tk.P.secondary, size: TextUnit = 13.5.sp, align: TextAlign? = null, maxLines: Int = Int.MAX_VALUE) {
    Text(text, modifier = modifier, color = color, style = Tk.T.aside.copy(fontSize = size, lineHeight = (size.value * 1.45f).sp), textAlign = align, maxLines = maxLines)
}

/** 绿点 + 绿色大写标签：一屏里唯一的「活」信号。 */
@Composable
fun LiveDot(text: String, modifier: Modifier = Modifier, on: Boolean = true) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(if (on) Tk.P.green else Tk.P.faint))
        Spacer(Modifier.width(6.dp))
        CapsLabel(text, color = if (on) Tk.P.green else Tk.P.secondary, maxLines = 1)
    }
}

/** 波浪线：选中的唯一标记。振幅约 2、波长 9。 */
@Composable
fun Squiggle(width: Dp, modifier: Modifier = Modifier, color: Color = Tk.P.ink, stroke: Dp = 1.5.dp) {
    Canvas(modifier.size(width, 6.dp)) {
        val sw = stroke.toPx()
        val wl = 9.dp.toPx(); val amp = 2.dp.toPx(); val mid = size.height / 2
        val p = Path().apply {
            moveTo(sw / 2, mid)
            var x = sw / 2
            var up = true
            while (x < size.width - sw / 2) {
                val nx = (x + wl / 2).coerceAtMost(size.width - sw / 2)
                quadraticBezierTo((x + nx) / 2, if (up) mid - amp * 2 else mid + amp * 2, nx, mid)
                x = nx; up = !up
            }
        }
        drawPath(p, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** 文字页签：选中的粗衬线 + 波浪线，其余斜体灰字。 */
@Composable
fun TextTab(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clip(Tk.R.Field).clickable { onClick() }.padding(horizontal = 4.dp, vertical = 6.dp), horizontalAlignment = Alignment.Start) {
        // 中日韩字不做假斜体（比如语言名「简体中文」出现在外语界面里）
        val cjkText = label.any { it.code in 0x3000..0x9FFF || it.code in 0xAC00..0xD7AF }
        Text(label, style = if (selected) Tk.T.tab else Tk.T.tab.copy(fontWeight = FontWeight.Normal, fontStyle = if (cjkText) FontStyle.Normal else Tk.AsideStyle),
            color = if (selected) Tk.P.ink else Tk.P.secondary, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        if (selected) Squiggle(28.dp) else Spacer(Modifier.height(6.dp))
    }
}

/** 圆钥匙：近白圆 + 1.5 墨线，放头部操作。 */
@Composable
fun RoundKey(modifier: Modifier = Modifier, size: Dp = Tk.S.roundKey, bg: Color = Tk.P.sticker, edge: Color = Tk.P.ink, onClick: () -> Unit, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.size(size).clip(CircleShape).background(bg).border(Tk.E.ring, edge, CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center, content = content)
}

/** 书签丝带：挂在卡片顶边，标记「正在进行的那一个」。 */
@Composable
fun Ribbon(modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp, 38.dp)) {
        val w = size.width; val h = size.height
        fun shape(dx: Float, dy: Float) = Path().apply {
            moveTo(dx, dy); lineTo(w - 2.dp.toPx() + dx, dy); lineTo(w - 2.dp.toPx() + dx, h - 2.dp.toPx() + dy)
            lineTo((w - 2.dp.toPx()) / 2 + dx, h * 0.74f + dy); lineTo(dx, h - 2.dp.toPx() + dy); close()
        }
        drawPath(shape(2.dp.toPx(), 1.5.dp.toPx()), Tk.P.butter)
        drawPath(shape(0.8.dp.toPx(), 0f), Tk.P.ink, style = Stroke(1.6.dp.toPx(), join = StrokeJoin.Round))
    }
}

/** 步骤标记 / 勾选：done 墨色实心 + 纸色勾，now 黄油色，其余纸色描边。 */
@Composable
fun StepMark(done: Boolean, now: Boolean = false, size: Dp = 22.dp, enabled: Boolean = true) {
    Canvas(Modifier.size(size)) {
        val sw = 1.5.dp.toPx(); val r = this.size.minDimension / 2 - sw / 2
        when {
            done -> {
                drawCircle(Tk.P.ink, r + sw / 2)
                val w = this.size.width; val h = this.size.height
                val p = Path().apply { moveTo(w * 0.28f, h * 0.52f); lineTo(w * 0.44f, h * 0.68f); lineTo(w * 0.73f, h * 0.34f) }
                drawPath(p, Tk.P.paper, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            now -> { drawCircle(Tk.P.butter, r); drawCircle(Tk.P.ink, r, style = Stroke(sw)) }
            else -> { drawCircle(Tk.P.paper, r); drawCircle(if (enabled) Tk.P.ink else Tk.P.faint, r, style = Stroke(sw)) }
        }
    }
}

/**
 * 盘子：约 3:4 的小色块，代表一个「东西」。≥80 宽时有内框和斜体编号。
 */
@Composable
fun Plate(width: Dp, ground: Color, modifier: Modifier = Modifier, tilt: Float = 0f, serial: String? = null, content: @Composable BoxScope.() -> Unit = {}) {
    val h = width / 0.76f
    val r = when { width < 44.dp -> Tk.R.rowPlate; width < 120.dp -> Tk.R.plate; else -> Tk.R.heroPlate }
    val shape = RoundedCornerShape(r)
    Box(
        modifier.size(width, h).rotate(tilt)
            .shadow(if (width < 44.dp) 2.dp else Tk.E.plate, shape, clip = false, ambientColor = Tk.ShadowWarm, spotColor = Tk.ShadowWarm)
            .clip(shape).background(ground).border(0.7.dp, Tk.P.ink.copy(alpha = 0.14f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (width >= 80.dp) {
            Box(Modifier.matchParentSize().padding(6.dp).border(0.9.dp, (if (ground == Tk.P.plateDark) Tk.P.butter else Tk.P.ink).copy(alpha = 0.55f), RoundedCornerShape((r.value - 3f).coerceAtLeast(2f).dp)))
            if (serial != null) Text(serial, color = if (ground == Tk.P.plateDark) Tk.P.butter else Tk.P.warmInk,
                style = TextStyle(fontFamily = Tk.SerifLatin, fontStyle = FontStyle.Italic, fontSize = 10.5.sp), modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp))
        }
        content()
    }
}

/** 钢笔画题材。 */
enum class Doodle { SPROUT, MOON, CUP, CLOCK, HOURGLASS, BOOK, CHART, BRUSH, GRID, GEAR, PENCIL, PHONE, LEAF }

/**
 * 钢笔画：墨色 1.5–2 圆头线 + 背光一侧的斜线排线 + 错位的黄油色印块 + 一两个笔画星。
 * 坐标按 100×100 画布写。onDark = 画在暖黑盘子上（线用黄油色，物体填 #554E43）。
 */
@Composable
fun PenDoodle(kind: Doodle, size: Dp, modifier: Modifier = Modifier, spot: Boolean = true, garnish: Boolean = true, onDark: Boolean = false, fill: Color? = null) {
    Canvas(modifier.size(size)) { drawDoodle(kind, spot, garnish, onDark, fill) }
}

private class Pen(val ds: DrawScope, val u: Float, val ink: Color, val spotC: Color?, val fill: Color?) {
    fun p(build: Path.() -> Unit) = Path().apply(build)
    fun spot(path: Path) {
        val c = spotC ?: return
        ds.translate(3.5f * u, 3f * u) { drawPath(path, c) }
    }
    fun fillIn(path: Path) { fill?.let { ds.drawPath(path, it) } }
    fun line(path: Path, w: Float = 1.8f, twice: Boolean = false) {
        ds.drawPath(path, ink, style = Stroke(w * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (twice) ds.translate(0.9f * u, 0.6f * u) { drawPath(path, ink.copy(alpha = 0.45f), style = Stroke(w * 0.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
    }
    fun solid(path: Path) = ds.drawPath(path, ink)
    /** 斜线排线，只画在 clip 里、且只画 [from]..[to] 这段 x（背光一侧）。 */
    fun hatch(clip: Path, from: Float = 0f, to: Float = 100f, vertical: Boolean = false) {
        ds.clipPath(clip) {
            clipRect(from * u, 0f, to * u, 100f * u) {
                var x = -100f
                while (x < 200f) {
                    if (vertical) drawLine(ink, Offset(x * u, 0f), Offset(x * u, 100f * u), 0.95f * u)
                    else drawLine(ink, Offset(x * u, 100f * u), Offset((x + 65f) * u, 0f), 0.95f * u)
                    x += 4.2f
                }
            }
        }
    }
    fun sparkle(x: Float, y: Float, r: Float) {
        for (i in 0 until 4) {
            val a = Math.PI * i / 4
            val dx = (Math.cos(a) * r).toFloat(); val dy = (Math.sin(a) * r).toFloat()
            ds.drawLine(ink, Offset((x - dx) * u, (y - dy) * u), Offset((x + dx) * u, (y + dy) * u), (if (i % 2 == 0) 1.5f else 1.0f) * u, StrokeCap.Round)
        }
    }
    fun dots(vararg xy: Float) { var i = 0; while (i + 1 < xy.size) { ds.drawCircle(ink, 1.3f * u, Offset(xy[i] * u, xy[i + 1] * u)); i += 2 } }
    fun circle(cx: Float, cy: Float, r: Float) = p { addOval(Rect(Offset(cx * u, cy * u), r * u)) }
    fun rrect(l: Float, t: Float, r: Float, b: Float, rad: Float) = p { addRoundRect(RoundRect(l * u, t * u, r * u, b * u, CornerRadius(rad * u))) }
}

private fun DrawScope.drawDoodle(kind: Doodle, spot: Boolean, garnish: Boolean, onDark: Boolean, fill: Color?) {
    val u = size.minDimension / 100f
    val ink = if (onDark) Tk.P.butter else Tk.P.ink
    val k = Pen(this, u, ink, if (spot && !onDark) Tk.P.butter else null, fill ?: if (onDark) Color(0xFF554E43) else null)
    with(k) {
        when (kind) {
            Doodle.SPROUT -> {
                val pot = p { moveTo(30f * u, 60f * u); lineTo(70f * u, 60f * u); lineTo(64f * u, 90f * u); lineTo(36f * u, 90f * u); close() }
                val rim = rrect(26f, 54f, 74f, 63f, 2.5f)
                spot(pot); fillIn(pot); fillIn(rim)
                hatch(pot, 52f, 100f)
                line(pot, twice = true); line(rim)
                line(p { moveTo(50f * u, 54f * u); cubicTo(50f * u, 46f * u, 49f * u, 40f * u, 50f * u, 30f * u) }, 1.9f)
                val l = p { moveTo(50f * u, 44f * u); cubicTo(46f * u, 33f * u, 36f * u, 29f * u, 26f * u, 32f * u); cubicTo(29f * u, 42f * u, 39f * u, 47f * u, 50f * u, 44f * u); close() }
                val r = p { moveTo(50f * u, 36f * u); cubicTo(54f * u, 24f * u, 64f * u, 18f * u, 75f * u, 21f * u); cubicTo(72f * u, 32f * u, 62f * u, 38f * u, 50f * u, 36f * u); close() }
                solid(l); fillIn(r); line(r)
                line(p { moveTo(52f * u, 35f * u); lineTo(68f * u, 25f * u) }, 1.0f)
                if (garnish) { sparkle(82f, 44f, 5f); dots(16f, 50f, 20f, 44f, 14f, 40f) }
            }
            Doodle.MOON -> {
                val c1 = circle(48f, 52f, 31f); val c2 = circle(62f, 40f, 26f)
                val moon = Path().apply { op(c1, c2, PathOperation.Difference) }
                spot(moon); fillIn(moon)
                hatch(moon, 0f, 40f)
                line(moon, 1.9f, twice = true)
                if (garnish) { sparkle(76f, 74f, 6f); sparkle(84f, 22f, 4f); dots(66f, 86f, 72f, 90f, 60f, 92f) }
            }
            Doodle.CUP -> {
                val body = p { moveTo(20f * u, 44f * u); lineTo(70f * u, 44f * u); lineTo(66f * u, 76f * u); quadraticBezierTo(64f * u, 84f * u, 56f * u, 84f * u); lineTo(34f * u, 84f * u); quadraticBezierTo(26f * u, 84f * u, 24f * u, 76f * u); close() }
                spot(body); fillIn(body)
                hatch(body, 52f, 100f)
                line(body, twice = true)
                line(p { moveTo(69f * u, 52f * u); cubicTo(86f * u, 50f * u, 86f * u, 72f * u, 66f * u, 70f * u) })
                line(p { moveTo(12f * u, 90f * u); lineTo(80f * u, 90f * u) })
                for (x in listOf(34f, 45f, 56f)) line(p { moveTo(x * u, 38f * u); cubicTo((x - 5f) * u, 32f * u, (x + 5f) * u, 26f * u, x * u, 18f * u) }, 1.4f)
                if (garnish) { sparkle(84f, 28f, 5f); dots(12f, 30f, 16f, 24f) }
            }
            Doodle.CLOCK -> {
                val face = circle(50f, 54f, 31f)
                spot(face); fillIn(face)
                hatch(face, 64f, 100f)
                line(face, 1.9f, twice = true)
                line(p { moveTo(50f * u, 54f * u); lineTo(50f * u, 34f * u) }, 2f)
                line(p { moveTo(50f * u, 54f * u); lineTo(64f * u, 61f * u) }, 2f)
                for (a in 0 until 4) { val ang = Math.PI / 2 * a; val x = 50f + 25f * Math.cos(ang).toFloat(); val y = 54f + 25f * Math.sin(ang).toFloat(); dots(x, y) }
                solid(p { addArc(Rect(Offset(26f * u, 24f * u), 10f * u), 180f, 180f); close() })
                solid(p { addArc(Rect(Offset(74f * u, 24f * u), 10f * u), 180f, 180f); close() })
                line(p { moveTo(30f * u, 82f * u); lineTo(24f * u, 92f * u) }); line(p { moveTo(70f * u, 82f * u); lineTo(76f * u, 92f * u) })
                if (garnish) { sparkle(88f, 52f, 5f); dots(10f, 50f, 12f, 58f) }
            }
            Doodle.HOURGLASS -> {
                val glass = p {
                    moveTo(32f * u, 18f * u); lineTo(68f * u, 18f * u)
                    cubicTo(68f * u, 38f * u, 54f * u, 44f * u, 54f * u, 52f * u); cubicTo(54f * u, 60f * u, 68f * u, 66f * u, 68f * u, 86f * u)
                    lineTo(32f * u, 86f * u)
                    cubicTo(32f * u, 66f * u, 46f * u, 60f * u, 46f * u, 52f * u); cubicTo(46f * u, 44f * u, 32f * u, 38f * u, 32f * u, 18f * u); close()
                }
                spot(glass); fillIn(glass)
                val sand = p { moveTo(36f * u, 84f * u); quadraticBezierTo(50f * u, 64f * u, 64f * u, 84f * u); close() }
                solid(sand)
                solid(p { moveTo(40f * u, 30f * u); lineTo(60f * u, 30f * u); quadraticBezierTo(56f * u, 40f * u, 50f * u, 44f * u); quadraticBezierTo(44f * u, 40f * u, 40f * u, 30f * u); close() })
                line(p { moveTo(50f * u, 46f * u); lineTo(50f * u, 70f * u) }, 1.0f)
                line(glass, twice = true)
                line(p { moveTo(24f * u, 16f * u); lineTo(76f * u, 16f * u) }, 2.2f)
                line(p { moveTo(24f * u, 88f * u); lineTo(76f * u, 88f * u) }, 2.2f)
                if (garnish) { sparkle(86f, 40f, 5f); dots(14f, 60f, 12f, 68f, 18f, 66f) }
            }
            Doodle.BOOK -> {
                val left = p { moveTo(50f * u, 34f * u); quadraticBezierTo(32f * u, 26f * u, 12f * u, 30f * u); lineTo(12f * u, 78f * u); quadraticBezierTo(32f * u, 74f * u, 50f * u, 82f * u); close() }
                val right = p { moveTo(50f * u, 34f * u); quadraticBezierTo(68f * u, 26f * u, 88f * u, 30f * u); lineTo(88f * u, 78f * u); quadraticBezierTo(68f * u, 74f * u, 50f * u, 82f * u); close() }
                spot(right); fillIn(left); fillIn(right)
                hatch(left, 0f, 100f)
                line(left, twice = true); line(right, twice = true)
                for (i in 0 until 4) line(p { moveTo(58f * u, (42f + i * 8f) * u); quadraticBezierTo(70f * u, (38f + i * 8f) * u, 80f * u, (40f + i * 8f) * u) }, 1.1f)
                if (garnish) { sparkle(50f, 16f, 5f); dots(22f, 18f, 28f, 14f) }
            }
            Doodle.CHART -> {
                val b1 = rrect(18f, 52f, 32f, 86f, 7f); val b2 = rrect(43f, 30f, 57f, 86f, 7f); val b3 = rrect(68f, 62f, 82f, 86f, 7f)
                spot(b2); fillIn(b1); fillIn(b2); fillIn(b3)
                solid(b1); line(b2, twice = true); hatch(b3); line(b3)
                line(p { moveTo(10f * u, 88f * u); lineTo(90f * u, 88f * u) }, 1.4f)
                if (garnish) { sparkle(72f, 26f, 6f); dots(84f, 42f, 88f, 36f) }
            }
            Doodle.BRUSH -> {
                val pal = p {
                    moveTo(50f * u, 20f * u); cubicTo(78f * u, 20f * u, 92f * u, 40f * u, 88f * u, 58f * u)
                    cubicTo(84f * u, 74f * u, 66f * u, 70f * u, 60f * u, 78f * u); cubicTo(54f * u, 88f * u, 22f * u, 86f * u, 14f * u, 64f * u)
                    cubicTo(6f * u, 40f * u, 26f * u, 20f * u, 50f * u, 20f * u); close()
                }
                spot(pal); fillIn(pal)
                line(pal, 1.9f, twice = true)
                solid(circle(34f, 40f, 6f)); line(circle(54f, 34f, 6f)); hatch(circle(72f, 46f, 6.5f)); line(circle(72f, 46f, 6.5f))
                line(circle(32f, 62f, 5f))
                if (garnish) { sparkle(88f, 18f, 5f); dots(10f, 24f, 16f, 18f) }
            }
            Doodle.GRID -> {
                val a = rrect(16f, 16f, 46f, 46f, 8f); val b = rrect(54f, 16f, 84f, 46f, 8f); val c = rrect(16f, 54f, 46f, 84f, 8f); val d = rrect(54f, 54f, 84f, 84f, 8f)
                spot(b); fillIn(a); fillIn(b); fillIn(d)
                solid(c); line(a, twice = true); line(b); hatch(d); line(d)
                if (garnish) { sparkle(92f, 8f, 4f) }
            }
            Doodle.GEAR -> {
                val g = Path()
                val teeth = 8
                for (i in 0 until teeth * 4) {
                    val a = Math.PI * 2 * i / (teeth * 4) - Math.PI / 2
                    val r = if ((i % 4) == 1 || (i % 4) == 2) 36f else 28f
                    val x = (50f + r * Math.cos(a).toFloat()) * u; val y = (52f + r * Math.sin(a).toFloat()) * u
                    if (i == 0) g.moveTo(x, y) else g.lineTo(x, y)
                }
                g.close()
                spot(g); fillIn(g)
                hatch(g, 62f, 100f)
                line(g, 1.7f, twice = true)
                val hole = circle(50f, 52f, 10f)
                drawPath(hole, Tk.P.paper.copy(alpha = if (fill != null || onDark) 1f else 0.0f))
                line(hole)
                if (garnish) { sparkle(88f, 16f, 5f); dots(12f, 88f, 18f, 92f) }
            }
            Doodle.PENCIL -> {
                rotateDraw(38f, Offset(50f * u, 50f * u)) {
                    val body = rrect(40f, 14f, 60f, 72f, 2f)
                    val tip = p { moveTo(40f * u, 72f * u); lineTo(60f * u, 72f * u); lineTo(50f * u, 92f * u); close() }
                    spot(body); fillIn(body); fillIn(tip)
                    hatch(body, 52f, 60f, vertical = true)
                    line(body, twice = true); line(tip)
                    solid(p { moveTo(46f * u, 84f * u); lineTo(54f * u, 84f * u); lineTo(50f * u, 92f * u); close() })
                    line(p { moveTo(40f * u, 24f * u); lineTo(60f * u, 24f * u) })
                }
                if (garnish) { sparkle(20f, 22f, 5f); dots(16f, 74f, 22f, 80f) }
            }
            Doodle.PHONE -> {
                val body = rrect(30f, 12f, 70f, 88f, 9f)
                spot(body); fillIn(body)
                line(body, 1.9f, twice = true)
                val screen = rrect(36f, 22f, 64f, 74f, 3f)
                hatch(screen); line(screen, 1.1f)
                line(p { moveTo(45f * u, 81f * u); lineTo(55f * u, 81f * u) })
                if (garnish) { sparkle(84f, 26f, 5f); dots(14f, 60f, 18f, 66f) }
            }
            Doodle.LEAF -> {
                val leaf = p { moveTo(20f * u, 82f * u); cubicTo(16f * u, 40f * u, 50f * u, 16f * u, 86f * u, 16f * u); cubicTo(86f * u, 54f * u, 60f * u, 86f * u, 20f * u, 82f * u); close() }
                spot(leaf); fillIn(leaf)
                hatch(leaf, 0f, 46f)
                line(leaf, 1.9f, twice = true)
                line(p { moveTo(14f * u, 90f * u); quadraticBezierTo(50f * u, 56f * u, 78f * u, 26f * u) }, 1.5f)
                if (garnish) { sparkle(30f, 22f, 5f); dots(80f, 70f, 86f, 76f) }
            }
        }
    }
}

/** 页面大标题：粗衬线（中日韩用粗黑体）+ 右边一张歪着的钢笔小画。 */
@Composable
fun PageTitle(text: String, doodle: Doodle? = null, modifier: Modifier = Modifier, sub: String? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(text, style = Tk.T.display, color = Tk.P.ink)
            if (sub != null) Aside(sub, Modifier.padding(top = 4.dp))
        }
        if (doodle != null) PenDoodle(doodle, 58.dp, Modifier.padding(start = 10.dp).rotate(-8f))
    }
}

/** 小节标题：粗衬线 20 + 同基线右侧的大写标签。 */
@Composable
fun SectionHead(text: String, modifier: Modifier = Modifier, caps: String? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Text(text, style = Tk.T.section, color = Tk.P.ink, modifier = Modifier.weight(1f))
        if (caps != null) CapsLabel(caps, Modifier.padding(start = 10.dp, bottom = 3.dp), maxLines = 1)
    }
}

/** 数字条：上下两根发丝线，三栏数字（粗衬线）+ 大写标签，栏间 1×36 竖线。 */
@Composable
fun FigureStrip(items: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(Tk.E.hairline).background(Tk.P.hairline))
        Row(Modifier.fillMaxWidth().padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            items.forEachIndexed { i, (v, l) ->
                if (i > 0) Box(Modifier.size(1.dp, 36.dp).background(Tk.P.hairline))
                Column(Modifier.weight(1f).padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(v, style = Tk.T.figure, color = Tk.P.ink, maxLines = 1)
                    Spacer(Modifier.height(5.dp))
                    CapsLabel(l, align = TextAlign.Center, maxLines = 2)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(Tk.E.hairline).background(Tk.P.hairline))
    }
}

/** 发丝分隔线。 */
@Composable
fun Hairline(modifier: Modifier = Modifier) { Box(modifier.fillMaxWidth().height(Tk.E.hairline).background(Tk.P.hairline)) }
