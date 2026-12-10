package com.elroi.lemurloop.ui.screen.reminder

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.elroi.lemurloop.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderAboutPriorityScreen(
    onBack: () -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.reminder_about_priority_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.btn_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            PriorityPhone(
                title = stringResource(R.string.reminder_priority_low),
                body = stringResource(R.string.reminder_about_low_body),
                dock = PriorityDock.Top,
            )
            PriorityPhone(
                title = stringResource(R.string.reminder_priority_medium),
                body = stringResource(R.string.reminder_about_medium_body),
                dock = PriorityDock.Bottom,
            )
            PriorityPhone(
                title = stringResource(R.string.reminder_priority_high),
                body = stringResource(R.string.reminder_about_high_body),
                dock = PriorityDock.Fill,
            )
        }
    }
}

private enum class PriorityDock { Top, Bottom, Fill }

@Composable
private fun PriorityPhone(
    title: String,
    body: String,
    dock: PriorityDock,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp))
                .padding(16.dp),
            contentAlignment = when (dock) {
                PriorityDock.Top -> Alignment.TopCenter
                PriorityDock.Bottom -> Alignment.BottomCenter
                PriorityDock.Fill -> Alignment.Center
            },
        ) {
            Surface(
                modifier = if (dock == PriorityDock.Fill) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Text(
                    body,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}
