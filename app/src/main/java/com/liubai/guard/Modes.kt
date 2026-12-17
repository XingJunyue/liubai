package com.liubai.guard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

// ---------------- 通用小组件 ----------------

/** 分页 / 选项：DESIGN.md 的文字页签。放不下就换行，不裁切。 */
@Composable
fun Segments(options: List<String>, sel: Int, onSel: (Int) -> Unit) {
    FlowRowLite {
        options.forEachIndexed { i, t -> TextTab(t, i == sel, Modifier.padding(end = 16.dp)) { onSel(i) } }
    }
}

@Composable
fun SectionTitle(t: String, sub: String? = null) {
    Text(t, style = Tk.T.section, color = C.Ink, modifier = Modifier.padding(top = 26.dp))
    if (sub != null) Aside(sub, Modifier.padding(top = 3.dp, bottom = 10.dp), size = 13.sp)
    else Spacer(Modifier.height(10.dp))
}

@Composable
fun StepSlider(label: String, value: Int, range: IntRange, step: Int, unit: String, fmt: (Int) -> String = { "$it" }, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.Bottom) {
        CapsLabel(label, Modifier.weight(1f))
        Text(fmt(value), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = Tk.Num, color = C.Clay)
        if (unit.isNotEmpty()) Text(" $unit", fontSize = 13.sp, color = C.Soft, modifier = Modifier.padding(bottom = 2.dp))
    }
    Slider(
        value = value.toFloat(),
        onValueChange = { onChange(((Math.round(it / step) * step).coerceIn(range.first, range.last))) },
        valueRange = range.first.toFloat()..range.last.toFloat(),
        colors = SliderDefaults.colors(thumbColor = C.Clay, activeTrackColor = C.Clay, inactiveTrackColor = C.Track)
    )
}

/** 自由时长：点数字直接输入任意分钟数（至少 1），两边的 −/+ 每次加减 1；不设上限。 */
@Composable
fun FreeMinutes(label: String, value: Int, onChange: (Int) -> Unit) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 14.sp, color = C.Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text("−", fontSize = 22.sp, color = C.Clay, modifier = Modifier.clip(CircleShape).clickable { if (value > 1) onChange(value - 1) }.padding(horizontal = 14.dp, vertical = 4.dp))
        BasicTextField(
            value = text,
            onValueChange = { t ->
                val d = t.filter { it.isDigit() }.take(6)
                text = d
                d.toIntOrNull()?.let { if (it >= 1) onChange(it) }
            },
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
            textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = Tk.Num, color = C.Clay, textAlign = androidx.compose.ui.text.style.TextAlign.Center),
            modifier = Modifier.width(76.dp).drawBehind { drawLine(C.Ink, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(size.width, size.height), 1.5.dp.toPx()) }.padding(vertical = 6.dp)
        )
        Text("+", fontSize = 22.sp, color = C.Clay, modifier = Modifier.clip(CircleShape).clickable { onChange(value + 1) }.padding(horizontal = 14.dp, vertical = 4.dp))
        Text(tr("分钟"), fontSize = 13.sp, color = C.Soft)
    }
}

/** 说明小便签：发丝边的 14 圆角块，斜体字；warm = 提醒，前面一颗黄油色「当前」标记。 */
@Composable
fun Note(t: String, warm: Boolean = false) {
    Row(
        Modifier.padding(top = 14.dp).fillMaxWidth().clip(Tk.R.Note).border(Tk.E.hairline, if (warm) Tk.P.ink.copy(alpha = 0.5f) else C.Hair, Tk.R.Note)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        if (warm) { Box(Modifier.padding(top = 5.dp).size(9.dp).clip(CircleShape).background(Tk.P.butter).border(1.dp, Tk.P.ink, CircleShape)); Spacer(Modifier.width(10.dp)) }
        Text(t, fontSize = 13.5.sp, color = if (warm) C.Ink else C.ClayDeep, lineHeight = 21.sp, fontFamily = Tk.Serif, fontStyle = Tk.AsideStyle)
    }
}

