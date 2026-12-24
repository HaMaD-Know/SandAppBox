package com.sandappbox.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sandappbox.R
import com.sandappbox.SandboxViewModel
import com.sandappbox.VirtualApp
import com.sandappbox.data.BoxInfo
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay

val Wallpapers = listOf(
    "Dusk" to Brush.verticalGradient(listOf(Color(0xFF2B2350), Color(0xFF8A4B62), Color(0xFFC9803F))),
    "Ocean" to Brush.verticalGradient(listOf(Color(0xFF0B2545), Color(0xFF13678A))),
    "Forest" to Brush.verticalGradient(listOf(Color(0xFF0F2A1D), Color(0xFF3F6B4A))),
    "Night" to Brush.verticalGradient(listOf(Color(0xFF10131A), Color(0xFF2A3142))),
)

/** The pretend phone: its own status bar, home screen and apps. */
@Composable
fun VirtualPhone(model: SandboxViewModel, box: BoxInfo) {
    val app = model.app
    BackHandler { if (app == null) model.leaveBox() else model.goHome() }

    val background =
        if (app == null) Modifier.background(Wallpapers[model.data.wallpaper % Wallpapers.size].second)
        else Modifier.background(MaterialTheme.colorScheme.background)

    Surface(color = Color.Transparent, contentColor = MaterialTheme.colorScheme.onBackground) {
        Column(Modifier.fillMaxSize().then(background).safeDrawingPadding().imePadding()) {
            StatusBar(box.name)
            Box(Modifier.weight(1f)) {
                when (app) {
                    null -> HomeScreen(model)
                    VirtualApp.PHONE -> PhoneApp(model)
                    VirtualApp.MESSAGES -> MessagesApp(model)
                    VirtualApp.CONTACTS -> ContactsApp(model)
                    VirtualApp.NOTES -> NotesApp(model)
                    VirtualApp.CAMERA -> CameraApp(model)
                    VirtualApp.GALLERY -> GalleryApp(model)
                    VirtualApp.CALCULATOR -> CalculatorApp(model)
                    VirtualApp.SETTINGS -> SettingsApp(model, box)
                }
                model.callNumber?.let { CallScreen(model, it) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                if (app != null) {
                    TextButton(onClick = model::goHome) {
                        Icon(Icons.Default.Home, null, tint = Color.White)
                        Text("Home", Modifier.padding(start = 8.dp), color = Color.White)
                    }
                }
                TextButton(onClick = model::leaveBox) { Text("Leave box", color = Color.White) }
            }
        }
    }
}

@Composable
private fun StatusBar(boxName: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(Icons.Default.Lock, null, Modifier.size(14.dp), tint = Color.White)
        Text(
            boxName,
            Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text("Sandbox · offline", style = MaterialTheme.typography.labelLarge, color = Color.White)
    }
}

@Composable
private fun HomeScreen(model: SandboxViewModel) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000 - now % 60_000)
            now = System.currentTimeMillis()
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(76.dp),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(now)),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Light,
                    color = Color.White,
                )
                Text(
                    DateFormat.getDateInstance(DateFormat.FULL).format(Date(now)),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
        }
        items(VirtualApp.entries) { app ->
            Column(
                Modifier.clip(RoundedCornerShape(16.dp)).clickable { model.launchApp(app) }.padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val (icon, color) = iconFor(app)
                Box(
                    Modifier.size(60.dp).clip(RoundedCornerShape(18.dp)).background(color),
                    contentAlignment = Alignment.Center,
                ) { Icon(icon, null, Modifier.size(30.dp), tint = Color.White) }
                Text(app.label, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
            }
        }
    }
}

@Composable
private fun iconFor(app: VirtualApp): Pair<Painter, Color> = when (app) {
    VirtualApp.PHONE -> vector(Icons.Default.Call) to Color(0xFF2E8B57)
    VirtualApp.MESSAGES -> drawable(R.drawable.ic_messages) to Color(0xFF2F6FDE)
    VirtualApp.CONTACTS -> vector(Icons.Default.Person) to Color(0xFFB4552D)
    VirtualApp.NOTES -> drawable(R.drawable.ic_notes) to Color(0xFFB07A12)
    VirtualApp.CAMERA -> drawable(R.drawable.ic_camera) to Color(0xFF4A5568)
    VirtualApp.GALLERY -> drawable(R.drawable.ic_gallery) to Color(0xFF8E3B8A)
    VirtualApp.CALCULATOR -> drawable(R.drawable.ic_calculator) to Color(0xFF0F766E)
    VirtualApp.SETTINGS -> vector(Icons.Default.Settings) to Color(0xFF5B6472)
}

@Composable private fun vector(image: ImageVector): Painter = rememberVectorPainter(image)

@Composable private fun drawable(@DrawableRes id: Int): Painter = painterResource(id)
