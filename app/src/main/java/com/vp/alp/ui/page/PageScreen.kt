package com.vp.alp.ui.page

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.vp.alp.domain.model.Page
import com.vp.alp.ui.components.ErrorBox
import com.vp.alp.ui.widget.AddPageDialog

@Composable
fun PageScreen(
    topicTitle: String,
    pages: List<Page>,
    currentIndex: Int,
    isOwner: Boolean,
    isLoading: Boolean,
    errorMessage: String? = null,
    onBack: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSavePage: (Page?, String, String, Uri?) -> Unit,
    onDeletePage: (Page) -> Unit,
    onRetry: () -> Unit = {}
) {
    val page = pages.getOrNull(currentIndex)

    // Dialog Add / Edit
    var showPageDialog by remember { mutableStateOf(false) }
    var isEdit by remember { mutableStateOf(false) }

    var pageTitle by remember { mutableStateOf("") }
    var pageDescription by remember { mutableStateOf("") }
    var pageImageUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pageImageUri = uri }

    var selectedPage by remember { mutableStateOf<Page?>(null) }

    // Dialog Delete
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text(
                    text = "< Back",
                    color = Color(0xFF405ED0)
                )
            }

            Text(
                text = topicTitle,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (errorMessage != null && pages.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null && pages.isEmpty() -> {
                ErrorBox(
                    message = errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize()
                )
            }

            page == null -> {
                // Belum ada Page
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Belum ada materi",
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isOwner) {
                        Button(
                            onClick = {
                                isEdit = false
                                selectedPage = null
                                pageTitle = ""
                                pageDescription = ""
                                pageImageUri = null
                                showPageDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF405ED0)
                            )
                        ) {
                            Text("+ Add Page")
                        }
                    }
                }
            }

            else -> {
                // Gambar Page
                if (!page.gambarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = page.gambarUrl,
                        contentDescription = page.judul,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Judul Page
                Text(
                    text = page.judul,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Isi Materi
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.LightGray),
                    color = Color.White
                ) {
                    Text(
                        text = page.isi,
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tombol Owner
                if (isOwner) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TextButton(
                            onClick = {
                                isEdit = true
                                selectedPage = page
                                pageTitle = page.judul
                                pageDescription = page.isi
                                pageImageUri = null
                                showPageDialog = true
                            }
                        ) {
                            Text(
                                "EDIT",
                                color = Color(0xFF405ED0)
                            )
                        }

                        TextButton(
                            onClick = {
                                showDeleteDialog = true
                            }
                        ) {
                            Text(
                                "DELETE",
                                color = Color.Red
                            )
                        }

                        TextButton(
                            onClick = {
                                isEdit = false
                                selectedPage = null
                                pageTitle = ""
                                pageDescription = ""
                                pageImageUri = null
                                showPageDialog = true
                            }
                        ) {
                            Text(
                                "+ ADD PAGE",
                                color = Color(0xFF405ED0)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Navigasi Page
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = onPrevious,
                        enabled = currentIndex > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF405ED0)
                        )
                    ) {
                        Text("BACK")
                    }

                    Button(
                        onClick = onNext,
                        enabled = currentIndex < pages.lastIndex,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF405ED0)
                        )
                    ) {
                        Text("NEXT")
                    }
                }
            }
        }
    }

    // Dialog Add / Edit Page
    if (showPageDialog) {
        AddPageDialog(
            pageTitle = pageTitle,
            pageDescription = pageDescription,
            pageImageUri = pageImageUri,
            existingImageUrl = selectedPage?.gambarUrl,
            isEdit = isEdit,
            onTitleChange = {
                pageTitle = it
            },
            onDescriptionChange = {
                pageDescription = it
            },
            onChooseImage = {
                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onDismiss = {
                showPageDialog = false
            },
            onSave = {
                onSavePage(
                    selectedPage,
                    pageTitle.trim(),
                    pageDescription.trim(),
                    pageImageUri
                )

                showPageDialog = false
            }
        )
    }

    // Dialog Delete Page
    if (showDeleteDialog && page != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Delete Page?")
            },
            text = {
                Text("Apakah kamu yakin ingin menghapus \"${page.judul}\"?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePage(page)
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        "Delete",
                        color = Color.Red
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
