package com.music.bitchord.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.asImage
import com.github.takahirom.roborazzi.captureRoboImage
import com.music.bitchord.data.canvas.AppleArtistArt
import com.music.bitchord.data.canvas.AppleArtistArtRepository
import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.data.lyrics.LyricsSource
import com.music.bitchord.data.model.BrowseItem
import com.music.bitchord.data.model.BrowseType
import com.music.bitchord.data.model.DetailPage
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.LibraryPage
import com.music.bitchord.data.model.LikeStatus
import com.music.bitchord.data.model.MoodGenre
import com.music.bitchord.data.model.MoodGenreSection
import com.music.bitchord.data.model.SearchFilter
import com.music.bitchord.data.model.SearchResult
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.SubscriptionState
import com.music.bitchord.data.model.UiState
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.LastPlayerScreen
import com.music.bitchord.playback.PlaybackPosition
import com.music.bitchord.ui.components.BottomFadeScrim
import com.music.bitchord.ui.components.BottomTab
import com.music.bitchord.ui.components.FloatingBottomBar
import com.music.bitchord.ui.components.MiniPlayer
import com.music.bitchord.ui.components.SongActionsMenu
import com.music.bitchord.ui.icons.BitChordIcons
import com.music.bitchord.ui.player.NowPlayingScreen
import com.music.bitchord.ui.theme.BitChordTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Music (phone) design renders at the Galaxy S21 FE's 1080x2340.
 *
 * EVERYTHING SHOWN IS SAMPLE DATA invented for these renders: made-up titles
 * and artists and abstract artwork generated on the build box. Nothing is read
 * from an account, library or the network, and nothing plays. The "DESIGN
 * PREVIEW" pill is drawn here, in the test, never in the app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@org.robolectric.annotation.ConscryptMode(org.robolectric.annotation.ConscryptMode.Mode.OFF)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-port-xxhdpi", application = Application::class)
class MusicPhoneShots {
    @get:Rule val compose = createComposeRule()
    private val out = File(System.getProperty("music.shots.dir") ?: "/workspace/bitchord-applemusic-shots/phone/raw")
    private fun art(i: Int) = "https://sample.invalid/amshots/art_%02d.png".format(i % 18)

