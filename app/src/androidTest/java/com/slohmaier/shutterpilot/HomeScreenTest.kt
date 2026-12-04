package com.slohmaier.shutterpilot

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.slohmaier.shutterpilot.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun text(id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    @Test
    fun startbildschirm_zeigt_keine_kamera_und_gesperrten_ausloeser() {
        rule.onNodeWithText(text(R.string.status_disconnected)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.action_capture)).assertIsNotEnabled()
        rule.onNodeWithText(text(R.string.action_connect)).assertIsEnabled()
    }

    @Test
    fun statuszeile_ist_eine_live_region() {
        val matcher = SemanticsMatcher.expectValue(
            SemanticsProperties.LiveRegion,
            LiveRegionMode.Polite,
        )
        rule.onNodeWithText(text(R.string.status_disconnected))
            .assertIsDisplayed()
            .assert(matcher)
    }

    @Test
    fun verbinden_schaltet_auf_bereit_und_gibt_ausloeser_frei() {
        rule.onNodeWithText(text(R.string.action_connect)).performClick()

        rule.waitUntil(timeoutMillis = 5_000) {
            rule.onAllNodesWithText(MOCK_MODEL, substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        rule.onNodeWithText(text(R.string.action_capture)).assertIsEnabled()
        rule.onNodeWithText(text(R.string.action_disconnect)).assertIsDisplayed()
    }

    @Test
    fun ausloesen_meldet_das_foto_und_laesst_die_kamera_bereit() {
        rule.onNodeWithText(text(R.string.action_connect)).performClick()
        // Erst wenn das Modell in der Statuszeile steht, ist der Auslöser frei;
        // während "Kamera wird verbunden" ist er noch gesperrt.
        rule.waitUntil(timeoutMillis = 5_000) {
            rule.onAllNodesWithText(MOCK_MODEL, substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        rule.onNodeWithText(text(R.string.action_capture)).assertIsEnabled().performClick()

        rule.waitUntil(timeoutMillis = 5_000) {
            rule.onAllNodesWithText("IMG_0001.JPG", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        rule.onNodeWithText(text(R.string.action_capture)).assertIsEnabled()
    }

    private companion object {
        // Muss zum Standardmodell in MockCameraTransport passen.
        const val MOCK_MODEL = "Mock SX740 HS"
    }
}
