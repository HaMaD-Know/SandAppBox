package com.sandappbox

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sandappbox.data.BoxData
import com.sandappbox.data.BoxInfo
import com.sandappbox.data.BoxStore
import com.sandappbox.data.CallRecord
import com.sandappbox.data.Contact
import com.sandappbox.data.Message
import com.sandappbox.data.Note
import com.sandappbox.data.Photo
import java.io.File
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class VirtualApp(val label: String) {
    PHONE("Phone"),
    MESSAGES("Messages"),
    CONTACTS("Contacts"),
    NOTES("Notes"),
    CAMERA("Camera"),
    GALLERY("Gallery"),
    CALCULATOR("Calculator"),
    SETTINGS("Settings"),
}

class SandboxViewModel(application: Application) : AndroidViewModel(application) {
    private val store = BoxStore(File(application.filesDir, "boxes"))

    var boxes by mutableStateOf(onDisk { store.list() })
        private set

    /** The box being used, or null while the box list is showing. */
    var openBox by mutableStateOf<BoxInfo?>(null)
        private set
    var data by mutableStateOf(BoxData())
        private set

    /** The app on screen in the open box, or null for its home screen. */
    var app by mutableStateOf<VirtualApp?>(null)
        private set

    /** The number whose conversation is open in Messages. */
    var chatNumber by mutableStateOf<String?>(null)

    /** The number being called, while a pretend call is on screen. */
    var callNumber by mutableStateOf<String?>(null)
        private set

    fun createBox(name: String) {
        val now = System.currentTimeMillis()
        boxes = boxes + onDisk { store.create(name, now) }
    }

    fun deleteBox(box: BoxInfo) {
        onDisk { store.delete(box.id) }
        boxes = boxes - box
    }

    fun enter(box: BoxInfo) {
        data = onDisk { store.load(box.id) }
        openBox = box
        goHome()
    }

    fun leaveBox() {
        goHome()
        openBox = null
        data = BoxData()
    }

    fun launchApp(target: VirtualApp) {
        chatNumber = null
        app = target
    }

    fun goHome() {
        callNumber = null
        chatNumber = null
        app = null
    }

    fun resetBox() {
        update { BoxData.starter() }
        goHome()
    }

    fun setWallpaper(index: Int) = update { it.copy(wallpaper = index) }

    // Notes

    fun addNote(): String {
        val id = UUID.randomUUID().toString()
        update { it.copy(notes = listOf(Note(id, "", System.currentTimeMillis())) + it.notes) }
        return id
    }

    fun editNote(id: String, text: String) = update { data ->
        data.copy(
            notes = data.notes.map {
                if (it.id == id) it.copy(text = text, updatedAt = System.currentTimeMillis()) else it
            },
        )
    }

    fun deleteNote(id: String) = update { data -> data.copy(notes = data.notes.filter { it.id != id }) }

    // Contacts

    fun addContact(name: String, number: String) = update {
        it.copy(contacts = it.contacts + Contact(UUID.randomUUID().toString(), name, number))
    }

    fun deleteContact(id: String) = update { data -> data.copy(contacts = data.contacts.filter { it.id != id }) }

    fun nameFor(number: String): String = data.contacts.find { it.number == number }?.name ?: number

    // Messages

    fun openChat(number: String) {
        app = VirtualApp.MESSAGES
        chatNumber = number
    }

    /** Stores the message in the box and answers it with a canned reply. */
    fun sendMessage(number: String, text: String) {
        val boxId = openBox?.id ?: return
        update { it.copy(messages = it.messages + Message(number, text, true, System.currentTimeMillis())) }
        viewModelScope.launch {
            delay(1200)
            // The box may have been closed or reset while the reply was on its way.
            if (openBox?.id != boxId || data.messages.none { it.number == number }) return@launch
            val reply = "Auto-reply: got \"$text\". This chat never leaves the box."
            update { it.copy(messages = it.messages + Message(number, reply, false, System.currentTimeMillis())) }
        }
    }

    fun deleteChat(number: String) {
        chatNumber = null
        update { data -> data.copy(messages = data.messages.filter { it.number != number }) }
    }

    // Phone

    fun startCall(number: String) {
        callNumber = number
    }

    fun endCall(seconds: Int) {
        val number = callNumber ?: return
        callNumber = null
        update { it.copy(calls = listOf(CallRecord(number, System.currentTimeMillis(), seconds)) + it.calls) }
    }

    // Camera

    fun takePhoto(seed: Int) = update {
        it.copy(photos = listOf(Photo(seed, System.currentTimeMillis())) + it.photos)
    }

    fun deletePhoto(photo: Photo) = update { it.copy(photos = it.photos - photo) }

    fun newScene(): Int = Random.nextInt(Int.MAX_VALUE)

    private fun update(change: (BoxData) -> BoxData) {
        val id = openBox?.id ?: return
        val changed = change(data)
        data = changed
        disk.execute { store.save(id, changed) }
    }

    private companion object {
        /** One thread shared by the whole process, so reads and writes happen in order. */
        val disk = Executors.newSingleThreadExecutor()

        fun <T> onDisk(work: () -> T): T = disk.submit(Callable { work() }).get()
    }
}
