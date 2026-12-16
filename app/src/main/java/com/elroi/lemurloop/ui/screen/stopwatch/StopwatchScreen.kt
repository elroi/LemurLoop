package com.elroi.lemurloop.ui.screen.stopwatch

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elroi.lemurloop.R
import com.elroi.lemurloop.domain.stopwatch.StopwatchLap
import com.elroi.lemurloop.domain.stopwatch.StopwatchPhase
import com.elroi.lemurloop.domain.stopwatch.StopwatchSession
import com.elroi.lemurloop.domain.stopwatch.StopwatchTransitions
import com.elroi.lemurloop.domain.stopwatch.formatStopwatchElapsed
import com.elroi.lemurloop.ui.screen.timer.KeepTimerScreenOn
import com.elroi.lemurloop.ui.theme.LemurLoopTheme
import com.elroi.lemurloop.ui.viewmodel.StopwatchUiState
import com.elroi.lemurloop.ui.viewmodel.StopwatchViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import com.elroi.lemurloop.domain.lemurdigits.FigurativeDigitRole
import com.elroi.lemurloop.domain.lemurdigits.FigurativeDigitSizes
import com.elroi.lemurloop.domain.lemurdigits.LemurGlyphMapper
import com.elroi.lemurloop.domain.lemurdigits.LemurGlyphParseResult
import com.elroi.lemurloop.domain.stopwatch.splitStopwatchFigurativeDisplay
import com.elroi.lemurloop.ui.lemurdigits.LemurTimeRow
import com.elroi.lemurloop.ui.lemurdigits.constraintWidthDp
import com.elroi.lemurloop.ui.components.ListRowMetrics
import com.elroi.lemurloop.ui.components.ListSwipeToDelete
import com.elroi.lemurloop.ui.components.showDeleteUndo
import com.elroi.lemurloop.ui.lemurdigits.rememberFigurativeDigitsConfig
import kotlinx.coroutines.launch
import com.elroi.lemurloop.ui.lemurdigits.toDigitHeightDp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopwatchScreen(
    onOpenSettings: () -> Unit,
    onOpenDetail: (Long) -> Unit,
    viewModel: StopwatchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StopwatchListContent(
        state = state,
        onOpenSettings = onOpenSettings,
        onOpenDetail = onOpenDetail,
        onAdd = viewModel::create,
        onDelete = { id ->
            viewModel.delete(id)
        },
        onUndo = viewModel::undo,
        onClearUndo = viewModel::clearUndo,
        onPlay = viewModel::play,
        onPause = viewModel::pause,
        onLap = viewModel::lap,
        onReset = viewModel::reset
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StopwatchListContent(
    state: StopwatchUiState,
    onOpenSettings: () -> Unit,
    onOpenDetail: (Long) -> Unit,
    onAdd: () -> Unit,
    onDelete: (Long) -> Unit,
    onUndo: () -> Unit,
    onClearUndo: (Long) -> Unit,
    onPlay: (Long) -> Unit,
    onPause: (Long) -> Unit,
    onLap: (Long) -> Unit,
    onReset: (Long) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val anyRunning = state.sessions.any { it.phase == StopwatchPhase.Running }
    var nowElapsed by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }

    // Shared frame tick while any card is Running and this tab is composed.
    LaunchedEffect(anyRunning) {
        if (!anyRunning) {
            nowElapsed = SystemClock.elapsedRealtime()
            return@LaunchedEffect
        }
        while (isActive) {
            withFrameNanos { }
            nowElapsed = SystemClock.elapsedRealtime()
            delay(16L)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.home_tab_stopwatch)) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = stringResource(R.string.content_desc_stopwatch_settings)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.content_desc_add_stopwatch)
                )
            }
        }
    ) { padding ->
        KeepTimerScreenOn(state.keepScreenOn)
        if (!state.ready) {
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = ListRowMetrics.horizontalInsetDp.dp),
            contentPadding = PaddingValues(
                top = ListRowMetrics.listTopPaddingDp.dp,
                bottom = ListRowMetrics.listBottomPaddingDp.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(ListRowMetrics.cardGapDp.dp)
        ) {
            items(state.sessions, key = { it.id }) { session ->
                ListSwipeToDelete(onDelete = {
                    onDelete(session.id)
                    coroutineScope.launch {
                        snackbarHostState.showDeleteUndo(
                            message = context.getString(R.string.stopwatch_deleted),
                            actionLabel = context.getString(R.string.stopwatch_undo),
                            onUndo = onUndo,
                            onDismissed = { onClearUndo(session.id) },
                        )
                    }
                }) {
                    StopwatchCard(
                        session = session,
                        nowElapsed = nowElapsed,
                        canLap = state.canLap(session),
                        onOpen = { onOpenDetail(session.id) },
                        onPlay = { onPlay(session.id) },
                        onPause = { onPause(session.id) },
                        onLap = { onLap(session.id) },
                        onReset = { onReset(session.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StopwatchCard(
    session: StopwatchSession,
    nowElapsed: Long,
    canLap: Boolean,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit
) {
    val elapsed = StopwatchTransitions.elapsedAt(session, nowElapsed)
    val lastLap = session.laps.lastOrNull()
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(ListRowMetrics.cardPaddingDp.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = session.label?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.stopwatch_unnamed),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            StopwatchDigits(
                text = formatStopwatchElapsed(elapsed),
                style = MaterialTheme.typography.titleLarge,
                figurativeHybrid = true,
                role = FigurativeDigitRole.TimerList,
                modifier = Modifier.fillMaxWidth()
            )
            if (session.laps.isNotEmpty()) {
                Text(
                    text = if (lastLap != null) {
                        stringResource(
                            R.string.stopwatch_laps_summary,
                            session.laps.size,
                            formatStopwatchElapsed(lastLap.splitMillis)
                        )
                    } else {
                        stringResource(R.string.stopwatch_laps_count, session.laps.size)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StopwatchControls(
                phase = session.phase,
                canLap = canLap,
                onPlay = onPlay,
                onPause = onPause,
                onLap = onLap,
                onReset = onReset
            )
        }
    }
}

@Composable
internal fun StopwatchDigits(
    text: String,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.displayLarge.copy(
        fontFeatureSettings = "tnum",
        fontWeight = FontWeight.Medium
    ),
    /**
     * Option 2 hybrid: when true and figurative Settings ON, draw figurative
     * `MM:SS` / `H:MM:SS` + plain Text `.cc`. Call sites: detail + list cards.
     * Lap rows / shade / notification stay plain Text (do not pass true here).
     */
    figurativeHybrid: Boolean = false,
    /** Size role when hybrid is on. Detail uses [StopwatchFocus]; list reuses [TimerList]. */
    role: FigurativeDigitRole = FigurativeDigitRole.StopwatchFocus,
    modifier: Modifier = Modifier
) {
    val config = rememberFigurativeDigitsConfig()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val plain: @Composable () -> Unit = {
            Text(
                text = text,
                style = style.copy(fontFeatureSettings = "tnum"),
                modifier = modifier
            )
        }
        if (!figurativeHybrid || !config.enabled) {
            plain()
            return@CompositionLocalProvider
        }
        val parts = splitStopwatchFigurativeDisplay(text)
        if (parts == null) {
            plain()
            return@CompositionLocalProvider
        }
        when (val parsed = LemurGlyphMapper.parseTimeText(parts.timeText)) {
            LemurGlyphParseResult.Fallback -> plain()
            is LemurGlyphParseResult.Mapped -> {
                val tint = if (style.color == Color.Unspecified) {
                    LocalContentColor.current
                } else {
                    style.color
                }
                val density = LocalDensity.current
                BoxWithConstraints(modifier = modifier) {
                    val scaledSp = FigurativeDigitSizes.scaledSp(
                        role,
                        config.sizeStep
                    )
                    val scaledHeightDp = scaledSp.sp.toDigitHeightDp()
                    // Joint clamp: figurative MM:SS + plain ".cc" share one row (Large wrap fix).
                    val containerDp = constraintWidthDp(maxWidth)
                    val heightDpValue = FigurativeDigitSizes.clampedStopwatchHybridHeightDp(
                        scaledHeightDp = scaledHeightDp.value,
                        glyphs = parsed.glyphs,
                        maxWidthDp = containerDp,
                        centisecondTextLength = parts.centisecondText.length
                    )
                    val heightDp = heightDpValue.dp
                    val ccSp = with(density) { heightDp.toSp() }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LemurTimeRow(
                            glyphs = parsed.glyphs,
                            height = heightDp,
                            tint = tint,
                            contentDescription = text
                        )
                        Text(
                            text = parts.centisecondText,
                            style = style.copy(
                                fontFeatureSettings = "tnum",
                                fontSize = ccSp,
                                lineHeight = ccSp,
                                color = tint
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun StopwatchControls(
    phase: StopwatchPhase,
    canLap: Boolean,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (phase) {
            StopwatchPhase.Idle -> {
                Button(onClick = onPlay) { Text(stringResource(R.string.stopwatch_play)) }
            }
            StopwatchPhase.Running -> {
                Button(onClick = onPause) { Text(stringResource(R.string.stopwatch_pause)) }
                OutlinedButton(onClick = onLap, enabled = canLap) {
                    Text(stringResource(R.string.stopwatch_lap))
                }
            }
            StopwatchPhase.Paused -> {
                Button(onClick = onPlay) { Text(stringResource(R.string.stopwatch_resume)) }
                OutlinedButton(onClick = onReset) { Text(stringResource(R.string.stopwatch_reset)) }
            }
        }
    }
}

@Composable
internal fun LapList(laps: List<StopwatchLap>) {
    if (laps.isEmpty()) return
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        laps.asReversed().forEach { lap ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.stopwatch_lap_number, lap.number))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formatStopwatchElapsed(lap.splitMillis),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formatStopwatchElapsed(lap.totalMillis),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StopwatchListPreview() {
    LemurLoopTheme {
        StopwatchListContent(
            state = StopwatchUiState(
                sessions = listOf(
                    StopwatchSession.idle(id = 1L, label = "Cooking"),
                    StopwatchSession(
                        id = 2L,
                        label = null,
                        phase = StopwatchPhase.Running,
                        accumulatedMillis = 12_345L,
                        runStartedElapsedRealtime = SystemClock.elapsedRealtime() - 1_000L,
                        laps = listOf(StopwatchLap(1, 5_000L, 5_000L))
                    ),
                    StopwatchSession(
                        id = 3L,
                        label = "Work",
                        phase = StopwatchPhase.Paused,
                        accumulatedMillis = 90_000L,
                        runStartedElapsedRealtime = null,
                        laps = emptyList()
                    )
                ),
                ready = true
            ),
            onOpenSettings = {},
            onOpenDetail = {},
            onDelete = {},
            onUndo = {},
            onClearUndo = {},
            onAdd = {},
            onPlay = {},
            onPause = {},
            onLap = {},
            onReset = {}
        )
    }
}
