# Changelog

## 1.02
- Notifications: the permission is asked once, on the first start. "Don't allow", Back or a tap outside is taken as the answer and the window does not come back on every start. Turning on "Auto-check and notify" or "Sale alarm" asks again, or opens the notification settings when Android no longer shows the window.
- Two new widgets in the Steam look (and Material): Wishlist, with the price and the cut of each item, and Recent, the library's recent shelf with a Play / Open button.
- Widgets: app icons sit whole in their tile instead of being cut to a strip.
- Windows looks from Pulse: Microsoft Store (Windows 11), Windows 10 Store, Windows 7, Windows XP and Windows 95. The Windows 11 one has the Mica background, the navigation rail on the left, the Fluent title bar with the search box and Microsoft Store headings.
- Theme picker: one row in the settings opens a window with a collapsible section per family (Steam, Windows, Android) and a live preview of every theme.
- Search in the Windows 11 look: search words first, then the apps with their icon and kind, as in the Microsoft Store.
- Keyboard: the tab bar no longer rides on top of the keyboard; scrolling the results or pressing Search closes it.
- Steam: every game you own comes from SteamDB by default (all rows of the calculator page); if SteamDB asks for its check, you tick the box. Steam's own Web API is only a fallback.
- Will it run here: a game's page estimates how well it runs on the phone, from its memory, Vulkan and OpenGL ES, Android version and 64-bit support, weighed against the game's size.
- Price history: the price of every Steam game on the wishlist is kept once a day; its page shows now, the lowest and the highest price and a small chart.