@Composable
fun Toggle(label: String, sub: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = Tk.T.rowTitle, color = C.Ink)
            Aside(sub, size = 12.5.sp)
        }
        Switch(on, onChange, colors = LiubaiSwitch())
    }
}

/** 开关：开 = 墨色轨道 + 纸色圆钮；关 = 纸色轨道 + 墨线边。 */
@Composable
fun LiubaiSwitch() = SwitchDefaults.colors(
    checkedTrackColor = C.Clay, checkedThumbColor = Tk.P.paper, checkedBorderColor = C.Clay,
    uncheckedTrackColor = Tk.P.paper, uncheckedThumbColor = Tk.P.secondary, uncheckedBorderColor = Tk.P.secondary
)

// ---------------- 守护方式（编辑面板里用） ----------------

/** 每日额度那块的全部模式。返回值通过 onChange 回传。 */
@Composable
fun ModeEditor(x: Extra, onChange: (Extra) -> Unit) {
    SectionTitle(tr("守护方式"), tr("都会同时受上面的每日额度约束，「完全不开」除外"))
    Segments(Extra.MODES, x.mode) { onChange(x.copy(mode = it)) }
    when (x.mode) {
        0 -> Note(tr("一天累计用满就休息，最简单。"))
        1 -> {
            StepSlider(tr("从"), x.from, 0..(23 * 60 + 30), 30, "", { Rules.clock(it) }) { onChange(x.copy(from = it, to = maxOf(x.to, it + 30))) }
            StepSlider(tr("到"), x.to, 30..(24 * 60), 30, "", { if (it == 1440) "24:00" else Rules.clock(it) }) { onChange(x.copy(to = it, from = minOf(x.from, it - 30))) }
            Note(tr("只在 {0}–{1} 开放，其他时间打开会直接回桌面。", Rules.clock(x.from), if (x.to == 1440) "24:00" else Rules.clock(x.to)))
        }
        2 -> {
            StepSlider(tr("每次最多"), x.session, 5..60, 5, tr("分钟")) { onChange(x.copy(session = it)) }
            StepSlider(tr("用满后歇"), x.cool, 5..120, 5, tr("分钟")) { onChange(x.copy(cool = it)) }
            Note(tr("连续刷 {0} 分钟就停，歇 {1} 分钟再开。中途离开超过 1 分钟算新的一次。", x.session, x.cool))
        }
        3 -> Note(tr("今天起完全不开放。想改回来要等明天 0:00。"), warm = true)
    }
    SectionTitle(tr("打开前停一下"), tr("打开前先跟着呼吸几秒，打断「手比脑子快」"))
    Segments(listOf(tr("不停"), tr("5 秒"), tr("15 秒"), tr("30 秒")), listOf(0, 5, 15, 30).indexOf(x.delay).coerceAtLeast(0)) {
        onChange(x.copy(delay = listOf(0, 5, 15, 30)[it]))
    }
    Toggle(tr("剩 5 分钟提醒"), tr("快用完时轻轻提醒一下，别被突然弹走"), x.warn) { onChange(x.copy(warn = it)) }
    var more by remember { mutableStateOf(x.grow || x.opens > 0 || x.ask || x.again > 0) }
    Text(
        if (more) tr("收起") else tr("更多方式"), fontSize = 13.sp, color = C.Soft,
        modifier = Modifier.padding(top = 12.dp).clip(Tk.R.Field).clickable { more = !more }.padding(vertical = 6.dp)
    )
    if (more) {
        Toggle(tr("越开越慢"), tr("今天每打开一次，多停 5 秒，最多 60 秒"), x.grow) { onChange(x.copy(grow = it, delay = if (it && x.delay == 0) 5 else x.delay)) }
        SectionTitle(tr("每天最多打开几次"), tr("到了次数今天就不再开放"))
        Segments(listOf(tr("不限"), tr("3 次"), tr("5 次"), tr("10 次"), tr("20 次")), listOf(0, 3, 5, 10, 20).indexOf(x.opens).coerceAtLeast(0)) {
            onChange(x.copy(opens = listOf(0, 3, 5, 10, 20)[it]))
        }
        Toggle(tr("打开前问一句"), tr("「现在想做什么」，选完再进去"), x.ask) { onChange(x.copy(ask = it)) }
        SectionTitle(tr("刷久了再问一次"), tr("连续用满这么久，轻轻问一句还要不要继续"))
        Segments(listOf(tr("不问"), tr("5 分"), tr("10 分"), tr("20 分")), listOf(0, 5, 10, 20).indexOf(x.again).coerceAtLeast(0)) {
            onChange(x.copy(again = listOf(0, 5, 10, 20)[it]))
        }
    }
}

