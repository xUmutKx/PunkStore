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
 * Every source of an app as a table, always open: on the left the source (Google Play, F-Droid, IzzyOnDroid and the other repositories,
 * GitHub, Aptoide, the APK sites ...) with its version and size, a tap fetching that one; on the right, where the source keeps older
 * files, the version picker (a tap on a version fetches that version). Below, the sites whose pages open in the store's browser.
 */
@Composable
fun SourcesRow(s: Store, a: AppItem) {
    if (a.source == "STEAM" || a.source == "LOCAL") return
    val ctx = LocalContext.current
    var list by remember(a.pkg) { mutableStateOf(listOf(a).filter { it.hasDownloadableApk }) }
    var busy by remember(a.pkg) { mutableStateOf(true) }
    LaunchedEffect(a.pkg) {
        try {
            list = (listOf(a) + s.sourcesOf(a.pkg)).filter { it.hasDownloadableApk }
                .distinctBy { "${it.source}:${it.extra["repo"].orEmpty()}:${it.apkUrl.ifBlank { it.extra["ref"] ?: it.pkg }}" }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            s.report("${a.name}: ${e.message ?: t("Kaynaklar yüklenemedi", "Could not load sources")}")
        } finally {
            busy = false
        }
    }
    Column(Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(5.dp)).background(Steam.box)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(t("KAYNAK", "SOURCE"), Modifier.weight(1f), color = Steam.dim, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(t("SÜRÜM", "VERSION"), Modifier.weight(.8f), color = Steam.dim, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        list.forEach { src -> SourceLine(s, src) }
        if (busy) Text(t("Diğer kaynaklar aranıyor…", "Checking more sources…"), Modifier.padding(10.dp, 8.dp), color = Steam.dim, fontSize = 12.sp)
        else if (list.isEmpty()) Text(t("İndirilebilir kaynak yok", "No downloadable source"), Modifier.padding(10.dp, 8.dp), color = Steam.dim, fontSize = 12.sp)
        // the sites that need their own page (a check for people): opened in the store's browser, their APK comes back into the queue
        val web = Mirrors.sites.filter { !it.direct && Mirrors.on(it.id) }
        if (web.isNotEmpty()) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            web.forEach { w ->
                Row(Modifier.clip(RoundedCornerShape(4.dp)).background(Steam.card).clickable { Browser.open(w.search(a.name)) }.padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    SourceIcon(w.id, 14); Spacer(Modifier.width(5.dp)); Text(w.name, color = Steam.link, fontSize = 12.sp)
                }
            }
        }
    }
}

/** One row of the sources table: the source (tap = its current file) | its versions (tap one = that file). */
@Composable
private fun SourceLine(s: Store, src: AppItem) {
    val ctx = LocalContext.current
    var versions by remember(src.source, src.pkg, src.extra["repo"], src.apkUrl) { mutableStateOf<List<AppItem>?>(null) }
    var open by remember(src.source, src.pkg, src.apkUrl) { mutableStateOf(false) }
    LaunchedEffect(src.source, src.pkg, src.extra["repo"], src.apkUrl) { versions = s.versionsOf(src) }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Steam.card))
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).clickable { s.getOrUpdate(src, ctx) }.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SourceIcon(src.source)
                Spacer(Modifier.width(6.dp))
                Text(s.sourceLabel(src), color = Color.White, fontSize = 13.sp, maxLines = 1)
                if (src.tags.contains("MOD")) Text(" MOD", color = Color(0xFFFFB74D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text(listOf(src.versionName.take(18), sizeText(src.apkSize)).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { t("İndir", "Get") },
                color = Steam.dim, fontSize = 11.sp, maxLines = 1)
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(Steam.card))
        Box(Modifier.weight(.8f).padding(horizontal = 6.dp)) {
            val v = versions
            when {
                v == null -> Text("…", color = Steam.dim, fontSize = 12.sp, modifier = Modifier.padding(6.dp))
                v.size <= 1 -> Text(src.versionName.ifBlank { t("yalnız güncel", "latest only") }, color = Steam.dim, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(6.dp))
                else -> {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(Steam.card).clickable { open = true }.padding(horizontal = 8.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(t("${v.size} sürüm", "${v.size} versions"), Modifier.weight(1f), color = Color.White, fontSize = 12.sp, maxLines = 1)
                        Icon(Icons.Filled.ExpandMore, null, tint = Steam.dim, modifier = Modifier.size(16.dp))
                    }
                    androidx.compose.material3.DropdownMenu(open, { open = false }, Modifier.background(Steam.panel).heightIn(max = 360.dp)) {
                        v.forEach { ver ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(listOf(ver.versionName, sizeText(ver.apkSize)).filter { it.isNotBlank() }.joinToString(" · "), color = Color.White, fontSize = 13.sp) },
                                onClick = { open = false; s.getOrUpdate(ver, ctx) },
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
