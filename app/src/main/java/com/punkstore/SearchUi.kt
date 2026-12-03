package com.punkstore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import coil.compose.AsyncImage

private fun sourceFavicon(source: String) = when (source) {
    "PLAY" -> "play.google.com"
    "FDROID" -> "f-droid.org"
    "APTOIDE" -> "aptoide.com"
    "GITHUB" -> "github.com"
    "GITLAB" -> "gitlab.com"
    "CODEBERG" -> "codeberg.org"
    "OBTAINIUM" -> "obtainium.imranr.dev"
    "STEAM" -> "store.steampowered.com"
    "APKCOMBO" -> "apkcombo.com"; "APKMIRROR" -> "apkmirror.com"; "APKMODY" -> "apkmody.mobi"; "AN1" -> "an1.com"; "MODYOLO" -> "modyolo.com"
    "LITEAPKS" -> "liteapks.com"; "UPTODOWN" -> "uptodown.com"; "APKPURE" -> "apkpure.com"; "PDALIFE" -> "pdalife.com"; "TAPTAP" -> "taptap.io"
    else -> null
}

@Composable
internal fun SourceIcon(source: String, size: Int = 16) {
    val host = sourceFavicon(source)
    if (host != null) {
        AsyncImage("https://www.google.com/s2/favicons?domain=$host&sz=64", sourceName(source),
            Modifier.size(size.dp).clip(RoundedCornerShape(3.dp)))
    } else {
        Box(Modifier.size(size.dp).clip(RoundedCornerShape(3.dp)).background(sourceColor(source)))
    }
}

/** Source mark and name; the icon is fetched from the source's own host. */
@Composable
fun SourceTag(source: String, color: Color = Steam.dim) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SourceIcon(source)
        Spacer(Modifier.width(6.dp))
        Text(sourceName(source), color = color, fontSize = 11.sp, maxLines = 1)
    }
}

/**
 * The sources of an app in one closed row, as before: on the left the chosen source, on the right the chosen version, then the get
 * button. A tap on the source opens the list of every source under it (Google Play, F-Droid, IzzyOnDroid, GitHub, Aptoide, the APK
 * sites; the sites that need their own page are in the same list and open in the store's browser); a tap on the version opens that
 * source's versions under it. Sources show up as they are found.
 */
