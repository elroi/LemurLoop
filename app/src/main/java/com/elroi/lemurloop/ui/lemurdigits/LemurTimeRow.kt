package com.elroi.lemurloop.ui.lemurdigits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.elroi.lemurloop.domain.lemurdigits.FigurativeDigitsConfig
import com.elroi.lemurloop.domain.lemurdigits.LemurGlyphKind
import com.elroi.lemurloop.domain.lemurdigits.LemurGlyphMetrics
import com.elroi.lemurloop.domain.manager.SettingsManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Horizontal row of figurative lemur glyphs. Advances follow locked viewBoxes
 * (digit 60, colon 30, period 48) scaled uniformly to [height].
 */
@Composable
fun LemurTimeRow(
    glyphs: List<LemurGlyphKind>,
    height: Dp,
    tint: Color,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Row(
        modifier = modifier.then(
            if (contentDescription != null) {
                Modifier.semantics { this.contentDescription = contentDescription }
            } else {
                Modifier
            }
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        glyphs.forEach { kind ->
            val advanceUnits = LemurGlyphMetrics.advance(kind)
            val width = height * (advanceUnits / LemurGlyphMetrics.DIGIT_VIEWPORT_HEIGHT)
            Icon(
                imageVector = kind.toImageVector(),
                contentDescription = null,
                modifier = Modifier.size(width = width, height = height),
                tint = tint
            )
        }
    }
}

@Composable
fun TextUnit.toDigitHeightDp(): Dp {
    val density = LocalDensity.current
    return with(density) { this@toDigitHeightDp.toDp() }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface FigurativeDigitsSettingsEntryPoint {
    fun settingsManager(): SettingsManager
}

/**
 * Combined (enabled, sizeStep) from one DataStore snapshot.
 * Prefer this over parallel collectors to avoid a wrong-size first frame.
 */
@Composable
fun rememberFigurativeDigitsConfig(): FigurativeDigitsConfig {
    val context = LocalContext.current
    return produceState(initialValue = FigurativeDigitsConfig()) {
        val settings = EntryPointAccessors.fromApplication(
            context.applicationContext,
            FigurativeDigitsSettingsEntryPoint::class.java
        ).settingsManager()
        settings.figurativeDigitsConfigFlow.collect { value = it }
    }.value
}

/**
 * Live DataStore flag; cold/missing key uses [FigurativeDigitsConfig.DEFAULT_ENABLED].
 * Delegates to [rememberFigurativeDigitsConfig].
 */
@Composable
fun rememberFigurativeLemurDigitsEnabled(): Boolean =
    rememberFigurativeDigitsConfig().enabled
