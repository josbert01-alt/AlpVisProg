package com.vp.alp.ui.topic

import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import com.vp.alp.domain.model.Topic
import com.vp.alp.ui.widget.AddCourseDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vp.alp.ui.components.ErrorBox
import com.vp.alp.ui.components.LoadingBox
import com.vp.alp.ui.widget.AddTopicDialog
import com.vp.alp.ui.components.CourseInfoHeader
import com.vp.alp.ui.enrollment.IkutiButton

@Composable
fun TopicScreen(
    courseId: Int,
    courseName: String,
    courseDeskripsi: String,
    courseGambarUrl: String?,
    onBackClick: () -> Unit,
    onTopicClick: (Int, String) -> Unit,
    onFeedbackClick: (Int) -> Unit,
    viewModel: TopicViewModel = viewModel(
        factory = TopicViewModel.Factory
    )
){
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // State untuk dialog
    var showAddDialog by remember { mutableStateOf(false) }
    var topicName by remember { mutableStateOf("") }
    var topicDescription by remember { mutableStateOf("") }
    var topicImageUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> topicImageUri = uri }

    LaunchedEffect(courseId) {
        viewModel.loadTopics(courseId)
        viewModel.loadOwnership(courseId)
    }

    LaunchedEffect(state.isCourseDeleted) {
        if (state.isCourseDeleted) onBackClick()
    }

    // setelah course diedit, pakai data terbaru dari server
    val currentName = state.updatedCourse?.judul ?: courseName
    val currentDeskripsi = state.updatedCourse?.deskripsi ?: courseDeskripsi
    val currentGambarUrl = state.updatedCourse?.gambarUrl ?: courseGambarUrl

    var showEditCourse by remember { mutableStateOf(false) }
    var showDeleteCourse by remember { mutableStateOf(false) }
    var topicToEdit by remember { mutableStateOf<Topic?>(null) }
    var topicToDelete by remember { mutableStateOf<Topic?>(null) }
    var editName by remember { mutableStateOf("") }
    var editDescription by remember { mutableStateOf("") }
    var editImageUri by remember { mutableStateOf<Uri?>(null) }
    val editImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> editImageUri = uri }
    val pickEditImage = {
        editImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    TopicContent(
        state = state,
        courseId = courseId,
        courseName = currentName,
        courseDeskripsi = currentDeskripsi,
        courseGambarUrl = currentGambarUrl,
        onEditCourse = {
            editName = currentName
            editDescription = currentDeskripsi
            editImageUri = null
            showEditCourse = true
        },
        onDeleteCourse = { showDeleteCourse = true },
        onEditTopic = { topic ->
            editName = topic.judul
            editDescription = topic.deskripsi
            editImageUri = null
            topicToEdit = topic
        },
        onDeleteTopic = { topicToDelete = it },
        onTopicClick = onTopicClick,
        onFeedbackClick = onFeedbackClick,
        onRetry = {
            viewModel.loadTopics(courseId)
        },
        onAddTopic = {
            showAddDialog = true
        },
        onBackClick = onBackClick
    )

    if (showEditCourse) {
        AddCourseDialog(
            title = "Edit Course",
            subtitle = "Gambar lama tetap dipakai jika tidak diganti",
            courseName = editName,
            courseDescription = editDescription,
            courseImageUri = editImageUri,
            onNameChange = { editName = it },
            onDescriptionChange = { editDescription = it },
            onChooseImage = pickEditImage,
            onDismiss = { showEditCourse = false },
            onSave = {
                viewModel.updateCourse(
                    context.contentResolver, courseId, editName, editDescription, editImageUri
                )
                showEditCourse = false
            }
        )
    }

    topicToEdit?.let { topic ->
        AddTopicDialog(
            title = "Edit Topic",
            subtitle = "Gambar lama tetap dipakai jika tidak diganti",
            topicName = editName,
            topicDescription = editDescription,
            topicImageUri = editImageUri,
            onNameChange = { editName = it },
            onDescriptionChange = { editDescription = it },
            onChooseImage = pickEditImage,
            onDismiss = { topicToEdit = null },
            onSave = {
                viewModel.updateTopic(
                    context.contentResolver, topic, editName, editDescription, editImageUri
                )
                topicToEdit = null
            }
        )
    }

    if (showDeleteCourse) {
        ConfirmDeleteDialog(
            message = "Hapus course \"$currentName\"? Semua topic dan page di dalamnya ikut terhapus.",
            onConfirm = {
                viewModel.deleteCourse(courseId)
                showDeleteCourse = false
            },
            onDismiss = { showDeleteCourse = false }
        )
    }

    topicToDelete?.let { topic ->
        ConfirmDeleteDialog(
            message = "Hapus topic \"${topic.judul}\"? Semua page di dalamnya ikut terhapus.",
            onConfirm = {
                viewModel.deleteTopic(topic)
                topicToDelete = null
            },
            onDismiss = { topicToDelete = null }
        )
    }

    // Dialog tambah topic
    if (showAddDialog) {
        AddTopicDialog(
            topicName = topicName,
            topicDescription = topicDescription,
            topicImageUri = topicImageUri,

            onNameChange = {
                topicName = it
            },
            onDescriptionChange = {
                topicDescription = it
            },
            onChooseImage = {
                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },

            onDismiss = {
                showAddDialog = false
            },

            onSave = {
                viewModel.createTopic(
                    judul = topicName,
                    deskripsi = topicDescription,
                    contentResolver = context.contentResolver,
                    gambarUri = topicImageUri,
                    urutan = (state.topics.maxOfOrNull { it.urutan } ?: 0) + 1,
                    courseId = courseId
                )

                topicName = ""
                topicDescription = ""
                topicImageUri = null
                showAddDialog = false
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicContent(
    state: TopicUiState,
    courseId: Int,
    courseName: String,
    courseDeskripsi: String,
    courseGambarUrl: String?,
    onBackClick: () -> Unit,
    onFeedbackClick:(Int) -> Unit,
    onTopicClick: (Int, String) -> Unit,
    onRetry: () -> Unit,
    onAddTopic: () -> Unit,
    onEditCourse: () -> Unit,
    onDeleteCourse: () -> Unit,
    onEditTopic: (Topic) -> Unit,
    onDeleteTopic: (Topic) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = courseName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (state.isOwner) {
                        IconButton(onClick = onEditCourse) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Course")
                        }
                        IconButton(onClick = onDeleteCourse) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Course")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (state.isOwner) FloatingActionButton(
                onClick = onAddTopic,
                containerColor = Color(0xFF405ED0),
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Topic"
                )
            }
        }
    ) { innerPadding ->

        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when {
            state.isLoading -> {
                LoadingBox(modifier)
            }

            state.errorMessage != null -> {
                ErrorBox(
                    state.errorMessage,
                    onRetry,
                    modifier
                )
            }

            state.topics.isEmpty() -> {
                Box(
                    modifier = modifier,
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CourseInfoHeader(
                            gambarUrl = courseGambarUrl,
                            deskripsi = courseDeskripsi,
                            modifier = Modifier.padding(16.dp)
                        )
                        IkutiButton(courseId = courseId)
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(55.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Belum ada Topic",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (state.isOwner) "Tambahkan topic pertama untuk course ini."
                            else "Course ini belum memiliki topic.",
                            color = Color.Gray
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = modifier,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        CourseInfoHeader(
                            gambarUrl = courseGambarUrl,
                            deskripsi = courseDeskripsi
                        )
                        IkutiButton(courseId = courseId)
                        Text(
                            text = "Daftar Materi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${state.topics.size} Topics",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }

                    items(
                        items = state.topics,
                        key = { it.id }
                    ) { topic ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onTopicClick(
                                        topic.id,
                                        topic.judul
                                    )
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!topic.gambar.isNullOrBlank()) {
                                    AsyncImage(
                                        model = topic.gambar,
                                        contentDescription = topic.judul,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(
                                            Color(0xFFE8ECFF),
                                            RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = topic.urutan.toString(),
                                        color = Color(0xFF405ED0),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = topic.judul,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = topic.deskripsi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray,
                                        maxLines = 2
                                    )

                                    if (state.isOwner) {
                                        Row {
                                            IconButton(onClick = { onEditTopic(topic) }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit Topic")
                                            }
                                            IconButton(onClick = { onDeleteTopic(topic) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete Topic")
                                            }
                                        }
                                    }

                                    TextButton(
                                        onClick = { onFeedbackClick(topic.id) },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChatBubbleOutline,
                                            contentDescription = "Ulasan",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Ulasan")
                                    }
                                }

                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Open Topic",
                                    tint = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmDeleteDialog(message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Konfirmasi hapus") },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Hapus", color = Color.Red) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
