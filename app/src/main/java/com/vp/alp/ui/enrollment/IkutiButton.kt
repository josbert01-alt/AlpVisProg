package com.vp.alp.ui.enrollment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Tombol ikuti / berhenti ikuti course. Dipasang di halaman Topic. */
@Composable
fun IkutiButton(
    courseId: Int,
    viewModel: IkutiViewModel = viewModel(factory = IkutiViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(courseId) {
        viewModel.loadStatus(courseId)
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            state.status?.pemilik == true -> Text("Ini course buatanmu.")
            state.status?.diikuti == true -> OutlinedButton(
                onClick = { viewModel.berhenti(courseId) },
                enabled = !state.isLoading,
            ) { Text("Berhenti ikuti") }
            else -> Button(
                onClick = { viewModel.ikuti(courseId) },
                enabled = !state.isLoading,
            ) { Text("Ikuti course") }
        }
        if (state.errorMessage != null) {
            Text(state.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
        }
    }
}
