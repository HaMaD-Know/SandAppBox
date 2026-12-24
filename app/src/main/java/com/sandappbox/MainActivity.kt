package com.sandappbox

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.sandappbox.ui.BoxListScreen
import com.sandappbox.ui.VirtualPhone

class MainActivity : ComponentActivity() {
    val model: SandboxViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        // No screenshots, screen recording or recent-apps preview of what is in a box.
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        // Keep the phone's autofill service from reading or filling fields.
        window.decorView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS

        setContent {
            MaterialTheme(colorScheme = SandColors) {
                val box = model.openBox
                Isolated(box?.id) {
                    if (box == null) BoxListScreen(model) else VirtualPhone(model, box)
                }
            }
        }
    }
}

private val SandColors = darkColorScheme(
    primary = Color(0xFFF2B35E),
    onPrimary = Color(0xFF2B1A00),
    primaryContainer = Color(0xFF5A3D10),
    onPrimaryContainer = Color(0xFFFFDDB0),
    secondaryContainer = Color(0xFF2A3246),
    onSecondaryContainer = Color(0xFFDCE3F5),
    background = Color(0xFF10131A),
    onBackground = Color(0xFFE7E9F0),
    surface = Color(0xFF10131A),
    onSurface = Color(0xFFE7E9F0),
    surfaceVariant = Color(0xFF232938),
    onSurfaceVariant = Color(0xFFB4BBCB),
    surfaceContainer = Color(0xFF1A1F2B),
    surfaceContainerHigh = Color(0xFF212736),
    surfaceContainerHighest = Color(0xFF2A3142),
)