@Composable
fun SourcesRow(s: Store, a: AppItem) {
    if (a.source == "STEAM" || a.source == "LOCAL") return
    val ctx = LocalContext.current
    fun key(it: AppItem) = "${it.source}:${it.extra["repo"].orEmpty()}:${it.apkUrl.ifBlank { it.extra["ref"] ?: it.pkg }}"
    var list by remember(a.pkg) { mutableStateOf(listOf(a).filter { it.hasDownloadableApk }) }
    LaunchedEffect(a.pkg) {
        try {
            s.sourcesOf(a.pkg) { part -> list = (list + part).filter { it.hasDownloadableApk }.distinctBy(::key) }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) { }
    }
    var picked by remember(a.pkg) { mutableStateOf<AppItem?>(null) }
    val src = picked ?: list.firstOrNull()
    var version by remember(a.pkg) { mutableStateOf<AppItem?>(null) }
    var versions by remember(a.pkg, src?.let(::key)) { mutableStateOf<List<AppItem>?>(null) }
    LaunchedEffect(a.pkg, src?.let(::key)) { versions = src?.let { s.versionsOf(it) } }
    var openSrc by remember(a.pkg) { mutableStateOf(false) }
    var openVer by remember(a.pkg) { mutableStateOf(false) }
    val web = Mirrors.sites.filter { !it.direct && Mirrors.on(it.id) }

    Column(Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(5.dp)).background(Steam.box)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            // the chosen source
            Row(Modifier.weight(1f).fillMaxHeight().clickable { openSrc = !openSrc; openVer = false }.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                if (src != null) SourceIcon(src.source)
                Spacer(Modifier.width(6.dp))
                Column(Modifier.weight(1f)) {
                    Text(src?.let { s.sourceLabel(it) } ?: t("Kaynak yok", "No source"), color = Color.White, fontSize = 13.sp, maxLines = 1)
                    Text(t("${list.size + web.size} kaynak", "${list.size + web.size} sources"), color = Steam.dim, fontSize = 11.sp, maxLines = 1)
                }
                Icon(if (openSrc) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = Steam.dim, modifier = Modifier.size(18.dp))
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(Steam.card))
            // the chosen version
            val v = versions
            Row(Modifier.weight(.85f).fillMaxHeight().clickable(enabled = (v?.size ?: 0) > 1) { openVer = !openVer; openSrc = false }.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text((version ?: src)?.versionName?.ifBlank { null } ?: t("Güncel", "Latest"), color = Color.White, fontSize = 13.sp, maxLines = 1)
                    Text(when { v == null -> "…"; v.size <= 1 -> t("yalnız güncel", "latest only"); else -> t("${v.size} sürüm", "${v.size} versions") }
                        + ((version ?: src)?.apkSize?.takeIf { it > 0 }?.let { " · " + sizeText(it) } ?: ""), color = Steam.dim, fontSize = 11.sp, maxLines = 1)
                }
                if ((v?.size ?: 0) > 1) Icon(if (openVer) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = Steam.dim, modifier = Modifier.size(18.dp))
            }
            // get the chosen file
            Box(Modifier.fillMaxHeight().background(Steam.greenA).clickable(enabled = src != null) { (version ?: src)?.let { s.getOrUpdate(it, ctx) } }.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Download, t("İndir", "Get"), tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        if (openSrc) {
            // every source in one list: the source on the left (tap = choose it), its versions on the right (tap one = choose that version)
            list.forEach { o ->
                Box(Modifier.fillMaxWidth().height(1.dp).background(Steam.card))
                SourcePickLine(s, o, chosen = o == src) { ver -> picked = o; version = ver; openSrc = false }
            }
            // the sites that only hand files out after a check for people: their page opens in the store's dark, ad-free browser and the APK comes back into the queue
            web.forEach { w ->
                Box(Modifier.fillMaxWidth().height(1.dp).background(Steam.card))
                Row(Modifier.fillMaxWidth().clickable { openSrc = false; Browser.open(w.search(a.name)) }.padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    SourceIcon(w.id); Spacer(Modifier.width(6.dp))
                    Text(w.name, Modifier.weight(1f), color = Color.White, fontSize = 13.sp, maxLines = 1)
                    if (w.mod) Text("MOD ", color = Color(0xFFFFB74D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(t("sitede ara", "search site"), color = Steam.dim, fontSize = 11.sp)
                }
            }
        }
        if (openVer) versions.orEmpty().forEach { o ->
            Box(Modifier.fillMaxWidth().height(1.dp).background(Steam.card))
            Row(Modifier.fillMaxWidth().background(if (o == (version ?: versions?.firstOrNull())) Steam.card.copy(alpha = .6f) else Color.Transparent)
                .clickable { version = o; openVer = false }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(o.versionName.ifBlank { "?" }, Modifier.weight(1f), color = Color.White, fontSize = 13.sp, maxLines = 1)
                Text(sizeText(o.apkSize), color = Steam.dim, fontSize = 11.sp)
            }
        }
    }
}

/** A source in the open list: its name (tap = choose it) | its versions, opened in place (tap one = choose that version). */
@Composable
private fun SourcePickLine(s: Store, o: AppItem, chosen: Boolean, pick: (AppItem?) -> Unit) {
    var versions by remember(o.source, o.pkg, o.extra["repo"], o.apkUrl, o.extra["ref"]) { mutableStateOf<List<AppItem>?>(null) }
    LaunchedEffect(o.source, o.pkg, o.extra["repo"], o.apkUrl, o.extra["ref"]) { versions = s.versionsOf(o) }
    var open by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(if (chosen) Steam.card.copy(alpha = .6f) else Color.Transparent), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).fillMaxHeight().clickable { pick(null) }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            SourceIcon(o.source); Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.sourceLabel(o), color = Color.White, fontSize = 13.sp, maxLines = 1)
                    if (o.tags.contains("MOD")) Text(" MOD", color = Color(0xFFFFB74D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text(listOf(o.versionName.take(18), sizeText(o.apkSize)).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { t("güncel", "latest") }, color = Steam.dim, fontSize = 11.sp, maxLines = 1)
            }
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(Steam.card))
        Box(Modifier.weight(.8f).padding(horizontal = 6.dp)) {
            val v = versions
            when {
                v == null -> Text("…", color = Steam.dim, fontSize = 12.sp, modifier = Modifier.padding(6.dp))
                v.size <= 1 -> Text(t("yalnız güncel", "latest only"), color = Steam.dim, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(6.dp))
                else -> {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(Steam.card).clickable { open = true }.padding(horizontal = 8.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(t("${v.size} sürüm", "${v.size} versions"), Modifier.weight(1f), color = Color.White, fontSize = 12.sp, maxLines = 1)
                        Icon(Icons.Filled.ExpandMore, null, tint = Steam.dim, modifier = Modifier.size(16.dp))
                    }
                    androidx.compose.material3.DropdownMenu(open, { open = false }, Modifier.background(Steam.panel).heightIn(max = 360.dp)) {
                        v.forEach { ver ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(listOf(ver.versionName, sizeText(ver.apkSize)).filter { it.isNotBlank() }.joinToString(" · "), color = Color.White, fontSize = 13.sp) },
                                onClick = { open = false; pick(ver) },
                            )
                        }
                    }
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
                    listOf("PLAY", "FDROID", "APTOIDE", "GITHUB", "OBTAINIUM", "SITES", "STEAM").forEach { k ->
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
