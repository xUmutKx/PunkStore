package com.punkstore

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/** Uygulama içi tarayıcı: bağlantılar harici tarayıcıyı açmak yerine bu sayfada açılır. */
object Browser {
    var url by mutableStateOf<String?>(null)
    /** Kept for callers that set it; pages open inside the store (a store's APK download then lands in the queue). */
    @Volatile var context: android.content.Context? = null
    fun open(u: String) { val x = u.trim(); if (x.startsWith("http://") || x.startsWith("https://")) url = x }
    /** An APK a page started to download (Uptodown, APKPure, APKMirror ... after their check): handed to the download queue and installed. */
    var onApk: ((url: String, name: String, size: Long) -> Unit)? = null

    /** Ad and pop-up hosts the store's browser never loads (the APK sites are full of them). */
    private val ADS = listOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com", "adservice.google.", "googletagservices.com", "google-analytics.com",
        "googletagmanager.com", "amazon-adsystem.com", "adnxs.com", "criteo.com", "criteo.net", "taboola.com", "outbrain.com", "popads.net",
        "popcash.net", "propellerads.com", "adsterra.com", "exoclick.com", "juicyads.com", "hilltopads.net", "onclickads.net", "adcash.com",
        "mgid.com", "revcontent.com", "pubmatic.com", "rubiconproject.com", "openx.net", "smartadserver.com", "yandex.ru/ads", "an.yandex.ru",
        "adskeeper.com", "clickadu.com", "monetag.com", "highperformanceformat.com", "profitablegatecpm.com", "effectivegatecpm.com",
        "a-ads.com", "bidvertiser.com", "zeropark.com", "admaven.com", "ad-maven.com", "galaksion.com", "richads.com", "pushame.com",
        "onesignal.com", "pushwoosh.com", "scorecardresearch.com", "quantserve.com", "moatads.com", "adform.net", "teads.tv", "media.net",
    )
    fun isAd(host: String?, path: String? = null): Boolean {
        val h = host?.lowercase() ?: return false
        return ADS.any { a -> if (a.contains('/')) (h + path.orEmpty()).contains(a) else h == a || h.endsWith(".$a") || (a.endsWith(".") && h.contains(a)) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebScreen(url: String, onClose: () -> Unit) {
    var title by remember(url) { mutableStateOf(url) }
    var progress by remember(url) { mutableIntStateOf(0) }
    var view by remember { mutableStateOf<WebView?>(null) }
    var failed by remember(url) { mutableStateOf<String?>(null) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val external: () -> Unit = { runCatching { ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(view?.url ?: url)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) } }
    val back: () -> Unit = { if (view?.canGoBack() == true) view?.goBack() else onClose() }
    DisposableEffect(Unit) { onDispose { view?.destroy() } }
    BackHandler(onBack = back)
    Column(Modifier.fillMaxSize().background(Steam.detailBg)) {
        Row(Modifier.fillMaxWidth().background(Steam.topBrush).statusBarsPadding().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, t("Geri", "Back"), tint = androidx.compose.ui.graphics.Color.White) }
            Text(title, Modifier.weight(1f), color = androidx.compose.ui.graphics.Color.White, fontSize = 14.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            IconButton(external) { Icon(Icons.AutoMirrored.Filled.OpenInNew, t("Tarayıcıda aç", "Open in browser"), tint = androidx.compose.ui.graphics.Color.White) }
            IconButton(onClose) { Icon(Icons.Filled.Close, t("Kapat", "Close"), tint = androidx.compose.ui.graphics.Color.White) }
        }
        if (progress in 1..99) LinearProgressIndicator(progress = { progress / 100f }, Modifier.fillMaxWidth().height(2.dp), color = Steam.btn)
        Box(Modifier.weight(1f).fillMaxWidth()) {
        AndroidView<WebView>(factory = { c ->
            WebView(c).apply {
                settings.javaScriptEnabled = true; settings.domStorageEnabled = true
                // the sites' checks for people (Cloudflare) turn an app's WebView away by its "wv" mark: it shows as plain Chrome
                settings.userAgentString = settings.userAgentString.replace("; wv)", ")").replace(Regex("""Version/[\d.]+ """), "")
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                // AMOLED black: no white flash while loading, pages drawn dark
                setBackgroundColor(android.graphics.Color.BLACK)
                if (android.os.Build.VERSION.SDK_INT >= 33) settings.isAlgorithmicDarkeningAllowed = true
                else if (android.os.Build.VERSION.SDK_INT >= 29) @Suppress("DEPRECATION") settings.setForceDark(android.webkit.WebSettings.FORCE_DARK_ON)
                // no pop-up windows (the ad tabs these sites open on every tap)
                settings.javaScriptCanOpenWindowsAutomatically = false; settings.setSupportMultipleWindows(false)
                // Yaş doğrulamasını geç (VR / olgun içerik sayfaları giriş istemesin)
                CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    listOf("https://store.steampowered.com", "https://steamcommunity.com").forEach { h ->
                        setCookie(h, "birthtime=631152001; path=/"); setCookie(h, "lastagecheckage=1-January-1990; path=/"); setCookie(h, "wants_mature_content=1; path=/"); setCookie(h, "mature_content=1; path=/")
                    }
                }
                // a page's download of an APK (once its check is passed) goes to the store's own queue: fetched, checked and installed there
                setDownloadListener { u, _, cd, mime, len ->
                    val name = android.webkit.URLUtil.guessFileName(u, cd, mime)
                    if (mime == "application/vnd.android.package-archive" || Regex("\\.(apk|xapk|apks|apkm)$", RegexOption.IGNORE_CASE).containsMatchIn(name)) Browser.onApk?.invoke(u, name, len)
                    else runCatching { c.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(u)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(v: WebView, u: String?, f: android.graphics.Bitmap?) { failed = null }
                    // the page itself could not be had (no connection, the site down or refusing): said so, never a silent black screen
                    override fun onReceivedError(v: WebView, r: android.webkit.WebResourceRequest, e: android.webkit.WebResourceError) {
                        if (r.isForMainFrame) failed = e.description?.toString() ?: t("Sayfa açılamadı", "The page did not open")
                    }
                    override fun onReceivedHttpError(v: WebView, r: android.webkit.WebResourceRequest, e: android.webkit.WebResourceResponse) {
                        // 403/503 is usually the site's check, which draws its own page; other errors mean the site is down
                        if (r.isForMainFrame && e.statusCode >= 500 && e.statusCode != 503) failed = t("Site yanıt vermiyor (HTTP ${e.statusCode})", "The site is not answering (HTTP ${e.statusCode})")
                    }
                    override fun shouldOverrideUrlLoading(v: WebView, r: android.webkit.WebResourceRequest) = !r.url.scheme.orEmpty().startsWith("http") || Browser.isAd(r.url.host, r.url.path)
                    // ads are answered with nothing
                    override fun shouldInterceptRequest(v: WebView, r: android.webkit.WebResourceRequest): android.webkit.WebResourceResponse? =
                        if (Browser.isAd(r.url.host, r.url.path)) android.webkit.WebResourceResponse("text/plain", "utf-8", java.io.ByteArrayInputStream(ByteArray(0))) else null
                    override fun onPageFinished(v: WebView, u: String?) {
                        // the ad boxes that are left are hidden
                        v.evaluateJavascript("(function(){var s=document.createElement('style');s.textContent='" +
                            "ins.adsbygoogle,iframe[src*=\\'ads\\'],[id^=\\'google_ads\\'],[class*=\\'adsbox\\'],[class*=\\'ad-container\\'],[id*=\\'banner-ad\\']{display:none!important}';document.head&&document.head.appendChild(s);})()", null)
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(v: WebView, p: Int) { progress = p }
                    override fun onReceivedTitle(v: WebView, tt: String?) { if (!tt.isNullOrBlank()) title = tt }
                }
                loadUrl(url); view = this
            }
        }, modifier = Modifier.fillMaxSize())
        val msg = failed
        when {
            msg != null -> Column(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(msg, color = androidx.compose.ui.graphics.Color.White, fontSize = 15.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button({ failed = null; view?.reload() }) { Text(t("Tekrar dene", "Retry")) }
                    OutlinedButton(external) { Text(t("Tarayıcıda aç", "Open in browser")) }
                }
            }
            progress in 0..40 -> Column(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Steam.btn)
                Spacer(Modifier.height(12.dp))
                Text(t("Yükleniyor…", "Loading…"), color = Steam.dim, fontSize = 13.sp)
            }
        }
        }
    }
}
