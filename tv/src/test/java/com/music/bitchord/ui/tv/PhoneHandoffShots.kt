package com.music.bitchord.ui.tv

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.asImage
import coil3.compose.AsyncImage
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.layout.ContentScale
import com.music.bitchord.ui.tv.theme.TvDisplayFont
import com.music.bitchord.ui.tv.theme.TvTextFont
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
 * DESIGN MOCKUPS of the phone side of "continue across devices", at the
 * Galaxy S21 FE's 1080x2340. These are drawn here, in the render tests, rather
 * than in the phone app: they show how the phone would look next to the TV
 * screens, using the same Music name, red and type. Sample data only.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-port-xxhdpi", application = Application::class)
class PhoneHandoffShots {
    @get:Rule val compose = createComposeRule()
    private val out = File(System.getProperty("am.shots.dir") ?: "/workspace/bitchord-applemusic-shots/raw")
    private fun art(i: Int) = "https://sample.invalid/amshots/art_%02d.png".format(i % 18)

    @OptIn(DelicateCoilApi::class, coil3.annotation.ExperimentalCoilApi::class)
    @Before fun loader() {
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
    }

    private fun shoot(name: String) {
        repeat(3) { compose.waitForIdle(); Thread.sleep(200); compose.mainClock.advanceTimeBy(600) }
        compose.onRoot().captureRoboImage(File(out, "$name.png").absolutePath)
    }

    private val red = Color(0xFFFA2D48)
    private val sheet = Color(0xFF1E1E20)
    private fun t(size: Int, w: FontWeight = FontWeight.W400, display: Boolean = false) =
        TextStyle(fontFamily = if (display) TvDisplayFont else TvTextFont, fontSize = size.sp, fontWeight = w, lineHeight = (size * 1.25f).sp)

    @Composable private fun Art(i: Int, size: androidx.compose.ui.unit.Dp, corner: Int = 8) =
        AsyncImage(model = art(i), contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(RoundedCornerShape(corner.dp)))

    @Composable private fun Bar(fraction: Float, modifier: Modifier = Modifier) = Box(
        modifier.fillMaxWidth().height(5.dp).drawBehind {
            drawRoundRect(Color.White.copy(alpha = 0.2f), cornerRadius = CornerRadius(size.height / 2))
            drawRoundRect(Color.White, size = Size(size.width * fraction, size.height), cornerRadius = CornerRadius(size.height / 2))
        },
    )

    @Composable private fun DeviceRow(icon: ImageVector, name: String, status: String, selected: Boolean) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .background(if (selected) Color.White.copy(alpha = 0.12f) else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(red.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = red, modifier = Modifier.size(21.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(name, style = t(16, FontWeight.W600), color = Color.White)
                Text(status, style = t(13), color = Color.White.copy(alpha = 0.6f))
            }
            if (selected) Icon(Icons.Rounded.Check, null, tint = red, modifier = Modifier.size(22.dp))
        }
    }

