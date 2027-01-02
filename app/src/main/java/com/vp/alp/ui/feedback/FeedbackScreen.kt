package com.vp.alp.ui.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(
    pembuatId: Int,
    topikId: Int,
    viewModel: FeedbackViewModel = viewModel(
        factory = FeedbackViewModel.Factory
    ),
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    //utk nambahin feedback
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showReplyDialog by rememberSaveable { mutableStateOf(false) }
    var isiPesan by rememberSaveable { mutableStateOf("") }

    var selectedFeedbackId by rememberSaveable { mutableStateOf<Int>(0) }
    var isiReply by rememberSaveable { mutableStateOf("") }


    // Jalan otomatis sekali saat screen dibuka / topikId berubah
    LaunchedEffect(topikId) {
        viewModel.loadFeedbacks(topikId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ulasan") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true }
            ) {
                Row{
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Ulasan")
                    Text(
                        text = "Reply",
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.errorMessage != null -> {
                    Text(
                        text = "Error: ${uiState.errorMessage}",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.feedbacks.isEmpty() -> {
                    Text(
                        text = "Belum ada ulasan untuk topik ini.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn {
                        items(uiState.feedbacks, key = { it.id }) { feedback ->
                            Row (
                                modifier = Modifier
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(text = feedback.namauser,
                                        color = Color.Gray)

                                    Text(text = feedback.isiPesan,
                                        modifier = Modifier
                                            .padding(start = 10.dp)
                                            .padding(bottom = 5.dp)
                                            .background(color = Color.White, shape = RoundedCornerShape(10.dp))
                                            .padding( 8.dp)
                                    )

                                    if (feedback.balasan != null) {
                                        Text(text = "Owner: ${feedback.balasan}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier
                                                .padding(bottom = 5.dp)
                                                .padding(start = 10.dp)
                                                .background(color = Color(159,226,87), shape = RoundedCornerShape(10.dp))
                                                .padding( 8.dp)
                                        )
                                    }
                                }

                                if (pembuatId == feedback.courseOwnerId) {
                                    Column {
                                        TextButton(
                                            onClick = {
                                                selectedFeedbackId = feedback.id
                                                showReplyDialog = true
                                            }
                                        ) {
                                            Text("Balas")
                                        }

                                        TextButton(
                                            onClick = {
                                                selectedFeedbackId = feedback.id
                                                viewModel.deleteFeedback(selectedFeedbackId, topikId)
                                            }
                                        ) {
                                            Text("delete",
                                                color = Color.Red)
                                        }

                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showAddDialog) {
            AddFeedbackDialog(
                isiPesan = isiPesan,
                onMessageChange = { isiPesan = it },
                onDismiss = {
                    showAddDialog = false
                },
                onSave = {
                    if (isiPesan.isNotBlank()) {
                        viewModel.sendFeedback(userId = pembuatId, topikId = topikId, isiPesan = isiPesan)
                        isiPesan = ""
                        showAddDialog = false
                    }
                }
            )
        }
        if (showReplyDialog) { // feedbackId: Int, topikId: Int, balasan: String
            replyFeedbackDialog(
                balasan = isiReply,
                onMessageChange = { isiReply = it },
                onDismiss = {
                    showReplyDialog = false
                },
                onSave = {
                    if (isiReply.isNotBlank()) {
                        viewModel.sendReply(feedbackId = selectedFeedbackId, topikId = topikId, balasan = isiReply)
                        isiReply = ""
                        showReplyDialog = false
                    }
                }
            )
        }
    }
}
@Composable
fun AddFeedbackDialog(
    isiPesan: String,
    onMessageChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit // unit = void
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tulis Ulasan") },
        text = {
            OutlinedTextField(
                value = isiPesan,
                onValueChange = onMessageChange,
                label = { Text("Pesan ulasan") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = onSave) {
                Text("Kirim")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}


@Composable
fun replyFeedbackDialog(
    balasan: String,
    onMessageChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tulis Ulasan") },
        text = {
            OutlinedTextField(
                value = balasan,
                onValueChange = onMessageChange,
                label = { Text("Pesan ulasan") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = onSave) {
                Text("Kirim")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}