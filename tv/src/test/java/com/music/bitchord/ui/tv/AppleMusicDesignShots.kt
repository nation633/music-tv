package com.music.bitchord.ui.tv

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.printToString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.asImage
import coil3.annotation.DelicateCoilApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.data.model.DetailPage
import com.music.bitchord.data.model.SubscriptionState
import com.music.bitchord.data.model.UserPlaylist
import com.music.bitchord.data.canvas.AppleArtistArt
import com.music.bitchord.data.canvas.AppleArtistArtRepository
import com.music.bitchord.ui.tv.components.LocalTvDialogInline
import com.music.bitchord.ui.tv.dialogs.TvAboutDialog
import com.music.bitchord.ui.tv.dialogs.TvAccountSettingsDialog
import com.music.bitchord.ui.tv.dialogs.TvAddToPlaylistSheet
import com.music.bitchord.ui.tv.dialogs.TvEqualizerDialog
import com.music.bitchord.ui.tv.dialogs.TvPhoneSignInContent
import com.music.bitchord.ui.tv.dialogs.TvPinDialog
import com.music.bitchord.ui.tv.dialogs.TvProfileSwitcherPreview
import com.music.bitchord.ui.tv.dialogs.TvRefreshRateDialog
import com.music.bitchord.ui.tv.dialogs.TvSignInChooseContent
import com.music.bitchord.ui.tv.dialogs.TvSleepTimerDialog
import com.music.bitchord.ui.tv.dialogs.TvSongActionMenuContent
import com.music.bitchord.ui.tv.dialogs.TvThemeDialog
import com.music.bitchord.ui.tv.onboarding.SetupStep
import com.music.bitchord.ui.tv.onboarding.TvPreferencesStep
import com.music.bitchord.ui.tv.onboarding.TvSetupStepContent
import com.music.bitchord.ui.tv.onboarding.TvSignInPage
import com.music.bitchord.ui.tv.screens.TvArtistContent
import com.music.bitchord.ui.tv.screens.TvReleaseContent
import com.music.bitchord.ui.tv.personalization.AppThemeOption
import com.music.bitchord.ui.tv.handoff.MusicDevice
import com.music.bitchord.ui.tv.handoff.MusicDeviceKind
import com.music.bitchord.ui.tv.handoff.MusicDeviceState
import com.music.bitchord.ui.tv.handoff.TvContinueBanner
import com.music.bitchord.ui.tv.handoff.TvContinueOnSheet
import com.music.bitchord.ui.tv.handoff.TvDevicesSettings
import com.music.bitchord.ui.tv.handoff.TvHandoffPrompt
import com.music.bitchord.ui.tv.handoff.TvMovedNotice
import com.music.bitchord.ui.tv.handoff.TvSameLibraryStrip
import com.music.bitchord.data.model.BrowseItem
import com.music.bitchord.data.model.BrowseType
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.SearchFilter
import com.music.bitchord.data.model.SearchResult
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.UiState
import com.music.bitchord.data.model.MoodGenre
import com.music.bitchord.data.model.MoodGenreSection
import com.music.bitchord.playback.PlaybackPosition
import com.music.bitchord.ui.tv.components.LocalTvChrome
import com.music.bitchord.ui.tv.components.TvChrome
import com.music.bitchord.ui.tv.player.TvNowPlayingStage
import com.music.bitchord.ui.tv.player.TvPlayerBackground
import com.music.bitchord.ui.tv.player.TvTransport
import com.music.bitchord.ui.tv.player.TvUpNext
import com.music.bitchord.ui.tv.screens.LibraryCategory
import com.music.bitchord.ui.tv.screens.TvHomeHeader
import com.music.bitchord.ui.tv.screens.TvLibraryContent
import com.music.bitchord.ui.tv.screens.TvLibraryGrid
import com.music.bitchord.ui.tv.screens.TvLibrarySongs
import com.music.bitchord.ui.tv.screens.TvMoodGrid
import com.music.bitchord.ui.tv.screens.TvSearchContent
import com.music.bitchord.ui.tv.screens.TvSettingsContent
import com.music.bitchord.ui.tv.screens.TvShelfFeed
import com.music.bitchord.ui.tv.screens.deduplicated
import com.music.bitchord.ui.tv.screens.splitHomeHero
import com.music.bitchord.ui.tv.theme.BitChordTvTheme
import com.music.bitchord.data.settings.TvPlayerStyle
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
 * Apple Music design renders of the BitChord TV screens at 1920x1080
 * (960x540 dp at xhdpi, the TV's own density bucket).
 *
 * EVERYTHING SHOWN IS SAMPLE DATA invented for these renders: made-up titles
 * and artists, and abstract artwork generated on the build box. Nothing here is
 * read from the user's library, account or the network, and nothing is played.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w960dp-h540dp-land-television-xhdpi", application = Application::class)
class AppleMusicDesignShots {
    @get:Rule val compose = createComposeRule()

    private val out = File(System.getProperty("am.shots.dir") ?: "/workspace/bitchord-applemusic-shots/raw")

    private fun art(i: Int): String = "https://sample.invalid/amshots/art_%02d.png".format(i % 18)

    @OptIn(DelicateCoilApi::class, coil3.annotation.ExperimentalCoilApi::class)
    @Before
    fun loader() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        // Sample artwork only: every image request is answered from the PNGs
        // generated for these renders, so nothing is fetched from the network.
        val engine = coil3.test.FakeImageLoaderEngine.Builder().apply {
            for (i in 0 until 18) {
                val name = "amshots/art_%02d.png".format(i)
                val bytes = javaClass.classLoader!!.getResourceAsStream(name)!!.readBytes()
                val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                val image = bitmap.asImage()
                val key = art(i)
                intercept(predicate = { data -> data is String && data.startsWith(key.substringBeforeLast('.')) }, image = image)
            }
            default(android.graphics.Bitmap.createBitmap(4, 4, android.graphics.Bitmap.Config.ARGB_8888).asImage())
        }.build()
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(context)
                .components { add(engine) }
                .coroutineContext(Dispatchers.Unconfined)
                .build(),
        )
        out.mkdirs()
        // The shared lyrics/player UI reads its platform hooks from here, as the
        // real Application installs them at start-up.
        com.music.bitchord.ui.player.PlayerPlatform.install(com.music.bitchord.ui.player.AndroidPlayerHost(context))
    }

    private fun settle() {
        repeat(4) {
            compose.waitForIdle()
            Thread.sleep(250)
            compose.mainClock.advanceTimeBy(700)
        }
        compose.waitForIdle()
    }

    private fun shoot(name: String) {
        settle()
        compose.onRoot().captureRoboImage(File(out, "$name.png").absolutePath)
    }

    private fun focusText(text: String) {
        val focusable = androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsActions.RequestFocus)
        compose.onAllNodes(
            focusable and (androidx.compose.ui.test.hasText(text) or androidx.compose.ui.test.hasContentDescription(text) or androidx.compose.ui.test.hasAnyDescendant(androidx.compose.ui.test.hasContentDescription(text)) or androidx.compose.ui.test.hasAnyDescendant(androidx.compose.ui.test.hasText(text))),
            useUnmergedTree = true,
        ).onLast().performSemanticsAction(SemanticsActions.RequestFocus)
    }

    /** A press of the remote's D-pad, as the TV would deliver it. */
    @OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
    private fun press(key: androidx.compose.ui.input.key.Key, times: Int = 1) {
        repeat(times) {
            compose.onRoot().performKeyInput { pressKey(key) }
            settle()
        }
    }

    /** Brings an item of a lazy page into view (it isn't composed until it is), then focuses it. */
    private fun scrollAndFocus(text: String) {
        compose.onAllNodes(androidx.compose.ui.test.hasScrollAction()).onFirst()
            .performScrollToNode(androidx.compose.ui.test.hasText(text))
        settle()
        runCatching { focusText(text) }.onFailure {
            File("/workspace/bitchord-applemusic-r2-tree.txt").writeText(compose.onRoot().printToString(Int.MAX_VALUE))
            throw it
        }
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

    private val shelves = listOf(
        HomeShelf(
            "Top Picks for You",
            listOf(
                item(0, "Late Night Drive Mix", "Made for You · Updated today", browse = "RDmix1"),
                item(4, "Sunday Morning Soul", "Playlist · 42 songs", browse = "VLp2"),
                item(10, "Afrobeats Rising", "Station · Mixed for you", browse = "RDmix3"),
                item(2, "Favourites Mix", "Made for You", browse = "RDmix4"),
                item(6, "New Music Mix", "Made for You", browse = "RDmix5"),
                item(12, "Chill Mix", "Made for You", browse = "RDmix6"),
                item(8, "Get Up! Mix", "Made for You", browse = "RDmix7"),
                item(14, "Friends Mix", "Made for You", browse = "RDmix8"),
            ),
        ),
        HomeShelf(
            "Recently Played",
            (0 until 9).map { item(it + 3, songs[it % songs.size].title, songs[it % songs.size].artist) },
        ),
        HomeShelf(
            "New Releases",
            (0 until 9).map { item(it + 9, listOf("Neon Harvest", "Blue Hour", "Static Bloom", "Rooftops", "Parallel", "Cassette Dreams", "Kinetic", "Lumen", "Tidal")[it], listOf("Arcade Bloom", "Mira Okafor", "Dune Theory", "Thabo Rivers", "Nova Reyes", "The Lanterns", "Sable Avenue", "Harbour Lights", "Lerato Sky")[it]) },
        ),
    )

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

    /** A TV is driven by a D-pad: render in keyboard input mode so focus (and its lift) shows. */
    @OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
    @Composable
    private fun DpadMode() {
        val inputMode = androidx.compose.ui.platform.LocalInputModeManager.current
        androidx.compose.runtime.SideEffect { inputMode.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard) }
    }

    // ── Frame ───────────────────────────────────────────────────────────────

    @Composable
    private fun Frame(
        destination: TvDestination,
        nowPlaying: Song? = songs[0],
        bar: Boolean = true,
        barFocus: FocusRequester = remember { FocusRequester() },
        overlay: (@Composable () -> Unit)? = null,
        content: @Composable () -> Unit,
    ) {
        BitChordTvTheme {
            DpadMode()
            val chrome = remember { TvChrome() }
            CompositionLocalProvider(LocalTvChrome provides chrome) {
                Box(Modifier.fillMaxSize().tvCanvas(nowPlaying?.thumbnailUrl)) {
                    content()
                    // As in the app: the bar steps aside once the page scrolls under it.
                    if (bar && !chrome.contentScrolled) {
                        TvTopBarContent(
                            destination = destination,
                            avatarUrl = art(15),
                            tabFocus = barFocus,
                            contentFocus = null,
                            onSelect = {},
                            nowPlaying = nowPlaying,
                            isPlaying = true,
                            onOpenNowPlaying = {},
                            onOpenAccount = {},
                            modifier = Modifier.align(Alignment.TopCenter).zIndex(10f),
                        )
                    }
                    // An alert or sheet, drawn in place (a dialog window isn't part of
                    // the composition a render captures) above the bar.
                    if (overlay != null) {
                        CompositionLocalProvider(LocalTvDialogInline provides true) {
                            Box(Modifier.fillMaxSize().zIndex(20f)) { overlay() }
                        }
                    }
                }
            }
        }
    }

    // ── Screens ─────────────────────────────────────────────────────────────

    @Test fun s01_home_hero_focused() {
        compose.setContent {
            Frame(TvDestination.HOME) {
                val split = splitHomeHero(shelves)
                TvShelfFeed(
                    shelves = split.shelves,
                    header = { TvHomeHeader(hero = split.hero, onItem = {}) },
                    onPlaySong = {}, onSongMenu = {}, onNavigateToDetail = { _, _, _, _, _ -> },
                    picksFirst = true,
                )
            }
        }
        settle()
        focusText("Late Night Drive Mix")
        shoot("01_home_listen_now_hero_focused")
    }

    @Test fun s02_home_tabbar_focused() {
        compose.setContent {
            Frame(TvDestination.HOME) {
                val split = splitHomeHero(shelves)
                TvShelfFeed(
                    shelves = split.shelves,
                    header = { TvHomeHeader(hero = split.hero, onItem = {}) },
                    onPlaySong = {}, onSongMenu = {}, onNavigateToDetail = { _, _, _, _, _ -> },
                    picksFirst = true,
                )
            }
        }
        settle()
        focusText("Home")
        shoot("02_home_tab_bar_focused")
    }

    @Test fun s03_home_shelf_focused() {
        compose.setContent {
            Frame(TvDestination.HOME) {
                val split = splitHomeHero(shelves)
                TvShelfFeed(
                    shelves = split.shelves,
                    header = { TvHomeHeader(hero = split.hero, onItem = {}) },
                    onPlaySong = {}, onSongMenu = {}, onNavigateToDetail = { _, _, _, _, _ -> },
                    picksFirst = true,
                )
            }
        }
        settle()
        focusText("Favourites Mix")
        shoot("03_home_shelves_card_focused")
    }

    @Test fun s04_browse() {
        val moods = listOf("Chill", "Workout", "Focus", "Party", "Romance", "Sleep", "Commute", "Feel Good", "Amapiano", "Hip-Hop", "R&B & Soul", "Jazz", "Gqom", "Pop", "Rock", "Classical")
            .mapIndexed { i, t -> MoodGenre(t, "FEmusic_moods$i", "p$i", thumbnailUrl = art(i + 2), stripeColor = listOf(0xFFFA2D48, 0xFFFF9F0A, 0xFF0A84FF, 0xFF30D158, 0xFFBF5AF2, 0xFFFFD60A, 0xFF64D2FF, 0xFFFF375F)[i % 8]) }
        compose.setContent {
            Frame(TvDestination.EXPLORE) {
                TvMoodGrid(state = UiState.Success(listOf(MoodGenreSection("Moods & Genres", moods))), onCategory = {}, onRetry = {})
            }
        }
        settle()
        focusText("Workout")
        shoot("04_browse_categories")
    }

    private val libraryCategories = listOf(
        LibraryCategory.RecentlyPlayed,
        LibraryCategory.Liked,
        LibraryCategory.Songs,
        LibraryCategory.Collection(HomeShelf("Playlists", (0 until 10).map { item(it + 1, listOf("Road Trip", "Braai Sundays", "Gym Rotation", "Deep Focus", "Throwbacks", "Rainy Days", "Dinner Jazz", "Amapiano Nights", "Coding Flow", "Kids' Car Songs")[it], "Playlist · Alex", browse = "VLpl$it") })),
        LibraryCategory.Collection(HomeShelf("Albums", (0 until 10).map { item(it + 6, listOf("Neon Harvest", "Blue Hour", "Static Bloom", "Rooftops", "Parallel", "Cassette Dreams", "Kinetic", "Lumen", "Tidal", "Glasshouse")[it], listOf("Arcade Bloom", "Mira Okafor", "Dune Theory", "Thabo Rivers", "Nova Reyes", "The Lanterns", "Sable Avenue", "Harbour Lights", "Lerato Sky", "Ivory Coastline")[it]) })),
        LibraryCategory.Collection(HomeShelf("Artists", (0 until 10).map { item(it + 3, songs[it].artist, "", browse = "UCa$it") })),
    )

    private fun library(selected: Int, focus: String?, name: String) {
        compose.setContent {
            Frame(TvDestination.LIBRARY) {
                TvLibraryContent(
                    categories = libraryCategories,
                    selected = libraryCategories[selected],
                    onSelect = {}, signedIn = true,
                    onOpenDownloads = {}, onOpenDevice = {}, onOpenAccount = {},
                ) { category ->
                    when (category) {
                        is LibraryCategory.Collection -> TvLibraryGrid(shelf = category.shelf, onPlaySong = {}, onNavigateToDetail = { _, _, _, _, _ -> })
                        else -> TvLibrarySongs(songs = songs, playingId = "s1", isPlaying = true, onPlay = { _, _ -> }, onSongMenu = {})
                    }
                }
            }
        }
        settle()
        if (focus != null) focusText(focus)
        shoot(name)
    }

    @Test fun s05_library_songs() = library(0, "Paper Satellites", "05_library_recently_played_songs")
    @Test fun s06_library_albums() = library(4, "Albums", "06_library_albums_category_focused")
    @Test fun s07_library_artists() = library(5, null, "07_library_artists")

    @Test fun s08_search_results() {
        val results = listOf<SearchResult>(
            SearchResult.TopTrack(songs[0]),
            SearchResult.Browse(BrowseItem("UCx1", "The Lanterns", "Artist", art(3), BrowseType.ARTIST)),
            SearchResult.Browse(BrowseItem("MPREx1", "Sunset Static", "Album · The Lanterns", art(0), BrowseType.ALBUM)),
            SearchResult.Track(songs[4]), SearchResult.Track(songs[6]), SearchResult.Track(songs[8]),
            SearchResult.Track(songs[1]), SearchResult.Track(songs[3]), SearchResult.Track(songs[10]),
            SearchResult.Browse(BrowseItem("VLx1", "Sunset Drive", "Playlist · 38 songs", art(13), BrowseType.PLAYLIST)),
            SearchResult.Browse(BrowseItem("MPREx2", "Static Bloom", "Album · Dune Theory", art(11), BrowseType.ALBUM)),
            SearchResult.Browse(BrowseItem("UCx2", "Sunset Avenue", "Artist", art(9), BrowseType.ARTIST)),
        )
        compose.setContent {
            Frame(TvDestination.SEARCH) {
                TvSearchContent(
                    query = "sunset", onQueryChange = {}, onSubmit = {},
                    resultsState = UiState.Success(results), deduped = results.deduplicated(),
                    filter = SearchFilter.ALL, onFilterChange = {},
                    suggestions = emptyList(), onSuggestion = {},
                    history = emptyList(), onHistory = {}, onClearHistory = {},
                    loadingMore = false, onRetry = {}, playResult = {}, openBrowse = {}, onSongMenu = {},
                    listState = rememberLazyListState(),
                )
            }
        }
        settle()
        focusText("Sunset Static")
        shoot("08_search_results")
    }

    private fun nowPlaying(controls: Boolean, withLyrics: Boolean, upNext: Boolean, name: String) {
        val song = songs[0].copy(albumName = "Sunset Static")
        val position = PlaybackPosition().apply { report(13_500L, isPlaying = false) }
        val scrubber = FocusRequester()
        compose.setContent {
            BitChordTvTheme {
                DpadMode()
                CompositionLocalProvider(LocalTvChrome provides remember { TvChrome() }) {
                    Box(Modifier.fillMaxSize()) {
                        TvPlayerBackground(artworkUrl = song.thumbnailUrl, style = TvPlayerStyle.entries.first())
                        TvNowPlayingStage(
                            song = song, isPlaying = false, position = position,
                            lyrics = if (withLyrics) lyrics else emptyList(), showLyrics = withLyrics,
                            lyricsLoading = false, controlsVisible = controls, onSeek = {},
                            // As the player does while Up Next is open.
                            modifier = Modifier.graphicsLayer { alpha = if (upNext) 0.12f else 1f },
                        )
                        if (controls) {
                            Box(Modifier.align(Alignment.BottomCenter)) {
                                TvTransport(
                                    song = song, isPlaying = false, isLoading = false, position = position,
                                    durationMs = 221_000L, scrubTarget = null, isLiked = true,
                                    lyricsAvailable = withLyrics, lyricsOn = withLyrics, upNextOpen = upNext,
                                    scrubberFocus = scrubber,
                                    onScrub = {}, onSelectOnScrubber = {}, onOpenUpNext = {}, onToggleLike = {},
                                    onToggleLyrics = {}, onToggleUpNext = {}, onMore = {},
                                    upNext = {
                                        TvUpNext(
                                            queue = songs, currentIndex = 0, shuffle = false, repeatMode = 0, autoplay = true,
                                            firstCardFocus = remember { FocusRequester() },
                                            onJump = {}, onToggleShuffle = {}, onCycleRepeat = {}, onToggleAutoplay = {},
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
        settle()
        if (controls) compose.runOnIdle { runCatching { scrubber.requestFocus() } }
        shoot(name)
    }

    @Test fun s09_now_playing_lyrics() = nowPlaying(controls = false, withLyrics = true, upNext = false, name = "09_now_playing_lyrics")
    @Test fun s10_now_playing_transport() = nowPlaying(controls = true, withLyrics = true, upNext = false, name = "10_now_playing_transport_controls")
    @Test fun s11_now_playing_no_lyrics() = nowPlaying(controls = false, withLyrics = false, upNext = false, name = "11_now_playing_artwork_only")
    @Test fun s12_now_playing_up_next() = nowPlaying(controls = true, withLyrics = false, upNext = true, name = "12_now_playing_up_next")

    @Test fun s13_settings() {
        compose.setContent {
            Frame(TvDestination.SETTINGS) {
                TvSettingsContent(signedIn = true, accountName = "Alex", onOpenAccount = {}, onRunSetupAgain = {})
            }
        }
        settle()
        focusText("Automix")
        shoot("13_settings")
    }

    // ── Round 2: album, playlist, artist, pop-ups, setup ─────────────────────

    private val noNav: (String, String, String, String?, BrowseType) -> Unit = { _, _, _, _, _ -> }

    private val albumSongs = songs.mapIndexed { i, s ->
        s.copy(artist = "Arcade Bloom", thumbnailUrl = art(5), durationText = s.durationText)
    }

    private val albumPage = DetailPage(
        browseId = "MPREb_sample", title = "Neon Harvest", subtitle = "Arcade Bloom · Album · 2025",
        thumbnailUrl = art(5), songs = UiState.Success(albumSongs), type = BrowseType.ALBUM,
        description = "Arcade Bloom's third record trades the bedroom synths of their debut for live drums, " +
            "warm bass and late-night city sketches recorded across Johannesburg and Cape Town.",
        sections = listOf(
            HomeShelf(
                "More by Arcade Bloom",
                (0 until 8).map { item(it + 8, listOf("Static Bloom", "Rooftops", "Parallel", "Kinetic", "Lumen", "Tidal", "Glasshouse", "Blue Hour")[it], "Album · 20${10 + it}") },
            ),
        ),
    )

    private val playlistPage = DetailPage(
        browseId = "VLsample", title = "Sunday Morning Soul", subtitle = "Alex",
        thumbnailUrl = art(4), songs = UiState.Success(songs), type = BrowseType.PLAYLIST,
        suggestedSongs = listOf(
            Song("g1", "Dust & Daylight", "Kito & the Tide", null, "3:22").copy(thumbnailUrl = art(13)),
            Song("g2", "Soft Landing", "Mira Okafor", null, "4:01").copy(thumbnailUrl = art(14)),
        ),
    )

    @Composable
    private fun ReleasePage(page: DetailPage, playing: Boolean = true) {
        TvReleaseContent(
            page = page, title = page.title, subtitle = page.subtitle, artworkUrl = page.thumbnailUrl,
            type = page.type, playingId = if (playing) "s2" else null, isPlaying = true,
            onPlay = { _, _ -> }, onShuffle = {}, onSongMenu = {}, onRetry = {},
            onRequestPermission = {}, onNavigateToDetail = noNav,
        )
    }

    @Test fun s14_album_page() {
        compose.setContent { Frame(TvDestination.EXPLORE, nowPlaying = albumSongs[1]) { ReleasePage(albumPage) } }
        settle()
        focusText("Play")
        shoot("14_album_page_two_pane")
    }

    @Test fun s15_album_track_focused() {
        compose.setContent { Frame(TvDestination.EXPLORE, nowPlaying = albumSongs[1]) { ReleasePage(albumPage) } }
        settle()
        focusText("Midnight in Maboneng")
        shoot("15_album_page_track_focused")
    }

    @Test fun s16_playlist_page() {
        compose.setContent { Frame(TvDestination.LIBRARY, nowPlaying = songs[1]) { ReleasePage(playlistPage) } }
        settle()
        focusText("Golden Hour Radio")
        shoot("16_playlist_page")
    }

    private fun primeArtistArt(browseId: String) {
        // Apple's artist photo lookup is a network call in the app; pre-answer it with sample
        // art so the render never reaches out.
        val sample = AppleArtistArt(heroUrl = art(7), logoUrl = null, logoAspect = 1f, videoUrl = null, background = 0xFF2A1020.toInt(), accent = 0xFFFA2D48.toInt(), keyColor = null)
        val cacheField = AppleArtistArtRepository::class.java.getDeclaredField("cache").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val cache = cacheField.get(AppleArtistArtRepository) as MutableMap<String, Any?>
        val entry = Class.forName("com.music.bitchord.data.canvas.AppleArtistArtRepository\$Entry")
            .declaredConstructors.first().apply { isAccessible = true }.newInstance(sample)
        cache[browseId] = entry
    }

    private val artistPage = DetailPage(
        browseId = "UCsampleArtist", title = "Arcade Bloom", subtitle = "Artist", thumbnailUrl = art(7),
        songs = UiState.Success(songs.mapIndexed { i, s -> s.copy(artist = "Arcade Bloom", thumbnailUrl = art(i + 3)) }),
        type = BrowseType.ARTIST,
        description = "Arcade Bloom make wide-screen pop from a shared flat in Braamfontein: live drums, analogue synths and big, bright choruses. Their third record, Neon Harvest, arrived in 2025.",
        monthlyListenerCount = "1.4M monthly listeners", subscriberCountText = "320K followers",
        subscription = SubscriptionState("UCsampleArtist", subscribed = false),
        sections = listOf(
            HomeShelf("Albums", (0 until 8).map { item(it + 8, listOf("Neon Harvest", "Static Bloom", "Rooftops", "Parallel", "Kinetic", "Lumen", "Tidal", "Glasshouse")[it], "Album · 20${25 - it}", browse = "MPREb$it") }),
            HomeShelf("Singles & EPs", (0 until 8).map { item(it + 2, listOf("Sunset Static", "Paper Satellites", "Golden Hour", "Northbound", "Low Tide", "Copper Skies", "Afterglow", "Velvet")[it], "Single · 20${25 - it}", browse = "MPREs$it") }),
            HomeShelf("Fans Also Like", (0 until 8).map { item(it + 5, listOf("Nova Reyes", "Kito & the Tide", "Lerato Sky", "Mira Okafor", "Dune Theory", "Thabo Rivers", "Sable Avenue", "Harbour Lights")[it], "", browse = "UCfan$it") }),
        ),
    )

    @Composable
    private fun ArtistPageContent() {
        TvArtistContent(
            page = artistPage, title = artistPage.title, artworkUrl = artistPage.thumbnailUrl,
            playingId = "s2", isPlaying = true, onPlay = { _, _ -> }, onShuffle = {}, onSongMenu = {},
            onToggleSubscription = {}, onRetry = {}, onNavigateToDetail = noNav,
        )
    }

    @Test fun s17_artist_page_hero() {
        primeArtistArt(artistPage.browseId)
        compose.setContent { Frame(TvDestination.EXPLORE, nowPlaying = songs[1]) { ArtistPageContent() } }
        settle()
        focusText("Play")
        shoot("17_artist_page_hero")
    }

    @Test fun s18_artist_page_scrolled() {
        primeArtistArt(artistPage.browseId)
        compose.setContent { Frame(TvDestination.EXPLORE, nowPlaying = songs[1]) { ArtistPageContent() } }
        settle()
        scrollAndFocus("Midnight in Maboneng")
        shoot("18_artist_page_top_songs")
    }

    @Test fun s19_artist_page_albums() {
        primeArtistArt(artistPage.browseId)
        compose.setContent { Frame(TvDestination.EXPLORE, nowPlaying = songs[1]) { ArtistPageContent() } }
        settle()
        focusText("Play")
        press(androidx.compose.ui.input.key.Key.DirectionDown, 7)
        shoot("19_artist_page_albums_shelf")
    }

    @Composable
    private fun Behind() { ReleasePage(albumPage) }

    private fun overlayShot(name: String, behind: @Composable () -> Unit = { Behind() }, focus: String? = null, dialog: @Composable () -> Unit) {
        compose.setContent {
            Frame(TvDestination.EXPLORE, nowPlaying = albumSongs[1], overlay = dialog) { behind() }
        }
        settle()
        if (focus != null) focusText(focus)
        shoot(name)
    }

    @Test fun s20_song_menu() = overlayShot("20_song_actions_menu", focus = "Love") {
        TvSongActionMenuContent(
            song = albumSongs[3], isLiked = false, sleepOn = false, nerdStats = false,
            onPlayNext = {}, onPlayLast = {}, onStartStation = {}, onToggleLike = {}, onAddToPlaylist = {},
            onOpenAlbum = {}, onOpenArtist = {}, onEqualizer = {}, onSleepTimer = {}, onToggleNerdStats = {}, onDismiss = {},
        )
    }

    @Test fun s21_add_to_playlist() = overlayShot("21_add_to_playlist", focus = "Road Trip") {
        TvAddToPlaylistSheet(
            song = albumSongs[3],
            playlists = listOf("Road Trip", "Braai Sundays", "Gym Rotation", "Deep Focus", "Throwbacks").mapIndexed { i, t ->
                UserPlaylist("PL$i", t, "${8 + i * 5} songs", art(i))
            },
            loading = false, onNew = {}, onPick = {}, onDismiss = {},
        )
    }

    @Test fun s22_sleep_timer() = overlayShot("22_sleep_timer", focus = "30 Minutes") { TvSleepTimerDialog(onDismiss = {}) }

    @Test fun s23_equalizer_bands() = overlayShot("23_equalizer_bands") { TvEqualizerDialog(onDismiss = {}) }

    @Test fun s24_profile_switcher() = overlayShot("24_profile_switcher", focus = "Family Room") {
        TvProfileSwitcherPreview(
            listOf(Triple("Alex", "@alex", art(15)), Triple("Family Room", "@familyroom", art(16)), Triple("Kids", "@kids", art(17))),
        )
    }

    @Test fun s25_sign_in_choose() = overlayShot("25_sign_in_choose_method", focus = "Sign In on This TV") {
        TvSignInChooseContent(hasAccount = false, onSignInOnTv = {}, onSignInWithPhone = {}, onBack = {})
    }

    @Test fun s26_sign_in_phone_qr() = overlayShot("26_sign_in_phone_qr", focus = "Back") {
        TvPhoneSignInContent(url = "http://192.168.0.24:8080/", onBack = {})
    }

    @Test fun s27_pin() = overlayShot("27_app_lock_pin") {
        TvPinDialog(title = "Set 4-Digit PIN", message = "Create a 4-digit PIN for Alex", onPinEntered = { true }, onDismiss = {})
    }

    @Test fun s28_account_settings() = overlayShot("28_account_settings", focus = "App Lock (4-Digit PIN)") {
        val profile = com.music.bitchord.auth.YouTubeProfile("preview:Alex", "Alex", "@alex", art(15))
        TvAccountSettingsDialog(
            account = com.music.bitchord.auth.GoogleAccountSession("preview:Alex", "", "Alex", "alex@example.com", listOf(profile)),
            profile = profile, onSignOut = {}, onDismiss = {},
        )
    }

    @Test fun s30_theme() = overlayShot("30_appearance_theme", focus = "Midnight") { TvThemeDialog(onDismiss = {}) }

    @Test fun s31_refresh_rate() = overlayShot("31_refresh_rate") { TvRefreshRateDialog(onDismiss = {}) }

    @Test fun s32_about() = overlayShot("32_about", focus = "OK") { TvAboutDialog(onDismiss = {}) }

    private fun setup(step: SetupStep, name: String, focus: String? = null, signIn: @Composable () -> Unit = {}) {
        compose.setContent {
            BitChordTvTheme {
                DpadMode()
                Box(Modifier.fillMaxSize().tvCanvas(null)) {
                    TvSetupStepContent(
                        current = step, theme = AppThemeOption.DYNAMIC_ARTWORK, onThemeChange = {},
                        onStep = {}, finish = {}, signIn = signIn,
                    )
                }
            }
        }
        settle()
        if (focus != null) focusText(focus)
        shoot(name)
    }

    @Test fun s33_setup_welcome() = setup(SetupStep.Welcome, "33_setup_welcome")
    @Test fun s34_setup_sign_in() = setup(SetupStep.SignIn, "34_setup_sign_in") {
        TvSignInPage(signedIn = false, accountName = null, onSignIn = {}, onContinue = {})
    }
    @Test fun s35_setup_look() = setup(SetupStep.Appearance, "35_setup_choose_a_look")
    @Test fun s36_setup_listening() = setup(SetupStep.Preferences, "36_setup_listening")
    @Test fun s37_setup_done() = setup(SetupStep.Done, "37_setup_all_set")

    @Test fun s38_browse_category_page() {
        compose.setContent {
            Frame(TvDestination.EXPLORE) {
                TvShelfFeed(
                    shelves = shelves.drop(1),
                    header = {
                        androidx.compose.material3.Text(
                            text = "Chill",
                            style = com.music.bitchord.ui.tv.theme.TvType.LargeTitle,
                            color = com.music.bitchord.ui.tv.theme.TvGlass.TextPrimary,
                            modifier = Modifier.padding(start = 38.dp, end = 38.dp, bottom = 3.dp),
                        )
                    },
                    onPlaySong = {}, onSongMenu = {}, onNavigateToDetail = noNav,
                )
            }
        }
        settle()
        focusText("Browse")
        press(androidx.compose.ui.input.key.Key.DirectionDown, 3)
        shoot("38_browse_category_page")
    }

    // ── Round 3: the Music name, and continuing across devices (DESIGN) ─────

    @Test fun s39_setup_welcome_music() = setup(SetupStep.Welcome, "39_setup_welcome_to_music")
    @Test fun s40_about_music() = overlayShot("40_about_music", focus = "OK") { TvAboutDialog(onDismiss = {}) }
    @Test fun s42_search_music() {
        compose.setContent {
            Frame(TvDestination.SEARCH) {
                TvSearchContent(
                    query = "", onQueryChange = {}, onSubmit = {},
                    resultsState = null, deduped = emptyList(),
                    filter = SearchFilter.ALL, onFilterChange = {},
                    suggestions = emptyList(), onSuggestion = {},
                    history = emptyList(), onHistory = {}, onClearHistory = {},
                    loadingMore = false, onRetry = {}, playResult = {}, openBrowse = {}, onSongMenu = {},
                    listState = rememberLazyListState(),
                )
            }
        }
        shoot("42_search_music_empty")
    }

    private val handoffSong = songs[0].copy(albumName = "Sunset Static")
    private val phone = MusicDevice("phone", "Alex's Phone", "Galaxy S21 FE", MusicDeviceKind.Phone, false,
        MusicDeviceState.Paused(handoffSong, 102_000L, "2 min ago"))
    private val mainTv = MusicDevice("main", "Main TV", "Xiaomi MiTV-MZTU0", MusicDeviceKind.Tv, true, MusicDeviceState.Idle)
    private val livingRoom = MusicDevice("living", "Living Room TV", "Xiaomi MiTV-AESP0", MusicDeviceKind.Tv, false, MusicDeviceState.Idle)
    private val livingRoomPlaying = livingRoom.copy(state = MusicDeviceState.Playing(handoffSong, 102_000L))

    @Composable
    private fun HomeWith(banner: @Composable (() -> Unit)?) {
        val split = splitHomeHero(shelves)
        TvShelfFeed(
            shelves = split.shelves,
            header = {
                androidx.compose.foundation.layout.Column {
                    if (banner != null) {
                        banner()
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 14.dp))
                    }
                    TvHomeHeader(hero = split.hero, onItem = {})
                }
            },
            onPlaySong = {}, onSongMenu = {}, onNavigateToDetail = noNav,
            picksFirst = true,
        )
    }

    @Test fun s43_home_continue_banner() {
        compose.setContent {
            Frame(TvDestination.HOME, nowPlaying = null) {
                HomeWith {
                    TvContinueBanner(device = livingRoomPlaying, song = handoffSong, positionMs = 102_000L, durationMs = 221_000L, onContinueHere = {})
                }
            }
        }
        settle()
        focusText("Continue Here")
        shoot("43_home_playing_on_living_room_tv_banner")
    }

    @Test fun s44_handoff_prompt() {
        compose.setContent {
            Frame(TvDestination.HOME, nowPlaying = null, overlay = {
                TvHandoffPrompt(from = phone, song = handoffSong, positionMs = 102_000L, durationMs = 221_000L,
                    onContinueHere = {}, onFromStart = {}, onNotNow = {})
            }) { HomeWith(null) }
        }
        settle()
        focusText("Continue Here at 1:42")
        shoot("44_handoff_prompt_continue_from_phone")
    }

    private fun nowPlayingHandoff(name: String, focusContinue: Boolean, focus: String? = null, overlay: (@Composable () -> Unit)? = null) {
        val position = PlaybackPosition().apply { report(102_000L, isPlaying = false) }
        compose.setContent {
            BitChordTvTheme {
                DpadMode()
                CompositionLocalProvider(LocalTvChrome provides remember { TvChrome() }) {
                    Box(Modifier.fillMaxSize()) {
                        TvPlayerBackground(artworkUrl = handoffSong.thumbnailUrl, style = TvPlayerStyle.entries.first())
                        TvNowPlayingStage(
                            song = handoffSong, isPlaying = false, position = position,
                            lyrics = lyrics, showLyrics = true, lyricsLoading = false, controlsVisible = true, onSeek = {},
                        )
                        Box(Modifier.align(Alignment.BottomCenter)) {
                            TvTransport(
                                song = handoffSong, isPlaying = false, isLoading = false, position = position,
                                durationMs = 221_000L, scrubTarget = null, isLiked = true,
                                lyricsAvailable = true, lyricsOn = true, upNextOpen = false,
                                scrubberFocus = remember { FocusRequester() },
                                onScrub = {}, onSelectOnScrubber = {}, onOpenUpNext = {}, onToggleLike = {},
                                onToggleLyrics = {}, onToggleUpNext = {}, onMore = {}, upNext = {},
                                onContinueOn = {},
                                devicesLine = "Can continue on Alex's Phone · Living Room TV",
                            )
                        }
                        if (overlay != null) {
                            CompositionLocalProvider(LocalTvDialogInline provides true) {
                                Box(Modifier.fillMaxSize().zIndex(20f)) { overlay() }
                            }
                        }
                    }
                }
            }
        }
        settle()
        if (focusContinue) focusText("Continue On")
        if (focus != null) focusText(focus)
        shoot(name)
    }

    @Test fun s45_now_playing_continue_on() = nowPlayingHandoff("45_now_playing_continue_on_button", focusContinue = true)

    @Test fun s46_continue_on_sheet() = nowPlayingHandoff("46_continue_on_device_sheet", focusContinue = false, focus = "Living Room TV") {
        TvContinueOnSheet(song = handoffSong, positionMs = 102_000L, devices = listOf(mainTv, livingRoom, phone.copy(state = MusicDeviceState.Idle)), onChoose = {}, onDismiss = {})
    }

    @Test fun s47_moved_notice() = nowPlayingHandoff("47_moved_to_living_room_tv_notice", focusContinue = false) {
        Box(Modifier.fillMaxSize().padding(top = 28.dp, end = 38.dp), contentAlignment = Alignment.TopEnd) {
            TvMovedNotice(device = livingRoomPlaying, song = handoffSong, onBringBack = {})
        }
    }

    @Test fun s48_library_same_everywhere() {
        compose.setContent {
            Frame(TvDestination.LIBRARY) {
                Box(Modifier.fillMaxSize()) {
                    TvLibraryContent(
                        categories = libraryCategories, selected = libraryCategories[3],
                        onSelect = {}, signedIn = true,
                        onOpenDownloads = {}, onOpenDevice = {}, onOpenAccount = {},
                    ) { category ->
                        when (category) {
                            is LibraryCategory.Collection -> TvLibraryGrid(shelf = category.shelf, onPlaySong = {}, onNavigateToDetail = noNav)
                            else -> TvLibrarySongs(songs = songs, playingId = "s1", isPlaying = true, onPlay = { _, _ -> }, onSongMenu = {})
                        }
                    }
                    TvSameLibraryStrip(
                        account = "Alex · YouTube Music",
                        devices = listOf(phone, mainTv, livingRoom),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 22.dp).zIndex(5f),
                    )
                }
            }
        }
        settle()
        shoot("48_library_same_on_all_devices")
    }

    @Test fun s49_devices_settings() {
        compose.setContent {
            Frame(TvDestination.SETTINGS) {
                TvDevicesSettings(thisDevice = mainTv, others = listOf(phone, livingRoom), account = "Alex", enabled = true, onToggle = {})
            }
        }
        settle()
        focusText("Continue Across Devices")
        shoot("49_settings_devices")
    }
}