    @OptIn(DelicateCoilApi::class, coil3.annotation.ExperimentalCoilApi::class)
    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val engine = coil3.test.FakeImageLoaderEngine.Builder().apply {
            for (i in 0 until 18) {
                val bytes = javaClass.classLoader!!.getResourceAsStream("amshots/art_%02d.png".format(i))!!.readBytes()
                val image = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size).asImage()
                val key = art(i)
                intercept(predicate = { d -> d is String && d.startsWith(key.substringBeforeLast('.')) }, image = image)
            }
            default(android.graphics.Bitmap.createBitmap(4, 4, android.graphics.Bitmap.Config.ARGB_8888).asImage())
        }.build()
        SingletonImageLoader.setUnsafe(ImageLoader.Builder(context).components { add(engine) }.coroutineContext(Dispatchers.Unconfined).build())
        out.mkdirs()
        com.music.bitchord.ui.AppUi.install(com.music.bitchord.ui.AndroidAppUiHost)
        com.music.bitchord.ui.player.PlayerPlatform.install(com.music.bitchord.ui.player.AndroidPlayerHost(context))
        AppSettings.lastPlayerScreen.value = LastPlayerScreen.MAIN
    }

    private fun settle() {
        repeat(4) { compose.waitForIdle(); Thread.sleep(250); compose.mainClock.advanceTimeBy(700) }
        compose.waitForIdle()
    }

    private fun shoot(name: String) {
        settle()
        compose.onRoot().captureRoboImage(File(out, "$name.png").absolutePath)
    }

    // ── Sample data ─────────────────────────────────────────────────────────

    private val songs = listOf(
        Song("s1", "Sunset Static", "The Lanterns", null, "3:41"),
        Song("s2", "Paper Satellites", "Nova Reyes", null, "4:02"),
        Song("s3", "Golden Hour Radio", "Kito & the Tide", null, "3:18"),
        Song("s4", "Midnight in Maboneng", "Lerato Sky", null, "5:06"),
        Song("s5", "Slow Motion City", "Arcade Bloom", null, "3:55"),
        Song("s6", "Velvet Weather", "Mira Okafor", null, "2:59"),
        Song("s7", "Northbound", "Harbour Lights", null, "4:27"),
        Song("s8", "Coastline Fever", "Jun & The Wild", null, "3:33"),
        Song("s9", "Low Tide Hymn", "Sable Avenue", null, "4:48"),
        Song("s10", "Glasshouse", "Ivory Coastline", null, "3:12"),
        Song("s11", "Afterglow FM", "Dune Theory", null, "3:47"),
        Song("s12", "Copper Skies", "Thabo Rivers", null, "4:10"),
    ).mapIndexed { i, s -> s.copy(thumbnailUrl = art(i)) }

    private fun item(i: Int, title: String, sub: String, video: Boolean = false, browse: String? = null) =
        ShelfItem(title = title, subtitle = sub, thumbnailUrl = art(i), videoId = if (video) "v$i" else null, browseId = browse ?: "MPRE$i")

    private val albums = listOf("Neon Harvest", "Blue Hour", "Static Bloom", "Rooftops", "Parallel", "Cassette Dreams", "Kinetic", "Lumen", "Tidal")
    private val albumArtists = listOf("Arcade Bloom", "Mira Okafor", "Dune Theory", "Thabo Rivers", "Nova Reyes", "The Lanterns", "Sable Avenue", "Harbour Lights", "Lerato Sky")

    private val shelves = listOf(
        HomeShelf("Top Picks for You", listOf(
            item(0, "Late Night Drive Mix", "Made for You", browse = "RDmix1"),
            item(4, "Sunday Morning Soul", "Playlist · 42 songs", browse = "VLp2"),
            item(10, "Afrobeats Rising", "Station", browse = "RDmix3"),
            item(2, "Favourites Mix", "Made for You", browse = "RDmix4"),
            item(6, "New Music Mix", "Made for You", browse = "RDmix5"),
        )),
        HomeShelf("Recently Played", (0 until 9).map { item(it + 3, songs[it].title, songs[it].artist) }),
        HomeShelf("New Releases", (0 until 9).map { item(it + 9, albums[it], albumArtists[it]) }),
        HomeShelf("Made for You", (0 until 6).map { item(it + 1, listOf("Chill Mix", "Get Up! Mix", "Friends Mix", "Discovery Mix", "Replay Mix", "Heartbreak Mix")[it], "Made for You", browse = "RDm$it") }),
    )

    private val tabs = listOf(
        BottomTab("Home", BitChordIcons.Home),
        BottomTab("Browse", BitChordIcons.TabExplore),
        BottomTab("Radio", BitChordIcons.TabRadio),
        BottomTab("Library", BitChordIcons.TabLibrary),
        BottomTab("Search", BitChordIcons.TabSearch),
    )

    private val pagePadding = PaddingValues(top = 44.dp, bottom = 170.dp)

    // ── Frame: page, then the chrome MainActivity stacks over it ─────────────

    @Composable
    private fun Frame(tab: Int?, nowPlaying: Song? = songs[1], overlay: (@Composable () -> Unit)? = null, content: @Composable () -> Unit) {
        BitChordTheme(darkTheme = true) {
            val haze = remember { HazeState() }
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                Box(Modifier.fillMaxSize().hazeSource(haze)) { content() }
                if (tab != null) {
                    BottomFadeScrim(withMiniPlayer = nowPlaying != null, modifier = Modifier.align(Alignment.BottomCenter))
                    Column(
                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (nowPlaying != null) {
                            MiniPlayer(song = nowPlaying, isPlaying = true, isLoading = false, hazeState = haze,
                                onPlayPause = {}, onNext = {}, onPrevious = {}, onExpand = {}, modifier = Modifier.fillMaxWidth())
                        }
                        FloatingBottomBar(tabs = tabs, selectedIndex = tab, onTabSelected = {}, hazeState = haze)
                    }
                }
                if (overlay != null) Box(Modifier.fillMaxSize().zIndex(20f)) { overlay() }
                Label(Modifier.align(Alignment.TopCenter).zIndex(30f))
            }
        }
    }

    @Composable
    private fun Label(modifier: Modifier) {
        Text(
            "DESIGN PREVIEW · SAMPLE DATA",
            fontSize = 9.sp, color = Color.White.copy(alpha = 0.85f),
            modifier = modifier.padding(top = 8.dp).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }

    // ── Screens ─────────────────────────────────────────────────────────────

    @Test fun p01_home() {
        compose.setContent {
            Frame(0) {
                HomeScreen(
                    state = UiState.Success(shelves), listState = rememberLazyListState(),
                    onItemClick = { _, _ -> }, onRetry = {}, refreshing = false, onRefresh = {},
                    pullState = rememberPullToRefreshState(), contentPadding = pagePadding,
                    title = "Home", currentSong = songs[1], isPlaying = true, listenerName = "Alex",
                )
            }
        }
        shoot("p01_home")
    }

    private val moods = listOf("Chill", "Workout", "Focus", "Party", "Romance", "Sleep", "Commute", "Feel Good", "Amapiano", "Hip-Hop", "R&B & Soul", "Jazz", "Gqom", "Pop", "Rock", "Classical")
        .mapIndexed { i, t -> MoodGenre(t, "FEmusic_moods$i", "p$i", thumbnailUrl = art(i + 2), stripeColor = listOf(0xFFFA2D48, 0xFFFF9F0A, 0xFF0A84FF, 0xFF30D158, 0xFFBF5AF2, 0xFFFFD60A, 0xFF64D2FF, 0xFFFF375F)[i % 8]) }

    @Test fun p02_browse() {
        compose.setContent {
            Frame(1) {
                ExploreScreen(
                    state = UiState.Success(listOf(MoodGenreSection("Moods & Genres", moods))), listState = rememberLazyListState(),
                    onCategoryClick = {}, onRetry = {}, refreshing = false, onRefresh = {}, pullState = rememberPullToRefreshState(),
                    contentPadding = pagePadding,
                )
            }
        }
        shoot("p02_browse")
    }

    @Test fun p03_library() {
        val page = LibraryPage(
            likedSongs = songs.take(6), librarySongs = songs,
            shelves = listOf(
                HomeShelf("Playlists", (0 until 8).map { item(it + 1, listOf("Road Trip", "Braai Sundays", "Gym Rotation", "Deep Focus", "Throwbacks", "Rainy Days", "Dinner Jazz", "Amapiano Nights")[it], "Alex", browse = "VLpl$it") }),
                HomeShelf("Albums", (0 until 8).map { item(it + 6, albums[it], albumArtists[it]) }),
                HomeShelf("Artists", (0 until 8).map { item(it + 3, songs[it].artist, "", browse = "UCa$it") }),
            ),
        )
        compose.setContent {
            Frame(3) {
                LibraryScreen(
                    signedIn = true, state = UiState.Success(page), listState = rememberLazyListState(),
                    onShelfItemClick = {}, onShelfItemLongPress = {}, onNewPlaylist = {}, onShowAll = {}, replay = {},
                    onSignIn = {}, onRetry = {}, refreshing = false, onRefresh = {}, pullState = rememberPullToRefreshState(),
                    contentPadding = pagePadding,
                    links = listOf(
                        LibraryLink(item(0, "Downloaded", "", browse = "local:downloads"), BitChordIcons.TabLibrary),
                        LibraryLink(item(1, "On This Phone", "", browse = "local:device"), BitChordIcons.MusicNote),
                    ),
                    deviceItems = emptyList(),
                )
            }
        }
        shoot("p03_library")
    }

    private val results = listOf<SearchResult>(
        SearchResult.TopTrack(songs[0]),
        SearchResult.Browse(BrowseItem("UCx1", "The Lanterns", "Artist", art(3), BrowseType.ARTIST)),
        SearchResult.Browse(BrowseItem("MPREx1", "Sunset Static", "Album · The Lanterns", art(0), BrowseType.ALBUM)),
        SearchResult.Track(songs[4]), SearchResult.Track(songs[6]), SearchResult.Track(songs[8]),
        SearchResult.Track(songs[1]), SearchResult.Track(songs[3]),
        SearchResult.Browse(BrowseItem("VLx1", "Sunset Drive", "Playlist · 38 songs", art(13), BrowseType.PLAYLIST)),
    )

    @Test fun p04_search() {
        compose.setContent {
            Frame(4) {
                SearchScreen(
                    query = "sunset", onQueryChange = {}, filter = SearchFilter.ALL, currentSong = songs[1], isPlaying = true,
                    onFilterChange = {}, results = UiState.Success(results), loadingMore = false, onLoadMore = {},
                    listState = rememberLazyListState(), scrollResetTrigger = 0, focusRequested = false, onFocusHandled = {},
                    onSongClick = { _, _ -> }, onSongLongPress = {}, onSongSwipe = {}, onTopResultPlay = {}, onTopResultPlaylist = {},
                    onBrowseClick = {}, history = emptyList(), suggestions = emptyList(), typeaheadResults = emptyList(),
                    onSubmit = {}, onSuggestionClick = {}, onHistoryClick = {}, onHistoryRemove = {}, onHistoryClear = {},
                    contentPadding = PaddingValues(bottom = 170.dp), topPadding = 44.dp,
                )
            }
        }
        shoot("p04_search_results")
    }

    private val albumPage = DetailPage(
        browseId = "MPREb_sample", title = "Neon Harvest", subtitle = "Arcade Bloom · Album · 2025",
        thumbnailUrl = art(5), songs = UiState.Success(songs.map { it.copy(artist = "Arcade Bloom", thumbnailUrl = art(5)) }), type = BrowseType.ALBUM,
        description = "Arcade Bloom's third record trades bedroom synths for live drums, warm bass and late-night city sketches.",
        sections = listOf(HomeShelf("More by Arcade Bloom", (0 until 8).map { item(it + 8, albums[(it + 2) % albums.size], "Album · 20${10 + it}") })),
    )
    private val playlistPage = DetailPage(
        browseId = "VLsample", title = "Sunday Morning Soul", subtitle = "Alex",
        thumbnailUrl = art(4), songs = UiState.Success(songs), type = BrowseType.PLAYLIST,
        description = "Slow coffee, open windows and a little gospel. Updated every Sunday.",
    )
    private val artistPage = DetailPage(
        browseId = "UCsampleArtist", title = "Arcade Bloom", subtitle = "Artist", thumbnailUrl = art(7),
        songs = UiState.Success(songs.mapIndexed { i, s -> s.copy(artist = "Arcade Bloom", thumbnailUrl = art(i + 3)) }),
        type = BrowseType.ARTIST,
        description = "Arcade Bloom make wide-screen pop from a shared flat in Braamfontein.",
        monthlyListenerCount = "1.4M monthly listeners", subscriberCountText = "320K followers",
        subscription = SubscriptionState("UCsampleArtist", subscribed = false),
        sections = listOf(
            HomeShelf("Albums", (0 until 8).map { item(it + 8, albums[it], "Album · 20${25 - it}", browse = "MPREb$it") }),
            HomeShelf("Singles & EPs", (0 until 8).map { item(it + 2, songs[it].title, "Single · 20${25 - it}", browse = "MPREs$it") }),
        ),
    )

    private fun primeArtistArt(browseId: String) {
        val sample = AppleArtistArt(heroUrl = art(7), logoUrl = null, logoAspect = 1f, videoUrl = null, background = 0xFF2A1020.toInt(), accent = 0xFFFA2D48.toInt(), keyColor = null)
        val cacheField = AppleArtistArtRepository::class.java.getDeclaredField("cache").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val cache = cacheField.get(AppleArtistArtRepository) as MutableMap<String, Any?>
        val entry = Class.forName("com.music.bitchord.data.canvas.AppleArtistArtRepository\$Entry")
            .declaredConstructors.first().apply { isAccessible = true }.newInstance(sample)
        cache[browseId] = entry
    }

    private fun detail(page: DetailPage, tab: Int, name: String) {
        compose.setContent {
            Frame(tab) {
                DetailScreen(
                    page = page, currentSong = songs[1], isPlaying = true,
                    onSongClick = { _, _ -> }, onSongLongPress = {}, onSongSwipe = {}, onShuffle = {}, onPlay = {},
                    onSectionItemClick = {}, onArtistClick = { _, _ -> }, onAddSuggested = {},
                    contentPadding = PaddingValues(bottom = 170.dp),
                )
            }
        }
        shoot(name)
    }

    @Test fun p05_album() = detail(albumPage, 0, "p05_album")
    @Test fun p06_playlist() = detail(playlistPage, 3, "p06_playlist")
    @Test fun p07_artist() { primeArtistArt(artistPage.browseId); detail(artistPage, 4, "p07_artist") }

    private val lyrics = listOf(
        LyricLine(0, "Streetlights hum a quiet tune"),
        LyricLine(4_000, "We drive until the sky turns blue"),
        LyricLine(8_000, "Every window holds a light"),
        LyricLine(12_000, "Sunset static, stay the night"),
        LyricLine(16_000, "Radio low, the city sleeps"),
        LyricLine(20_000, "Keep the promises we keep"),
        LyricLine(24_000, "Hold the moment, let it ring"),
        LyricLine(28_000, "Sunset static, everything"),
    )

    private fun nowPlaying(screen: LastPlayerScreen, name: String) {
        AppSettings.lastPlayerScreen.value = screen
        val position = PlaybackPosition().apply { report(9_500L, isPlaying = true) }
        // The player animates for ever (artwork motion, lyric clock), so its
        // frames are stepped by hand rather than waited out.
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Frame(null) {
                NowPlayingScreen(
                    song = songs[0], isPlaying = true, isLoading = false, position = position, durationMs = 221_000L,
                    audioVersionSwitching = false, qualityUpgraded = false, queue = songs, queueIndex = 0,
                    hasPrevious = false, hasNext = true, repeatMode = 0, shuffleEnabled = false, autoplayEnabled = true,
                    signedIn = true, accountName = "Alex", likeStatus = LikeStatus.LIKE,
                    onToggleLike = {}, onPlayPause = {}, onNext = {}, onPrevious = {}, previousRestarts = { false },
                    currentPlaybackSong = { songs[0] }, onBlockedControl = {}, onSeek = {}, onSeekFraction = {},
                    onToggleShuffle = {}, onCycleRepeat = {}, onToggleAutoplay = {}, onJumpTo = {}, onRemoveFromQueue = {},
                    onMoveInQueue = { _, _ -> }, onClearQueue = {}, onOpenMenu = {}, onOpenAlbum = {}, onOpenArtist = { _, _ -> },
                    onOpenPlaybackSource = {}, onListenTogether = {},
                    lyrics = lyrics, lyricsSource = LyricsSource.entries.first(), lyricsProviderStates = emptyMap(),
                    onSelectLyricsProvider = {}, lyricsUnavailable = false, lyricsOffsetOpen = false, onDismissLyricsOffset = {},
                    windowWidth = 360.dp, windowHeight = 780.dp,
                )
            }
        }
        repeat(30) { compose.mainClock.advanceTimeBy(250); Thread.sleep(300) }
        compose.onRoot().captureRoboImage(File(out, "$name.png").absolutePath)
    }

    @Test fun p08_now_playing() = nowPlaying(LastPlayerScreen.MAIN, "p08_now_playing")
    @Test fun p09_lyrics() = nowPlaying(LastPlayerScreen.LYRICS, "p09_now_playing_lyrics")

    @Test fun p10_song_menu() {
        compose.setContent {
            Frame(0, overlay = {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))) {
                    // The popover the app hangs this off a row's ⋮: a dark frosted iOS panel.
                    Box(
                        Modifier.align(Alignment.CenterEnd).padding(end = 12.dp, top = 120.dp)
                            .width(260.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xF22A2A2D)),
                    ) {
                    SongActionsMenu(
                        song = songs[3], signedIn = true, likeStatus = LikeStatus.INDIFFERENT,
                        onPlayNext = {}, onAddToQueue = {}, onStartRadio = {}, onDownload = {}, onToggleLike = {},
                        onToggleDislike = {}, onAddToPlaylist = {}, onOpenAlbum = {}, onOpenArtist = {},
                        onShare = {},
                    )
                    }
                }
            }) {
                HomeScreen(
                    state = UiState.Success(shelves), listState = rememberLazyListState(),
                    onItemClick = { _, _ -> }, onRetry = {}, refreshing = false, onRefresh = {},
                    pullState = rememberPullToRefreshState(), contentPadding = pagePadding, title = "Home",
                )
            }
        }
        shoot("p10_song_actions_menu")
    }

    private fun settings(name: String, scrollTo: String?) {
        val context = ApplicationProvider.getApplicationContext<Application>()
        AppSettings.init(context, com.music.bitchord.auth.AuthStore(context))
        compose.setContent {
            Frame(3, nowPlaying = null) {
                SettingsScreen(
                    windowWidth = 360.dp, signedIn = false, account = null, onSignIn = {}, onSignOut = {},
                    onAccountScrobbling = {}, onEqualizer = {}, onOpenReplay = {}, onDriveBackup = {}, onLyricsSources = {},
                    onTranslationLanguage = {}, onSources = {}, onListenTogether = {}, onWearOs = {}, onSpotifyCanvasAuth = {},
                    onAppLanguage = {}, onEditSignatureApi = {}, onConfirmBitPerfect = {}, onConfirmFixedVolume = {},
                    contentPadding = PaddingValues(top = 44.dp, bottom = 140.dp),
                )
            }
        }
        settle()
        if (scrollTo != null) {
            compose.onAllNodes(androidx.compose.ui.test.hasScrollAction()).onFirst()
                .performScrollToNode(androidx.compose.ui.test.hasText(scrollTo, substring = true))
            repeat(3) {
                compose.onAllNodes(androidx.compose.ui.test.hasScrollAction()).onFirst()
                    .performTouchInput { swipeUp() }
                settle()
            }
        }
        shoot(name)
    }

    @Test fun p11_settings() = settings("p11_settings", null)
    @Test fun p12_settings_about() = settings("p12_settings_bottom_licence_no_updates", "Free software")
}
