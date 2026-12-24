package com.sandappbox

import com.sandappbox.data.BoxData
import com.sandappbox.data.BoxStore
import com.sandappbox.data.Calculator
import com.sandappbox.data.Note
import com.sandappbox.ui.looksLikeEmergencyNumber
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CoreTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun calculatorFollowsPrecedence() {
        assertEquals("14", Calculator.evaluate("2+3×4"))
        assertEquals("0.3", Calculator.evaluate("0.1+0.2"))
        assertEquals("1", Calculator.evaluate("1÷3×3"))
        assertEquals("-6", Calculator.evaluate("−2×3"))
        assertEquals("100", Calculator.evaluate("200×50%"))
        assertEquals("100", Calculator.evaluate("10×10"))
        assertEquals("2E+30", Calculator.evaluate("1E+30×2"))
    }

    @Test fun calculatorRejectsWhatHasNoAnswer() {
        for (bad in listOf("", "5+", "×3", "1÷0", "1.2.3", ".", "1E+")) assertNull(bad, Calculator.evaluate(bad))
    }

    @Test fun boxesDoNotShareData() {
        val store = BoxStore(folder.root)
        val a = store.create("A", 1)
        val b = store.create("B", 2)
        val data = BoxData(notes = listOf(Note("n", "secret", 3)))
        store.save(a.id, data)
        assertEquals(data, BoxStore(folder.root).load(a.id))
        assertTrue(store.load(b.id).notes.isEmpty())
        store.delete(a.id)
        assertEquals(listOf(b), store.list())
        assertFalse(File(folder.root, a.id).exists())
    }

    @Test fun damagedDataIsKeptAside() {
        val store = BoxStore(folder.root)
        val box = store.create("A", 1)
        val file = File(folder.root, "${box.id}/data.json").apply { writeText("{broken") }
        assertEquals(BoxData.starter(), store.load(box.id))
        assertEquals("{broken", File(file.path + ".bad").readText())
    }

    @Test fun emergencyNumbersAreRecognised() {
        for (n in listOf("911", "112", "999", "15")) assertTrue(n, looksLikeEmergencyNumber(n))
        assertFalse(looksLikeEmergencyNumber("555-0100"))
    }
}