// ---------------- 分组额度 ----------------

@Composable
fun GroupsScreen() {
    val c = LocalContext.current
    var tick by remember { mutableStateOf(0) }
    var editing by remember { mutableStateOf<Group?>(null) }
    Every(5000) { tick++ }
    val active = remember(tick, editing) { Store.groupsActive(c) }
    val desired = remember(tick, editing) { Store.groupsDesired(c).associateBy { it.id } }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            Spacer(Modifier.height(8.dp))
            PageTitle(tr("分组额度"), Doodle.HOURGLASS)
            Text(tr("几个应用共用一份时间，比如抖音、快手、小红书一天一共 1 小时。"), fontSize = 14.sp, color = C.Soft, fontFamily = Tk.Serif, fontStyle = Tk.AsideStyle, lineHeight = 21.sp, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(16.dp))
            if (active.isEmpty()) {
                // 空状态：一张微微歪着的便签
                Box(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Sticker(Modifier.fillMaxWidth().padding(end = 24.dp), tilt = -1.4f, shape = Tk.R.Note, pad = 18.dp) {
                        CapsLabel(tr("还没有分组"))
                        Text(tr("把同一类应用放一起，换着刷也逃不掉。"), style = Tk.T.hand.copy(fontSize = 16.sp, lineHeight = 22.sp), color = C.Ink, modifier = Modifier.padding(top = 8.dp))
                        Squiggle(76.dp, Modifier.padding(top = 6.dp))
                    }
                    PenDoodle(Doodle.PENCIL, 64.dp, Modifier.align(Alignment.TopEnd).offset(y = (-14).dp), garnish = false)
                }
            }
            active.forEachIndexed { gi, g ->
                val usedMin = remember(tick, g) { (g.pkgs.sumOf { Store.usedMs(c, it) } / 60_000L).toInt() }
                val d = desired[g.id]
                if (gi > 0) Hairline(Modifier.padding(start = 54.dp))
                Row(Modifier.fillMaxWidth().clip(Tk.R.Field).clickable { editing = d ?: g }.padding(vertical = 12.dp)) {
                Plate(40.dp, Tk.plate(gi + 1), Modifier.padding(top = 2.dp)) { PenDoodle(Doodle.HOURGLASS, 28.dp, spot = false, garnish = false, fill = Tk.P.sheet) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(g.name, style = Tk.T.rowTitle, color = C.Ink, modifier = Modifier.weight(1f))
                        Text(tr("{0} / {1} 分钟", usedMin.coerceAtMost(g.min), g.min), style = Tk.T.meta, color = C.Soft)
                    }
                    Row(Modifier.padding(top = 10.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (p in g.pkgs.take(7)) AppIcon(Apps.info(c, p), 30.dp)
                        if (g.pkgs.size > 7) Text("+${g.pkgs.size - 7}", fontSize = 12.sp, color = C.Faint, modifier = Modifier.align(Alignment.CenterVertically))
                    }
                    SoftBar(if (g.min <= 0) 1f else usedMin.toFloat() / g.min, usedMin >= g.min)
                    when {
                        d == null -> Chip(tr("明天起解散"), warm = true)
                        d.min != g.min -> Chip(tr("明天起 {0} 分钟", d.min), warm = true)
                    }
                }
                }
            }
            Spacer(Modifier.height(110.dp))
        }
        Box(
            Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(22.dp)
                .shadow(Tk.E.sticker, Tk.R.Pill, ambientColor = Tk.ShadowWarm, spotColor = Tk.ShadowWarm).clip(Tk.R.Pill).background(C.Clay)
                .clickable { editing = Group("g" + System.currentTimeMillis(), tr("短视频"), emptyList(), 60) }
                .padding(horizontal = 22.dp, vertical = 16.dp)
        ) { Text(tr("＋ 新建分组"), color = C.OnInk, style = Tk.T.button, fontSize = 16.sp) }
    }
    editing?.let { g -> GroupSheet(g) { editing = null; tick++ } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSheet(start: Group, onClose: () -> Unit) {
    val c = LocalContext.current
    val isNew = Store.groupsDesired(c).none { it.id == start.id } && Store.groupsActive(c).none { it.id == start.id }
    var name by remember { mutableStateOf(start.name) }
    var min by remember { mutableStateOf(start.min) }
    val sel = remember { mutableStateListOf<String>().apply { addAll(start.pkgs) } }
    var apps by remember { mutableStateOf<List<AppInfo>?>(null) }
    LaunchedEffect(Unit) { apps = withContext(Dispatchers.IO) { Apps.launchable(c) } }
    var q by remember { mutableStateOf("") }
    val todayMin = remember { Store.groupsActive(c).firstOrNull { it.id == start.id }?.min }
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = C.Card) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp).navigationBarsPadding()) {
            Text(if (isNew) tr("新建分组") else tr("编辑分组"), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = Tk.Serif, color = C.Ink)
            LineField(name, { name = it.take(12) }, tr("分组名字"), Modifier.padding(top = 8.dp), size = 18.sp)
            StepSlider(tr("一天一共"), min, 5..240, 5, tr("分钟")) { min = it }
            Text(tr("选应用（已选 {0}）", sel.size), fontSize = 13.sp, color = C.Soft, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
            AppSearchBox(q, { q = it }, Modifier.padding(bottom = 4.dp))
            val list = apps?.let { l -> l.filter { it.matches(q) }.sortedBy { if (it.pkg in start.pkgs) 0 else 1 } }
            Box(Modifier.fillMaxWidth().height(260.dp)) {
                if (list == null) CircularProgressIndicator(color = C.Clay, modifier = Modifier.align(Alignment.Center))
                else LazyColumn {
                    items(list, key = { it.pkg }) { a ->
                        val on = a.pkg in sel
                        Row(
                            Modifier.fillMaxWidth().clickable { if (on) sel.remove(a.pkg) else sel.add(a.pkg) }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIcon(a, 34.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(a.label, fontSize = 15.sp, color = C.Ink, modifier = Modifier.weight(1f))
                            Box(
                                Modifier.size(22.dp).clip(CircleShape)
                                    .then(if (on) Modifier.background(C.Clay) else Modifier.border(2.dp, C.Placeholder, CircleShape)),
                                contentAlignment = Alignment.Center
                            ) { if (on) Text("✓", color = C.OnInk, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            val t = todayMin
            Note(
                when {
                    t == null -> tr("保存后立刻生效。")
                    min < t -> tr("调低马上生效，今天就按 {0} 分钟。", min)
                    min > t -> tr("调高要等明天 0:00，今天仍按 {0} 分钟。", t)
                    else -> tr("加应用马上生效；移出应用、解散要等明天 0:00。")
                }
            )
            Spacer(Modifier.height(14.dp))
            PrimaryButton(tr("保存"), enabled = sel.isNotEmpty() && name.isNotBlank()) {
                val d = Store.groupsDesired(c).filter { it.id != start.id } + Group(start.id, name.trim(), sel.toList(), min)
                Store.setGroupsDesired(c, d); Widgets.updateAll(c); onClose()
            }
            if (!isNew) Text(
                tr("解散这个分组（明天生效）"), color = C.Soft, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp).clip(Tk.R.Field).clickable {
                    Store.setGroupsDesired(c, Store.groupsDesired(c).filter { it.id != start.id }); onClose()
                }.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}

// ---------------- 睡前锁定 ----------------

@Composable
fun BedScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(8.dp))
        PageTitle(tr("睡眠守护"), Doodle.MOON)
        Spacer(Modifier.height(16.dp))
        BedCard()
    }
}

/** 一段睡眠守护显示的名字。 */
fun bedLabel(b: Bed): String = if (b.id == Bed.MAIN) tr("睡前") else b.name.ifBlank { tr("睡眠") }

/** 睡眠守护的设置卡片（睡前 + 自己加的午睡等），「时段」页里也用它。 */
@Composable
fun BedCard() {
    val c = LocalContext.current
    var today by remember { mutableStateOf(Store.bedsActive(c)) }
    val want = remember { mutableStateListOf<Bed>().apply { addAll(Store.bedsDesired(c)) } }
    var saved by remember { mutableStateOf<String?>(null) }

    Column {
        Text(tr("到点后，所有守护中的应用和分组都不开放。除了睡前，还能加午睡等别的时段，每段单独设时间和星期。"), fontSize = 13.sp, color = C.Soft, lineHeight = 20.sp, modifier = Modifier.padding(bottom = 12.dp))
        for (i in want.indices) {
            val b = want[i]
            val act = today.firstOrNull { it.id == b.id }
            SoftCard(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                if (b.id == Bed.MAIN) Text(tr("睡前"), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = Tk.Serif, color = C.Ink)
                else Box(Modifier.fillMaxWidth().clip(Tk.R.Field).background(C.Sand).padding(horizontal = 14.dp, vertical = 12.dp)) {
                    if (b.name.isEmpty()) Text(tr("名字，比如 午睡"), fontSize = 14.sp, color = C.Faint)
                    BasicTextField(b.name, { want[i] = want[i].copy(name = it.take(12)); saved = null }, singleLine = true,
                        textStyle = TextStyle(fontSize = 14.sp, color = C.Ink), modifier = Modifier.fillMaxWidth())
                }
                Toggle(if (b.id == Bed.MAIN) tr("开启睡前锁定") else tr("开启这段"),
                    if (act?.on == true) tr("今天在执行：{0}–{1}", Rules.clock(act.from), Rules.clock(act.to)) else tr("今天还没开启"), b.on) {
                    want[i] = want[i].copy(on = it); saved = null
                }
                if (b.on) {
                    StepSlider(tr("几点开始"), b.from, 0..(23 * 60 + 45), 15, "", { Rules.clock(it) }) { want[i] = want[i].copy(from = it); saved = null }
                    StepSlider(tr("几点结束"), b.to, 0..(23 * 60 + 45), 15, "", { Rules.clock(it) }) { want[i] = want[i].copy(to = it); saved = null }
                    DayPicker(b.days) { want[i] = want[i].copy(days = it); saved = null }
                }
                if (b.id != Bed.MAIN) Text(tr("删除（明天生效）"), color = C.Soft, fontSize = 14.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp).clickable { want.removeAt(i); saved = null }.padding(10.dp))
            }
        }
        Text(tr("＋ 加一段，比如午睡"), fontSize = 14.sp, color = C.ClayDeep, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp).clip(Tk.R.Field).clickable {
                want.add(Bed(on = true, from = 12 * 60 + 30, to = 14 * 60, id = "b" + System.currentTimeMillis(), name = tr("午睡"))); saved = null
            }.padding(vertical = 8.dp, horizontal = 4.dp))
        Note(tr("今天只能更严：开启、新加一段、提前开始、推迟结束、多选星期立刻生效；关闭、缩短、删除要等明天 0:00。"))
        Spacer(Modifier.height(14.dp))
        val ok = want.all { !it.on || (it.from != it.to && it.days.isNotEmpty()) }
        PrimaryButton(tr("保存"), enabled = ok) {
            val w = want.map { it.copy(name = it.name.trim()) }
            val eff = Store.setBeds(c, w)
            today = eff
            saved = if (eff == w) tr("已生效") else tr("已保存，放宽的部分明天 0:00 生效")
            Widgets.updateAll(c)
        }
        saved?.let { Text(it, fontSize = 13.sp, color = C.SageInk, modifier = Modifier.padding(top = 10.dp).align(Alignment.CenterHorizontally)) }
    }
}
