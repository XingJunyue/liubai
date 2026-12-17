package com.liubai.guard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private class Week(
    val days: List<Pair<String, Int>>,      // 标签, 分钟（守护应用合计）
    val perApp: List<Pair<String, Int>>,    // 包名, 本周分钟
    val total: Int, val prev: Int, val okDays: Int, val limit: Int
)

private fun load(c: android.content.Context): Week {
    val pkgs = Store.desired(c).keys + Store.active(c).keys
    val limit = Store.desired(c).values.sum()
    val fmt = SimpleDateFormat("E", Tr.locale())
    val days = ArrayList<Pair<String, Int>>()
    val per = HashMap<String, Long>()
    var ok = 0
    for (i in 6 downTo 0) {
        val s = Usage.dayStart(i); val e = Usage.dayStart(i - 1)
        val m = Usage.range(c, s, e)
        var sum = 0L
        for (p in pkgs) { val v = m[p] ?: 0L; sum += v; per[p] = (per[p] ?: 0L) + v }
        val min = (sum / 60_000L).toInt()
        if (limit > 0 && min <= limit) ok++
        days += (if (i == 0) tr("今天") else fmt.format(Date(s)).replace("周", "").replace("曜日", "")) to min
    }
    val prevMap = Usage.range(c, Usage.dayStart(13), Usage.dayStart(6))
    val prev = (pkgs.sumOf { prevMap[it] ?: 0L } / 60_000L).toInt()
    return Week(days, per.entries.sortedByDescending { it.value }.map { it.key to (it.value / 60_000L).toInt() },
        days.sumOf { it.second }, prev, ok, limit)
}

private fun hm(m: Int) = if (m >= 60) tr("{0} 小时 {1} 分", m / 60, m % 60) else tr("{0} 分钟", m)

@Composable
fun WeeklyScreen() {
    val c = LocalContext.current
    var w by remember { mutableStateOf<Week?>(null) }
    var failed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        w = withContext(Dispatchers.IO) { try { load(c) } catch (t: Throwable) { null } }
        if (w == null) failed = true
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(8.dp))
        PageTitle(tr("数据"), Doodle.CHART)
        Text(tr("看得见的进步"), fontSize = 14.sp, color = C.Soft, fontFamily = Tk.Serif, fontStyle = Tk.AsideStyle, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(18.dp))
        InsightsTop()
        SectionHead(tr("最近 7 天"), Modifier.padding(top = 18.dp, bottom = 12.dp))
        val x = w
        when {
            !Usage.granted(c) -> UsageGuide()
            failed -> Text(tr("这周的记录暂时读不到，稍后再来看看。"), color = C.Soft, fontSize = 14.sp)
            x == null -> Text(tr("正在整理这一周…"), color = C.Faint, fontSize = 14.sp)
            x.perApp.isEmpty() -> Text(tr("还没有守护的应用，先在「今天」里添加吧。"), color = C.Soft, fontSize = 14.sp)
            else -> WeekBody(x)
        }
    }
}

@Composable
private fun WeekBody(x: Week) {
    val c = LocalContext.current
    Column(Modifier.fillMaxWidth()) {

        SoftCard(Modifier.fillMaxWidth()) {
            CapsLabel(tr("这周一共用了"))
            Text(hm(x.total), style = Tk.T.sheetTitle.copy(fontSize = 40.sp, lineHeight = 44.sp), color = C.Ink, modifier = Modifier.padding(top = 4.dp))
            val diff = x.prev - x.total
            val line = when {
                x.prev == 0 -> tr("这是你和留白的第一周，慢慢来")
                diff > 0 -> tr("比上周少了 {0}，给自己留出了一大段空白", hm(diff))
                diff < 0 -> tr("比上周多了 {0}，下周我们再慢一点", hm(-diff))
                else -> tr("和上周差不多，稳稳的")
            }
            Aside(line, Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(18.dp))
            val maxV = maxOf(x.days.maxOf { it.second }, x.limit, 1)
            Row(Modifier.fillMaxWidth().height(140.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                x.days.forEach { (label, v) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("$v", style = Tk.T.small.copy(fontSize = 11.sp), color = if (v == 0) C.Placeholder else C.Soft)
                        val over = x.limit > 0 && v > x.limit
                        val h = (100f * v / maxV).coerceAtLeast(3f).dp
                        // 钢笔柱：超出额度的是实心墨柱 + 错位的黄油色影子；没超的是墨线空心柱；空的日子是一截发丝色短桩
                        Box(Modifier.padding(top = 4.dp).width(14.dp).height(h + 2.dp)) {
                            val top = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                            if (v == 0) Box(Modifier.align(Alignment.BottomCenter).width(10.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(C.Hair))
                            else {
                                if (over) Box(Modifier.align(Alignment.BottomStart).offset(x = 3.dp).width(10.dp).height(h).clip(top).background(Tk.P.butter))
                                Box(Modifier.align(Alignment.BottomStart).padding(bottom = 2.dp).width(10.dp).height(h).clip(top)
                                    .then(if (over) Modifier.background(C.Clay) else Modifier.background(Tk.P.sheet).border(1.5.dp, C.Clay, top)))
                            }
                        }
                        Box(Modifier.width(36.dp).height(1.dp).background(C.Hair))
                        CapsLabel(label, Modifier.padding(top = 6.dp), maxLines = 1)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        FigureStrip(listOf("${x.okDays} / 7" to tr("守住的天数"), hm(x.total / 7) to tr("日均")))

        Spacer(Modifier.height(16.dp))
        SoftCard(Modifier.fillMaxWidth()) {
            Text(tr("各应用"), style = Tk.T.section, color = C.Ink)
            val top = maxOf(x.perApp.maxOf { it.second }, 1)
            x.perApp.forEach { (pkg, m) ->
                val app = remember(pkg) { Apps.info(c, pkg) }
                Column(Modifier.padding(top = 12.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) { Text(app.label, style = Tk.T.rowTitle.copy(fontSize = 15.sp), color = C.Ink, modifier = Modifier.weight(1f)); Text(hm(m), style = Tk.T.small, color = C.Ink) }
                    Spacer(Modifier.height(6.dp))
                    SoftBar((m.toFloat() / top).coerceIn(0.02f, 1f), false)
                }
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}
