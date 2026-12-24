package com.sandappbox

import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.WindowManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.text.TextRange
import androidx.test.espresso.IdlingPolicies
import java.io.File
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Drives the real activity through its screens. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class SandboxTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun tap(text: String) = rule.onNodeWithText(text).performClick()
    private fun tapIcon(label: String) = rule.onNodeWithContentDescription(label).performClick()
    private fun type(text: String) = rule.onNode(hasSetTextAction()).performTextInput(text)

    @Before fun failFast() {
        IdlingPolicies.setMasterPolicyTimeout(15, TimeUnit.SECONDS)
    }

    /** Skips the dialog, which [DialogTest] covers. */
    private fun newBox(name: String) = rule.runOnUiThread { rule.activity.model.createBox(name) }

    /** Saves the screen as a picture when SCREENSHOTS names a folder. */
    private fun shot(name: String) {
        val folder = System.getenv("SCREENSHOTS") ?: return
        rule.waitForIdle()
        rule.runOnUiThread {
            val view = rule.activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            File(folder, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun appAsksForNoAndroidPermissions() {
        val app = rule.activity
        val info = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
        // Libraries add one private permission in this app's own name; it grants nothing outside the app.
        val outside = info.requestedPermissions.orEmpty().filterNot { it.startsWith(app.packageName) }
        assertEquals(emptyList<String>(), outside)
    }

    @Test fun screenIsHiddenFromCapture() {
        assertNotEquals(0, rule.activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE)
    }

    @Test fun clipboardStaysInsideTheBox() {
        val real = rule.activity.getSystemService(ClipboardManager::class.java)
        real.setPrimaryClip(ClipData.newPlainText("", "from the real phone"))
        newBox("Clip")
        tap("Clip")
        tap("Notes")
        tapIcon("New note")
        type("secret")
        val field = rule.onNode(hasSetTextAction())

        field.performSemanticsAction(SemanticsActions.RequestFocus)
        field.performTextInputSelection(TextRange(0, 6))
        field.performSemanticsAction(SemanticsActions.CopyText)
        rule.waitForIdle()
        assertEquals("from the real phone", real.primaryClip!!.getItemAt(0).text.toString())

        field.performTextInputSelection(TextRange(6))
        field.performSemanticsAction(SemanticsActions.PasteText)
        rule.onNodeWithText("secretsecret").assertIsDisplayed()
    }

    @Test fun notesSurviveLeavingAndBoxesAreSeparate() {
        rule.onNodeWithText("No boxes yet", substring = true).assertIsDisplayed()
        newBox("Work")
        newBox("Play")
        shot("1-boxes")
        tap("Work")
        shot("2-home")
        tap("Notes")
        tapIcon("New note")
        type("only in work")
        tapIcon("Back")
        rule.onNodeWithText("only in work").assertIsDisplayed()
        tap("Leave box")

        tap("Play")
        tap("Notes")
        rule.onNodeWithText("No notes yet", substring = true).assertIsDisplayed()
        tap("Leave box")

        tap("Work")
        tap("Notes")
        rule.onNodeWithText("only in work").assertIsDisplayed()
        tap("Home")
        tap("Settings")
        shot("3-settings")
        tap("Reset this box")
        tap("Reset")
        tap("Notes")
        rule.onNodeWithText("No notes yet", substring = true).assertIsDisplayed()
        tap("Leave box")

        tapIcon("Delete Work")
        tap("Delete")
        rule.onNodeWithText("Work").assertDoesNotExist()
        rule.onNodeWithText("Play").assertIsDisplayed()
    }

    @Test fun contactsMessagesAndCalls() {
        newBox("Talk")
        tap("Talk")
        tap("Contacts")
        rule.runOnUiThread { rule.activity.model.addContact("Zed", "555-0177") }
        shot("4-contacts")

        tapIcon("Message Zed")
        type("hello")
        tapIcon("Send")
        rule.waitUntilAtLeastOneExists(hasText("Auto-reply", substring = true), 5000)
        shot("5-chat")
        tap("Home")

        tap("Contacts")
        tapIcon("Call Zed")
        rule.onNodeWithText("Nobody is on the line", substring = true).assertIsDisplayed()
        shot("6-call")
        tap("Hang up")
        tap("Home")
        tap("Phone")
        rule.onNodeWithText("Zed").assertIsDisplayed()

        tap("9"); tap("1"); tap("1")
        shot("7-phone")
        tapIcon("Call")
        rule.onNodeWithText("This is NOT a real call", substring = true).assertIsDisplayed()
    }

    @Test fun cameraGalleryAndCalculator() {
        newBox("Fun")
        tap("Fun")
        tap("Camera")
        shot("8-camera")
        repeat(3) { tap("Take photo") }
        rule.onNodeWithText("3 in Gallery").assertIsDisplayed()
        tap("Home")
        tap("Gallery")
        shot("9-gallery")
        assertEquals(3, rule.activity.model.data.photos.size)
        tap("Home")
        tap("Calculator")
        for (key in listOf("7", "×", "8", "−", "9", "=")) tap(key)
        rule.onNodeWithText("47").assertIsDisplayed()
        shot("10-calculator")
        tap("C"); tap("5"); tap("÷"); tap("0"); tap("=")
        rule.onNodeWithText("Can't work that out").assertIsDisplayed()
        assertTrue(rule.activity.model.app == VirtualApp.CALCULATOR)
    }
}
