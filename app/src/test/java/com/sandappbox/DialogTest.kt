package com.sandappbox

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Covers the dialogs that take text. These run at Robolectric's default small screen: at phone
 * sizes, a text field in any Compose dialog makes Robolectric redraw forever and the test hang.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DialogTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun newBoxDialogCreatesABox() {
        rule.onNodeWithContentDescription("New box").performClick()
        rule.onNodeWithText("Create").assertIsNotEnabled()
        rule.onNode(hasSetTextAction()).performTextInput("  Work ")
        rule.onNodeWithText("Create").performClick()
        rule.onNodeWithText("Work").assertIsDisplayed()
    }

    @Test fun newContactDialogAddsAContact() {
        val model = rule.activity.model
        rule.runOnUiThread {
            model.createBox("Talk")
            model.enter(model.boxes.single())
            model.launchApp(VirtualApp.CONTACTS)
        }
        rule.onNodeWithContentDescription("Add contact").performClick()
        rule.onNodeWithText("Name").performTextInput("Zed")
        rule.onNodeWithText("Save").assertIsNotEnabled()
        rule.onNodeWithText("Number").performTextInput("555-0177")
        rule.onNodeWithText("Save").performClick()
        rule.waitForIdle()
        assertTrue(model.data.contacts.any { it.name == "Zed" && it.number == "555-0177" })
    }
}
