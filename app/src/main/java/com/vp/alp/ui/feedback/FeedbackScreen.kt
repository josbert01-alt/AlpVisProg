package com.vp.alp.ui.feedback

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun FeedbackScreen(
    topikId: Int,
    viewModel: FeedbackViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Jalan otomatis sekali saat screen dibuka / topikId berubah
    LaunchedEffect(topikId) {
        viewModel.loadFeedbacks(topikId)
    }

    when {
        uiState.isLoading -> {
            CircularProgressIndicator()
        }
        uiState.errorMessage != null -> {
            Text(text = "Error: ${uiState.errorMessage}")
        }
        else -> {
            LazyColumn {
                items(uiState.feedbacks, key = { it.id }) { feedback ->
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = feedback.isiPesan)

                        // Cek apakah dosen sudah membalas
                        if (feedback.balasan != null) {
                            Text(text = "Balasan Dosen: ${feedback.balasan}")
                        } else {
                            Text(text = "Belum ada balasan")
                        }
                    }
                }
            }
        }
    }
}