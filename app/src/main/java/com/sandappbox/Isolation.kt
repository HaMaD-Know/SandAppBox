package com.sandappbox

import android.content.ClipboardManager
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.PlatformTextInputMethodRequest

/** A clipboard held in memory, so copy and paste never touch the phone's own clipboard. */
private class SandboxClipboard(private val real: Clipboard) : Clipboard {
    private var entry: ClipEntry? = null

    override suspend fun getClipEntry(): ClipEntry? = entry

    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        entry = clipEntry
    }

    /** Required by the interface; nothing in this app uses it. */
    override val nativeClipboard: ClipboardManager get() = real.nativeClipboard
}

/**
 * Closes the gaps that having no permissions leaves open: the shared clipboard, and the
 * keyboard learning from what is typed. [boxId] gives every box a clipboard of its own.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun Isolated(boxId: String?, content: @Composable () -> Unit) {
    val real = LocalClipboard.current
    val clipboard = remember(boxId) { SandboxClipboard(real) }
    CompositionLocalProvider(LocalClipboard provides clipboard) {
        InterceptPlatformTextInput(
            interceptor = { request, next ->
                next.startInputMethod(
                    PlatformTextInputMethodRequest { info ->
                        request.createInputConnection(info).also {
                            info.imeOptions = info.imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
                        }
                    },
                )
            },
            content = content,
        )
    }
}
