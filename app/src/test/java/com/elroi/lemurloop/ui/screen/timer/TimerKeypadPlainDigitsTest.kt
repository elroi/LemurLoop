package com.elroi.lemurloop.ui.screen.timer

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * JVM lock: timer keypad creation UI must stay plain Text even when figurative
 * digits are ON. Compose wiring cannot be proven in unit tests (no androidTest
 * suite); this source contract fails if hero / digit-pad regress to TimerDigits.
 */
class TimerKeypadPlainDigitsTest {

    private val keypadSource = File(
        "src/main/java/com/elroi/lemurloop/ui/screen/timer/TimerKeypadScreen.kt"
    ).readText()

    @Test
    fun timerKeypadScreen_doesNotUseTimerDigitsOrKeypadFigurativeRoles() {
        assertFalse(
            "TimerKeypadScreen must not call TimerDigits (plain Text only)",
            keypadSource.contains("TimerDigits(")
        )
        assertFalse(
            "TimerKeypadScreen must not reference TimerKeypadHero",
            keypadSource.contains("FigurativeDigitRole.TimerKeypadHero")
        )
        assertFalse(
            "TimerKeypadScreen must not reference TimerKeypadDigit",
            keypadSource.contains("FigurativeDigitRole.TimerKeypadDigit")
        )
        assertFalse(
            "TimerKeypadScreen must not import figurative roles",
            keypadSource.contains("import com.elroi.lemurloop.domain.lemurdigits.FigurativeDigitRole")
        )
    }

    @Test
    fun timerKeypadScreen_heroAndDigitPad_usePlainText() {
        assertTrue(
            "Hero time should use Material Text with displayMedium",
            keypadSource.contains("style = MaterialTheme.typography.displayMedium") &&
                keypadSource.contains("Text(")
        )
        assertTrue(
            "Digit pad keys should use Material Text with headlineSmall",
            keypadSource.contains("style = MaterialTheme.typography.headlineSmall")
        )
        assertTrue(
            "Gate 2A: presets stay plain Text",
            keypadSource.contains("Gate 2A") &&
                keypadSource.contains("style = MaterialTheme.typography.labelLarge")
        )
    }
}
