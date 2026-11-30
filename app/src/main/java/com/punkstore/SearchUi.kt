package com.punkstore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** Where a result comes from: a small dot in the source's colour and its name. */
@Composable
fun SourceTag(source: String, color: Color = Steam.dim) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(sourceColor(source)))
        Spacer(Modifier.width(5.dp))
        Text(sourceName(source), color = color, fontSize = 11.sp, maxLines = 1)
    }
}

/**
 * The sources of an app, on its page: every store that has it (Google Play, F-Droid and its repositories, Aptoide, GitHub ...), each with its
 * version and size, picked with one tap (that source's file is fetched); then the stores opened in the browser (Uptodown, APKPure, APKMirror, APKCombo).
 */
@Composable
fun SourcesRow(s: Store, a: AppItem) {
    if (a.source == "STEAM" || a.source == "LOCAL") return
    val ctx = LocalContext.current
    var list by remember(a.pkg) { mutableStateOf(listOf(a)) }
    var busy by remember(a.pkg) { mutableStateOf(true) }
    LaunchedEffect(a.pkg) { list = (listOf(a) + s.sourcesOf(a.pkg)).distinctBy { it.source }; busy = false }
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(t("Kaynaklar", "Sources") + if (busy) "  …" else "", color = Steam.dim, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            list.forEach { it ->
                val shown = it.source == a.source
                Column(Modifier.clip(RoundedCornerShape(6.dp)).background(if (shown) Steam.blue.copy(alpha = .25f) else Steam.card)
                    .border(1.dp, if (shown) Steam.blue else Color.Transparent, RoundedCornerShape(6.dp))
                    .clickable { s.getOrUpdate(it, ctx) }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    SourceTag(it.source, Color.White)
                    Text(listOf(it.versionName.take(14), sizeText(it.apkSize)).filter { v -> v.isNotBlank() }.joinToString(" · ").ifBlank { t("Yükle", "Get") }, color = Steam.dim, fontSize = 11.sp, maxLines = 1)
                }
            }
            WebStores.all.forEach { w ->
                Row(Modifier.clip(RoundedCornerShape(6.dp)).background(Steam.card).clickable { Browser.open(w.url(a)) }.padding(horizontal = 12.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.OpenInBrowser, null, tint = Steam.dim, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(5.dp))
                    Text(w.name, color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * The filters as on Steam: a tall panel over the results, scrolled, made of "Narrow by ..." blocks that open and close, with ticks;
 * Reset Filters and Show Results at the bottom. [res] gives the counts beside each source.
 */
@Composable
fun SteamFilterPanel(s: Store, res: List<AppItem>, onDismiss: () -> Unit) {
    var f by remember { mutableStateOf(s.filters) }
    Dialog(onDismissRequest = { s.applyFilters(f); onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxWidth(.9f).fillMaxHeight(.86f).background(Steam.panel).padding(14.dp)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                @Composable fun Block(title: String, startOpen: Boolean, content: @Composable ColumnScope.() -> Unit) {
                    var open by remember { mutableStateOf(startOpen) }
                    Column(Modifier.fillMaxWidth().border(1.dp, Steam.card, RoundedCornerShape(2.dp))) {
                        Text(title, color = Color.White, fontSize = 15.sp, modifier = Modifier.fillMaxWidth().background(Steam.card).clickable { open = !open }.padding(12.dp, 10.dp))
                        if (open) Column(Modifier.padding(12.dp, 6.dp)) { content() }
                    }
                }
                @Composable fun Tick(label: String, on: Boolean, count: Int? = null, set: (Boolean) -> Unit) =
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(2.dp)).background(if (on) Steam.blue.copy(alpha = .55f) else Color.Transparent).clickable { set(!on) }.padding(8.dp, 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(20.dp).border(1.5.dp, Color.White.copy(alpha = .7f), RoundedCornerShape(2.dp)), contentAlignment = Alignment.Center) { if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                        Spacer(Modifier.width(14.dp))
                        Text(label, color = Color.White, fontSize = 15.sp)
                        if (count != null) Text("  $count", color = Steam.dim, fontSize = 14.sp, fontWeight = FontWeight.Light)
                    }
                Block(t("Sırala", "Sort by"), true) {
                    SortBy.values().forEach { b -> Tick(t(b.tr, b.en), f.sort == b) { f = f.copy(sort = b) } }
                }
                Block(t("Fiyata göre daralt", "Narrow by price"), true) {
                    Tick(t("Yalnızca ücretsiz", "Free only"), f.freeOnly) { f = f.copy(freeOnly = it) }
                }
                Block(t("Tercihlere göre daralt", "Narrow by preferences"), true) {
                    Tick(t("Kurulu olanları gizle", "Hide apps on this phone"), f.hideInstalled) { f = f.copy(hideInstalled = it) }
                    Tick(t("Reklamsız", "No ads"), f.noAds) { f = f.copy(noAds = it) }
                    Tick(t("İzleyicisiz", "No trackers"), f.noTracking) { f = f.copy(noTracking = it) }
                    Tick(t("Tamamen özgür (FOSS)", "Fully free (FOSS)"), f.foss) { f = f.copy(foss = it) }
                }
                Block(t("Kaynağa göre daralt", "Narrow by source"), true) {
                    val counts = res.groupingBy { s.srcKey(it.source) }.eachCount()
                    listOf("PLAY", "FDROID", "APTOIDE", "GITHUB", "STEAM").forEach { k ->
                        Tick(sourceName(k), k in f.sources, counts[k] ?: 0) { on -> f = f.copy(sources = if (on) f.sources + k else f.sources - k) }
                    }
                }
                Block(t("Puana göre daralt", "Narrow by rating"), false) {
                    listOf(0f to t("Hepsi", "Any"), 3f to "★ 3+", 3.5f to "★ 3.5+", 4f to "★ 4+", 4.5f to "★ 4.5+").forEach { (v, l) -> Tick(l, f.minRating == v) { f = f.copy(minRating = v) } }
                    Text(t("Puan yalnızca Google Play ve Aptoide'de var", "Ratings exist only on Google Play and Aptoide"), color = Steam.dim, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f).clip(RoundedCornerShape(2.dp)).background(Steam.card).clickable { f = Filters(sort = f.sort) }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Text(t("Filtreleri sıfırla", "Reset Filters"), color = Steam.link, fontSize = 16.sp)
                }
                Box(Modifier.weight(1f).clip(RoundedCornerShape(2.dp)).background(Steam.card).clickable { s.applyFilters(f); onDismiss() }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Text(t("Sonuçları göster", "Show Results"), color = Steam.link, fontSize = 16.sp)
                }
            }
        }
    }
}