## 1.01
- Helper for Morphe: every app page has an "APKMirror · Helper for Morphe" source. The helper fetches the original APK (APKMirror and the other sites, past their checks) and hands it back; Punk Store installs it through its own queue. Without the helper the row opens its download page.
- New sources: APKFab, APK Support, HappyMod, APKDone and 5Play (searched in the phone's own browser). TapTap is off by default. A site that blocks the store or finds nothing is left out of the list.
- Updates for apps no list knows, such as Samsung's own apps without the Galaxy Store: they are looked up by package name on Aptoide, APKCombo and APKMirror.
- The source box on app pages follows the chosen theme (Material You colours, square bevelled 2006 look).
- One notification per download: the progress and the service share one. An update of an app the store installed goes in without Android's confirmation screen (Android 12+); otherwise the installer opens at 100%, or the same notification says "tap to install".
- Widgets: the store's logo, a Steam style accent and the icons of the apps waiting for an update; "My apps" shows each app's own icon.
- App and game pages take screenshots, banner and description from Google Play or Aptoide when their own list has none.
- Search: misspelt words are put right ("stram" finds Steam), and well-known apps (Steam, WhatsApp, Telegram...) show first at once.
- Signed in to Steam, your Steam picture is your profile picture.
- The filter panel looks like Steam's store: boxes with header bars, blue selection, a price slider, "hide items on my wishlist", and a tag filter with counts (tick to keep, "−" to leave out, search for more tags).
- The search tab opens with the box focused and the keyboard up.
- Google Play links (play.google.com and market://) can open in Punk Store, straight on the app's page.
- Menu: "App of the day", "Play tournaments" and "Profile" (it is at the top right) are gone.
- What's new: every waiting update shows its release notes (F-Droid, Google Play, GitHub; fetched when opened if the list had none).
- Night updates: background updates can run only while charging on Wi-Fi, between 1 and 7 at night.
- Move your app list: export the apps on the phone to a file, import it on a new phone and install the missing ones in one go, or share the list as a QR code (punkstore://list).
- Tracker scan: for an installed app the page lists the known tracker and ad libraries found in its code and the sensitive permissions it asks for.
- Download settings: how many downloads run at once (1 to 5) and a speed limit.
- Widgets: a new Steam style look (header strip, icon tiles) and an "Update all" button on the updates widget.
- Sale alarm: a notification when a Steam game on the wishlist goes on sale.
- QR codes: every app page can show its link as a QR code.

## 1.0
- Crash and "not responding" reports: when the store crashes or freezes, a "Send bug report" screen opens at once (in a process of its own, so it shows even while the store is dying or stuck). It opens the GitHub new-issue page with the device, version and log filled in, or shares / copies the report. A crash in the background, or a freeze Android ended, shows it on the next start.
- Fix crashes while several updates download at once (#6): download progress from the two download threads changed the UI's state directly; it now goes through the UI thread.
- Fix "There was a problem parsing the package" (#6): a resumed download is only continued when the server continues at the right byte; a file that is not a valid APK (a web page, a cut file) is removed and reported instead of being installed; apps and bundles that only carry another processor's libraries (32-bit only on a 64-bit-only phone) are reported instead of installed without them.

## 0.98
- Fix the "not responding" freeze a few seconds after start: the awesome-list GitHub entries (thousands) were merged one by one on the UI thread, each compiling a regex and scanning the whole list; now merged once on a background thread with a lookup table and a precompiled regex.
- Updates screen: "Ignore updates" is a bell button inside each app's card instead of an extra line under it.

## 0.97
- Fix "not responding" during installs: update badges, the library (system/game/last-updated sorting) and the installed-apps screens no longer call the package manager on the UI thread (it is locked while Android installs, so the store froze until the install ended). That data is now read once in the background with the installed list.
- "Not responding" freezes are now in the error log: a watchdog records what the UI thread is stuck on after 5 s, and Android 11+ ANR reports from earlier runs are added at start.
- APKMirror lists its recent versions in the version picker.
- In-app browser: a Dark Reader style userscript makes every site AMOLED black (light pages inverted, dark-grey panels turned pure black), hides and removes ads as they appear and blocks script pop-ups.
- APKPure downloads directly inside the app (by package name, APK or XAPK) instead of opening its site.

## 0.95
- In-app browser: shows as plain Chrome to the sites' checks (no WebView mark, third-party cookies on), a loading screen while a page starts, and a clear message with Retry / Open in browser when a site is down instead of a black, frozen screen. An "open in browser" button is always in the top bar.
- The forced black page colours are gone (they hid some pages); pages are still darkened by the system and ad boxes stay hidden.

## 0.94
- F-Droid and repository indexes resume where a dropped connection stopped (Range requests, up to 5 tries) instead of failing; going to the background or switching networks no longer breaks the catalog refresh.
- Network errors while refreshing (offline, dropped connection, repository down) are no longer written to the error log; the saved catalog stays and a short message is shown.

## 0.93
- App page sources are one closed row again: chosen source | chosen version | get. A tap on the source lists every source under it (browser-only sites included), a tap on the version lists that source's versions.
- Sources appear as soon as each one is found instead of after all of them; no "Checking more sources" line.
- In the open source list every source has its own version picker beside it; the sites that need a browser are rows of the same list.
- The in-app browser is AMOLED black (no white screen while loading), blocks ad and pop-up hosts and hides leftover ad boxes.

## 0.92
- Uptodown joins the sources table with its full list of old versions (up to ~40); the chosen version opens on its download page in the in-app browser (Uptodown requires a browser check) and the APK goes into the queue.

## 0.91
- Never freeze on install: downloads and installs run outside the download slot, install confirmations are queued and shown when the app comes back, and a stuck confirmation ends with an error after 30 minutes.
- App page shows an always-open source table: source on the left (Google Play, F-Droid, IzzyOnDroid, GitHub/GitLab, APK sites), a direct version picker on the right.
- Fix apps whose first source is GitHub or F-Droid; list every repository that carries the app.
- New APK sites, enabled by default and downloaded inside the app: APKCombo, APKMirror, APKMODY, AN1, MODYOLO, LiteAPKs (Uptodown, APKPure, PDALIFE and TapTap open in the in-app browser). XAPK/APKS/APKM bundles are installed with the splits this phone needs.
- Search finds GitHub repositories too; a GitHub URL or owner/repo opens the app page directly (Obtainium style).
- Sites that need a browser check open in the in-app browser instead of an external one, and the APK it downloads goes into the queue.
- Fewer notifications: update notice only when the count grows and the app is in the background; progress updates throttled; one notification for pending confirmations.
- Google Play token errors (invalid JSON / rate limit) are reported clearly and retried after a cooldown; network errors no longer reset the session.
- Disabled apps are shown but not updated unless "Update disabled apps too" is on. Background auto-update is off by default.
- All builds are signed with one fixed key, so updates install over each other (one last uninstall is needed coming from an older build).

## 0.90
- Keep Google Play search work structured and cancellable, and cap concurrent search requests to prevent worker-thread and memory spikes while typing.

## 0.89
- Accept Obtainium app JSON or exported app lists in the source field, including package IDs and source branding.
- Show up to 100 GitHub/GitLab releases and let users install a compatible APK from a selected older release.
- Show both Obtainium and underlying forge icons when installing a release from an Obtainium entry.

## 0.88
- Keep F-Droid refreshes asynchronous and non-blocking when returning to the app; refresh progress is delivered on the UI coroutine.
- Refresh installed package versions once per foreground/update check and wait for an active package scan before comparing versions.
- Check disabled/hidden installed apps and repositories beyond the main F-Droid index; compare release tags against the installed numeric version.
- Refresh configured GitHub/GitLab releases on explicit update checks without forcing network scans on every foreground return.

## 0.87
- Keep catalog refresh state reliable across background/foreground transitions and marshal progress updates to the UI dispatcher.
- Refresh the F-Droid catalog when stale on return, and refresh installed-package data before update checks.
- Include disabled/hidden installed packages in update discovery and check apps without launcher icons.
- Await GitHub/GitLab release refresh during manual checks; compare numeric version components even when version names contain labels.

## 0.86
- Serialize F-Droid index refreshes and publish the parsed cache atomically to prevent missing temporary-index files.
- Throttle index progress updates, log failures, and expose on-device crash logs in Settings.
- Normalize decorated numeric version names so an already-installed version is not offered again.

## 0.85
- Include GitHub/GitLab release updates in manual update checks and update screens.
- Prefer the release source used for the installed app and install its APK directly.

## 0.84
- Remove Morphe Helper as a standalone catalog app. GitHub, GitLab, Codeberg, and configured Obtainium release sources are included in app detail/source matching and update checks, including background updates.
- Keep GitHub/GitLab release checks separate from F-Droid/Play version checks; configured release sources continue to have their own background update path.
- Defer GitHub cache decoding and avoid eager source scans during Store initialization; package-manager checks in Settings run off the UI thread.
- Refresh installed package versions again if an install completes during an earlier scan; compare current/offered version names, including equivalent forms such as `1.2` and `1.2.0`.

## 0.83
- Add Morphe Helper as a GitHub release source and prefer its 4.4 MB release APK over the larger debug build.
- Do not offer F-Droid or Play updates when the available and installed version names match, even if the stores report different version codes. The background updater uses the same check.
- Limit concurrent GitHub release lookups to avoid request bursts and preserve cached entries when a repository has no downloadable APK.
- Source lookup failures are reported without crashing the app; web-only and verification-gated stores open in the system browser only when selected.

## 0.82
- AMOLED black is off by default and can be enabled in settings; Steam pricing follows the device's country and currency.
- Steam-owned games are labeled in the library. Returning to the app refreshes installed apps without blocking the UI and refreshes store data periodically.
- GitHub/GitLab/Obtainium sources load by default and appear alongside direct APK sources; APKMirror and other verification-gated sites remain available via the system browser.

## 0.81
- App pages check known sources for installable APKs and default to the Punk Store download/install queue; the source alternatives stay collapsed, with favicon icons and website fallbacks only when no downloadable result is available.
- GitHub, GitLab and Obtainium-configured release results use declared Android package IDs to join the same app across repositories instead of appearing as unrelated apps.
- External links now open through Android's default browser. AMOLED black is available across designs and enabled by default on new installs.
- Steam games are enabled by default; source labels are hidden on search results while source choices remain on app pages.

## 0.80
- An APK downloaded from a store's page in the in-app browser (Uptodown, APKPure, APKMirror, APKCombo, TapTap ... once their check for people is passed) goes into Punk Store's own download queue: fetched, checked and installed like the others, its real package read from the file. Other files open in the phone's own app.
- TapTap is among the stores on an app's page.

## 0.79
- Aptoide is a new source: its apps show up in the searches (after the others, those no other source has) and are fetched and installed directly.
- An app's page lists all its sources (Google Play, F-Droid and its repositories, Aptoide, GitHub ...), each with its version and size: a tap fetches that source's file. Uptodown, APKPure, APKMirror and APKCombo open in the browser (their downloads are behind a check made for people).
- Every search result shows its source under it (a dot in the source's colour and its name).
- An empty search shows the popular apps (under the recent searches), as Steam does.
- The filters look like Steam's: a tall panel that scrolls, made of "Narrow by" blocks that open and close (sort, price, preferences, source with the count of each, rating), with Reset Filters and Show Results. New: hide the apps already on the phone; narrow by source (Google Play, F-Droid, Aptoide, GitHub, Steam).

## 0.78
- Updates in the background download the small files too (Play's compressed copies, the phone's own processor only): they still fetched the plain files of every processor.

## 0.77
- Google Play apps download at about Play's own size: Play's compressed copy of each file is fetched and unpacked on the phone (the plain files came down, about three times bigger); when a compressed copy cannot be used the plain file is fetched as before. The download line shows the APK size it unpacks to beside what comes down.
- Only the phone's own processor's libraries come down (a 64-bit phone also lists the 32-bit one, and both came down).
- Recent searches: an X beside each one removes it, and "Clear search history" at the bottom of the list removes them all.

## 0.76
- A project page inside every app's page when its address is a GitHub, GitLab or Codeberg project: stars, forks, issues, license, language, the latest releases with their files, and the README, in the store's own theme.
- GitLab and Codeberg projects can be added as sources next to GitHub ones (`owner/repo`, `gl:group/project`, `cb:owner/repo` or a web address) and are installed from their latest release.
- The root install choice stays saved: it was turned back into the session installer every time it was read.
- Google Play searches run in parallel (the five variants of a search were asked one after the other).
- The release build is shrunk (unused icons and library code removed; names are kept), so the APK is much smaller.

## 0.75
- The extra APK button beside Get is gone (it squeezed the button). The Android mark at the top right of an app's page saves the APK to the Downloads folder.

## 0.74
- Google Play downloads are as small as Play's own: only the splits of this screen's density and of the phone's languages are fetched (every density and every language used to come down).
- A small Android button to the left of every Get / Update button saves the app as a file in the Downloads folder instead of installing it (one APK as it is, an app with splits as a `.apks` zip).

## 0.73
- Search gives hundreds of results, not ten: the Steam store is read page by page (150 games) and Google Play's search is asked five ways (as is, app, game, free, pro). A search for "love" used to end at ten Steam games.
- Widgets: every widget has a preview in the widget picker (Steam and Material, with sample data). The apps widget is a list: the picture of the app, its name and version, and whether it is installed or has an update. The downloads widget no longer says "by UmutK".

## 0.72
- Licensed under the GNU General Public License v3.0 (LICENSE file, README section).

## 0.71
- Six home-screen widgets in two looks: Steam (the store's dark blue) and Material (the phone's own Material You colours, light and dark). Three kinds in each: updates waiting, a downloads counter for my apps, and the list of my GitHub apps that have an APK release (name and the version of the latest release).
- A GitHub Actions workflow builds the APK on every push and, from "Run workflow", publishes it as a release.

## 0.70
- Automatic updates are on by default, and they now cover my own GitHub apps too: Pulse, and Punk Store itself (last). Before, only the F-Droid and Google Play apps were updated in the background; a GitHub app showed no update at all because its version was never compared with the installed one.
- Pulse (com.umutk.pulse) and Punk Store (com.punkstore.app) are known as installed, so they show "Update" when their latest GitHub release is newer, and they count in the updates number and the notification. The store looks at my GitHub apps again at every update check.
- Pulse's release has two files (normal and android5): Android 12 and up take the normal one, older phones the android5 one.
- A home-screen widget (2x2): how many updates wait and when the store last looked; a tap opens the store.

## 0.69
- The Google sign-in no longer drops by itself. The saved Google account was deleted whenever one sign-in attempt failed for any reason (no network, a timeout, a busy server) and Pulse fell back to the anonymous session for good; now it is deleted only when Google clearly rejects it (bad authentication, account disabled). A failed attempt is tried three times, then the store goes on anonymously for that request and tries Google again the next time.
- The short-lived Play session is made again from the long-lived token each time, and a session saved in the last 6 hours is used without checking it first, so the lists load faster. A signed-in account is also brought up in the background when the store starts.

## 0.50
- "by UmutK" now lists every app of mine that has a release, and each one opens like any other app: install, update, open. Apps without a release still show their README card.
- Names are right: Claude Chat, Punk Store, Mega Games, instead of the repository names.
- Some apps were missing because GitHub only lets an app ask 60 times an hour and the old code used two requests per repo. It is now one request per repo, and the last good copy is kept, so nothing disappears when the limit is hit.
- A reload button in the top bar.

## 0.49
- The bottom bar follows the Steam mobile app: labelled tabs, and tag, news, shield, bell and menu icons.
- A Menu page, and the profile opens from your avatar.
- The top bar shows the PUNK STORE name on one line.

## 0.48
- Steam library from SteamDB: games whose name came out wrong or empty ("App 123", a number or an hours line) now get their real title from the Steam store.

## 0.45
- Search: if Google Play search misses an app (Clash Royale, for one), I now also run the Play web search and check well-known package names, so it shows up.
- Search also looks at apps already installed on the phone that aren't in a catalog.

## 0.41
- "by UmutK" now only lists my own apps. Other GitHub projects (ReVanced Manager, Morphe, root tools) moved to "GitHub sources" in the Store quick row.
- GitHub apps now show as installed, and Open/Uninstall work, because the real package name is read from the downloaded APK.

## 0.40
- New "by UmutK" tab: my GitHub releases, plus a curated list of GitHub-only apps (ReVanced Manager, Morphe, Magisk, KernelSU, LSPosed, APatch and more). You can add any owner/repo yourself.
- Bottom tabs can be reordered in Settings.
- Steam app pages got more sections: features, a ratings graph, DLC, news, art and banners, Points Shop link and similar games.
- Google sign-in no longer gets a 403 (the embedded page now identifies as a normal browser).
- Steam sign-in keeps checking for the session cookie, so it finishes even when Steam's login page never reports "loaded".
- Downloads: the newest download is on top. The Steam account defaults to xUmutKx.

## 0.26
- The install button is a plain flat green again, and the panel behind it is a flat Steam box instead of a glossy gradient.
- The corner of the discount box next to it was cut off. Fixed.
- The PUNK STORE banner on the home page no longer opens anything. It just reacts to touch: a light follows your finger, it squishes a little, and the colour changes on every press.

## 0.25
- The profile page in the Steam themes now follows the Steam app's "You" page: maroon header with a square framed avatar, three stat boxes, a big blue button and plain "My content" rows.
- The big PUNK STORE banner on the home page is touchable: a light follows your finger, the colour shifts while you hold it, the gear spins, and a tap opens the app of the day.
- Screenshots added to the README.

## 0.24
- The install button is now a translucent liquid-glass button. Hold it and the colour drifts and it squishes like slime.
- Download progress lives in one thin bar above the bottom bar, on every screen. The second bar on the app page is gone.
- Notifications walk through Downloading, Installing and Installed.
- App pages keep the top and bottom bars. Links open inside the app instead of the browser.
- Install button first on the app page, with the Steam-only sections (players, requirements, languages) below.
- Metacritic-style yellow and black score boxes for Metacritic, Steam and Google Play, with verdicts and review counts.
- Steam requests carry an age-check cookie, so VR and mature games load without signing in.
- The Updates tab is now Downloads: active downloads, updates, and every installed app in a compact list (switchable).
- Optional floating dock in Settings (off by default). Smaller bottom bar labels. Search and Filters shortcuts removed from the home page.

## 0.23
- Steam stopped showing games lists to signed-out visitors, which is why linked accounts came up empty. Added **Sign in with Steam** (Steam's own login page, only the session cookie is kept), which brings in the full games list, playtime and achievements. Without signing in you still get the games visible on your profile, plus game, friend and badge counts. The app now tells you why a list is incomplete.
- Steam games show up in the library with their own filter, playtime and a "Playtime" sort.
- The Steam account page now looks like the Steam app's account page: profile header, stat boxes, a big blue button, a "My games" list and account rows.
- Settings redone for the Steam themes: large rows, grey section headers, blue checkmarks and switches.
- English is now the default language.
- Hours are read correctly no matter which number format Steam uses.
- The bag in the icon is 5% smaller.

## 0.22
- New download engine: a queue (two at a time), resume after pause, connection loss or app restart, automatic retries, a free space check, size and SHA-256 checks, and readable install errors. If an install gets cancelled the APK is kept, so retrying doesn't download it again.
- Per-app notifications with speed, time left, and pause and cancel buttons.
- The install button fills up as the download goes and walks through Queued → % → Verifying → Installing → Installed. Tap it to pause or resume.
- The library was rebuilt in Steam's style: last played card, recent row, filter chips with counts, collapsible groups, grid or list, five sort options, and a long-press menu. Apps installed elsewhere are listed too.
- Animated transitions between tabs and pages, and springy buttons.
- The icon's bag moved up so it sits centered.

## 0.21
- Icon: smaller bag, bigger gear.

## 0.20
- Uninstall from anywhere, the privacy report and reviews moved under the install panel, Google Play reviews, a bigger catalog that stays cached, a new icon (a gear inside a shopping bag), a new updates tab icon, and splash images cached in the background.

## 0.17 – 0.18
- Link Steam with just a profile ID (no API key), an empty search shows filter results, Steam-style search overlay with recent searches, a smaller button block on app pages.

## 0.16
- Live search with better ranking, ABI filtering for split APKs, a tidy button grid, real platform logos, reviews at the bottom, readable error messages, and a splash screen that no longer uses your icon pack.

## 0.15
- Fewer duplicate menu entries, badges and achievements merged, review retry, ABI-matched versions, Steam platform icons and SteamSpy estimates, and a privacy report.

## 0.14
- Fixed a crash on some Play app pages, app icons in notifications, reviews, a SteamDB section, system requirements, a gallery, Discover categories, and export/import of settings.

## 0.13 and earlier
- Steam colors sampled from real screenshots, a foreground download service, the Russo One logo, Steam store integration, theme textures, achievements, the about page, update checks, filters, Discover, install methods, Google sign-in, the wishlist and profile.
