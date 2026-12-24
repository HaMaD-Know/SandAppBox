package com.sandappbox.data

import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable data class BoxInfo(val id: String, val name: String, val createdAt: Long)

@Serializable data class Note(val id: String, val text: String, val updatedAt: Long)

@Serializable data class Contact(val id: String, val name: String, val number: String)

@Serializable data class Message(val number: String, val text: String, val fromMe: Boolean, val at: Long)

@Serializable data class CallRecord(val number: String, val at: Long, val seconds: Int)

/** A made-up picture: the scene is drawn from [seed], so no image data is involved. */
@Serializable data class Photo(val seed: Int, val at: Long)

/** Everything that lives inside one box. */
@Serializable
data class BoxData(
    val notes: List<Note> = emptyList(),
    val contacts: List<Contact> = emptyList(),
    val messages: List<Message> = emptyList(),
    val calls: List<CallRecord> = emptyList(),
    val photos: List<Photo> = emptyList(),
    val wallpaper: Int = 0,
) {
    companion object {
        /** What a new box starts with; the people and numbers are fictional. */
        fun starter() = BoxData(
            contacts = listOf(
                Contact("c1", "Sandy Box", "555-0100"),
                Contact("c2", "Test Tina", "555-0101"),
                Contact("c3", "Demo Dan", "555-0102"),
            ),
        )
    }
}

/**
 * Stores each box in its own folder under [root], which is this app's private storage:
 *
 *     <root>/<box id>/info.json
 *     <root>/<box id>/data.json
 */
class BoxStore(private val root: File) {
    private val json = Json { ignoreUnknownKeys = true }

    fun list(): List<BoxInfo> =
        root.listFiles().orEmpty()
            .mapNotNull { read<BoxInfo>(File(it, INFO)) }
            .sortedBy { it.createdAt }

    fun create(name: String, now: Long): BoxInfo {
        val info = BoxInfo(UUID.randomUUID().toString(), name, now)
        save(info.id, BoxData.starter())
        write(File(folder(info.id), INFO), json.encodeToString(info))
        return info
    }

    fun load(id: String): BoxData = read<BoxData>(File(folder(id), DATA)) ?: BoxData.starter()

    fun save(id: String, data: BoxData) = write(File(folder(id), DATA), json.encodeToString(data))

    fun delete(id: String) {
        folder(id).deleteRecursively()
    }

    private fun folder(id: String) = File(root, id)

    private inline fun <reified T> read(file: File): T? {
        if (!file.isFile) return null
        return try {
            json.decodeFromString<T>(file.readText())
        } catch (e: SerializationException) {
            // Keep the unreadable file rather than letting the next save overwrite it.
            file.renameTo(File(file.path + ".bad"))
            null
        }
    }

    /** Writes beside the target, then swaps, so a crash never leaves a half-written file. */
    private fun write(file: File, text: String) {
        file.parentFile?.mkdirs()
        val temp = File(file.path + ".tmp")
        temp.writeText(text)
        if (!temp.renameTo(file)) throw IOException("Could not save ${file.name}")
    }

    private companion object {
        const val INFO = "info.json"
        const val DATA = "data.json"
    }
}
