package com.gondroid.evaluation.presentation.progress

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                ProgressSection.entries.forEachIndexed { index, entry ->
                    SegmentedButton(
                        selected = section == entry,
                        onClick = { section = entry },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ProgressSection.entries.size
                        ),
                        // No checkmark, as on iOS: it squeezed "Errores frecuentes" further.
                        icon = {},
                        label = {
                            Text(stringResource(entry.label), textAlign = TextAlign.Center)
                        }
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
