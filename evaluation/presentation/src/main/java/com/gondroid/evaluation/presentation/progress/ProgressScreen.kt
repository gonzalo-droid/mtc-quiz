package com.gondroid.evaluation.presentation.progress

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gondroid.evaluation.presentation.R
import com.gondroid.evaluation.presentation.history.HistoryScreenRoot
import com.gondroid.evaluation.presentation.review.ReviewErrorsScreenRoot
import com.gondroid.evaluation.presentation.stats.StatsScreenRoot

private enum class ProgressSection(val label: Int) {
    STATS(R.string.progress_stats),
    HISTORY(R.string.progress_history),
    ERRORS(R.string.progress_errors)
}

/** The Progreso tab: the three screens that used to hide behind the settings menu. */
@OptIn(ExperimentalMaterial3Api::class) // PrimaryTabRow
@Composable
fun ProgressScreenRoot() {
    var section by rememberSaveable { mutableStateOf(ProgressSection.STATS) }

    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Same heading as the Ajustes tab.
            Text(
                text = stringResource(R.string.progress_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            // Tabs, not segmented buttons: Material 3 keeps those for choosing options, not views.
            PrimaryTabRow(selectedTabIndex = section.ordinal) {
                ProgressSection.entries.forEach { entry ->
                    Tab(
                        selected = section == entry,
                        onClick = { section = entry },
                        text = { Text(stringResource(entry.label), maxLines = 1) }
                    )
                }
            }
            Box(Modifier.weight(1f)) {
                when (section) {
                    ProgressSection.STATS -> StatsScreenRoot()
                    ProgressSection.HISTORY -> HistoryScreenRoot()
                    ProgressSection.ERRORS -> ReviewErrorsScreenRoot()
                }
            }
        }
    }
}
