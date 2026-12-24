package com.sandappbox.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sandappbox.SandboxViewModel
import com.sandappbox.data.Photo
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Draws a made-up landscape; the same [seed] always gives the same picture. */
@Composable
private fun Scene(seed: Int, description: String, modifier: Modifier = Modifier) {
    Canvas(modifier.clip(RoundedCornerShape(8.dp)).semantics { contentDescription = description }) {
        val random = Random(seed)
        val hue = random.nextFloat() * 360
        drawRect(Brush.verticalGradient(listOf(Color.hsv(hue, 0.55f, 0.55f), Color.hsv((hue + 50) % 360, 0.35f, 0.95f))))
        drawCircle(
            Color(0xFFFFF3D0),
            radius = size.minDimension * (0.06f + random.nextFloat() * 0.06f),
            center = Offset(size.width * (0.15f + random.nextFloat() * 0.7f), size.height * (0.12f + random.nextFloat() * 0.25f)),
        )
        val hillHue = random.nextFloat() * 360
        for (layer in 0 until 4) {
            val base = size.height * (0.5f + layer * 0.12f)
            val height = size.height * (0.12f - layer * 0.02f)
            val waves = 1 + random.nextFloat() * 2
            val shift = random.nextFloat() * 2 * PI
            val hill = Path().apply {
                moveTo(0f, size.height)
                for (step in 0..40) {
                    val x = step / 40f
                    lineTo(x * size.width, base - height * sin(x * waves * 2 * PI + shift).toFloat())
                }
                lineTo(size.width, size.height)
                close()
            }
            drawPath(hill, Color.hsv(hillHue, 0.45f, 0.6f - layer * 0.13f))
        }
    }
}

@Composable
fun CameraApp(model: SandboxViewModel) {
    var seed by rememberSaveable { mutableIntStateOf(model.newScene()) }
    Column(Modifier.fillMaxSize()) {
        AppBar("Camera", model::goHome)
        Text(
            "Made-up scenes. Your real camera is never used.",
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.primary,
        )
        Scene(seed, "Camera view", Modifier.weight(1f).fillMaxWidth().padding(16.dp))
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { seed = model.newScene() }, Modifier.weight(1f)) { Text("New scene") }
            Button(
                onClick = {
                    model.takePhoto(seed)
                    seed = model.newScene()
                },
                Modifier.weight(1f),
            ) { Text("Take photo") }
        }
        Text(
            if (model.data.photos.isEmpty()) "Photos go to this box's Gallery" else "${model.data.photos.size} in Gallery",
            Modifier.padding(start = 16.dp, bottom = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun GalleryApp(model: SandboxViewModel) {
    var open by remember { mutableStateOf<Photo?>(null) }
    val photo = open
    if (photo != null) {
        BackHandler { open = null }
        Column(Modifier.fillMaxSize()) {
            AppBar(dateTime(photo.at), { open = null }) {
                IconButton(
                    onClick = {
                        model.deletePhoto(photo)
                        open = null
                    },
                ) { Icon(Icons.Default.Delete, "Delete photo") }
            }
            Scene(photo.seed, "Photo", Modifier.fillMaxSize().padding(16.dp))
        }
        return
    }
    Column(Modifier.fillMaxSize()) {
        AppBar("Gallery", model::goHome)
        if (model.data.photos.isEmpty()) EmptyState("No photos yet. Take one with this box's Camera.")
        LazyVerticalGrid(
            GridCells.Adaptive(104.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(model.data.photos) { item ->
                Scene(item.seed, "Photo from ${dateTime(item.at)}", Modifier.aspectRatio(0.75f).clickable { open = item })
            }
        }
    }
}