    @Composable private fun Label() = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Text("DESIGN PREVIEW · SAMPLE DATA · phone mockup", style = t(10, FontWeight.W600), color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.padding(bottom = 6.dp).background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 6.dp, vertical = 2.dp))
    }

    @Test fun p50_phone_now_playing_continue_on() {
        compose.setContent {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF8A2A1C), Color(0xFF2A0D0A), Color.Black)))) {
                Column(Modifier.fillMaxSize().padding(horizontal = 28.dp).padding(top = 52.dp)) {
                    Box(Modifier.align(Alignment.CenterHorizontally).width(40.dp).height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
                    Spacer(Modifier.height(26.dp))
                    AsyncImage(model = art(0), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)))
                    Spacer(Modifier.height(26.dp))
                    Text("Sunset Static", style = t(22, FontWeight.W700, true), color = Color.White)
                    Text("The Lanterns", style = t(18), color = Color.White.copy(alpha = 0.65f))
                    Spacer(Modifier.height(18.dp))
                    Bar(0.46f)
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Text("1:42", style = t(11), color = Color.White.copy(alpha = 0.6f), modifier = Modifier.weight(1f))
                        Text("-1:59", style = t(11), color = Color.White.copy(alpha = 0.6f))
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FastRewind, null, tint = Color.White, modifier = Modifier.size(40.dp))
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(58.dp))
                        Icon(Icons.Rounded.FastForward, null, tint = Color.White, modifier = Modifier.size(40.dp))
                    }
                }
                // The "Continue On" sheet, pulled up from the devices button.
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)).background(sheet)
                        .padding(horizontal = 16.dp).padding(top = 10.dp, bottom = 34.dp),
                ) {
                    Box(Modifier.align(Alignment.CenterHorizontally).width(36.dp).height(5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.3f)))
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 6.dp)) {
                        Icon(Icons.Rounded.Devices, null, tint = red, modifier = Modifier.size(18.dp))
                        Text("  CONTINUE ON", style = t(12, FontWeight.W700), color = red)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
                        Art(0, 48.dp)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text("Sunset Static", style = t(16, FontWeight.W600), color = Color.White)
                            Text("The Lanterns · from 1:42", style = t(13), color = Color.White.copy(alpha = 0.6f))
                        }
                    }
                    DeviceRow(Icons.Rounded.PhoneAndroid, "This Phone", "Galaxy S21 FE · playing", selected = true)
                    DeviceRow(Icons.Rounded.Tv, "Main TV", "Ready · Xiaomi MiTV-MZTU0", selected = false)
                    DeviceRow(Icons.Rounded.Tv, "Living Room TV", "Ready · Xiaomi MiTV-AESP0", selected = false)
                    Spacer(Modifier.height(8.dp))
                    Text("The same library and queue, picked up where you left off.", style = t(12), color = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                Label()
            }
        }
        shoot("50_phone_now_playing_continue_on_sheet")
    }

    @Composable private fun Tab(icon: ImageVector, label: String, on: Boolean) = Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = if (on) red else Color.White.copy(alpha = 0.55f), modifier = Modifier.size(24.dp))
        Text(label, style = t(10, FontWeight.W500), color = if (on) red else Color.White.copy(alpha = 0.55f))
    }

    @Test fun p51_phone_home_playing_on_tv() {
        compose.setContent {
            Box(Modifier.fillMaxSize().background(Color(0xFF0B0B0C))) {
                Column(Modifier.fillMaxSize().padding(top = 44.dp)) {
                    Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Home", style = t(32, FontWeight.W800, true), color = Color.White, modifier = Modifier.weight(1f))
                        Box(Modifier.size(34.dp).clip(CircleShape)) { Art(15, 34.dp, 17) }
                    }
                    Spacer(Modifier.height(14.dp))
                    // The handoff card: a song another device is playing, one tap to bring it here.
                    Column(
                        Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(sheet)
                            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp)).padding(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Tv, null, tint = red, modifier = Modifier.size(15.dp))
                            Text("  PLAYING ON MAIN TV", style = t(11, FontWeight.W700), color = red)
                        }
                        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Art(5, 62.dp)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text("Paper Satellites", style = t(16, FontWeight.W600), color = Color.White)
                                Text("Nova Reyes", style = t(13), color = Color.White.copy(alpha = 0.6f))
                                Bar(0.62f, Modifier.padding(top = 8.dp))
                            }
                        }
                        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.weight(1f).clip(CircleShape).background(red).padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text("Continue on This Phone", style = t(14, FontWeight.W600), color = Color.White)
                            }
                            Box(Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.1f)).padding(horizontal = 18.dp, vertical = 10.dp)) {
                                Text("Dismiss", style = t(14, FontWeight.W600), color = Color.White)
                            }
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text("Top Picks for You", style = t(20, FontWeight.W700), color = Color.White, modifier = Modifier.padding(horizontal = 20.dp))
                    Row(Modifier.padding(start = 20.dp, top = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(0 to "Late Night Drive Mix", 4 to "Sunday Morning Soul", 10 to "Afrobeats Rising").forEach { (i, n) ->
                            Column(Modifier.width(150.dp)) {
                                Art(i, 150.dp)
                                Text(n, style = t(13, FontWeight.W500), color = Color.White, modifier = Modifier.padding(top = 6.dp), maxLines = 1)
                                Text("Made for You", style = t(12), color = Color.White.copy(alpha = 0.55f))
                            }
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text("Recently Played", style = t(20, FontWeight.W700), color = Color.White, modifier = Modifier.padding(horizontal = 20.dp))
                    Row(Modifier.padding(start = 20.dp, top = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(3, 7, 9).forEach { Art(it, 150.dp) }
                    }
                }
                // Mini player: what is playing, and where.
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0xF2141416))) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 8.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF2A2A2D)).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Art(5, 42.dp, 6)
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text("Paper Satellites", style = t(14, FontWeight.W600), color = Color.White)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Tv, null, tint = red, modifier = Modifier.size(12.dp))
                                Text(" Main TV", style = t(12, FontWeight.W600), color = red)
                            }
                        }
                        Icon(Icons.Rounded.Devices, null, tint = red, modifier = Modifier.size(24.dp).padding(end = 2.dp))
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.Rounded.Pause, null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 24.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Tab(Icons.Rounded.Home, "Home", true)
                        Tab(Icons.Rounded.GridView, "Browse", false)
                        Tab(Icons.Rounded.LibraryMusic, "Library", false)
                        Tab(Icons.Rounded.Search, "Search", false)
                    }
                }
                Label()
            }
        }
        shoot("51_phone_home_playing_on_main_tv")
    }
}
