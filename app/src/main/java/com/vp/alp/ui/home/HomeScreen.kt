package com.vp.alp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vp.alp.domain.model.Course
import com.vp.alp.ui.components.CourseListItem
import com.vp.alp.ui.components.ErrorBox
import com.vp.alp.ui.components.LoadingBox
import com.vp.alp.ui.widget.AddCourseDialog


/** STATEFUL: tahu ViewModel, mengumpulkan state, meneruskan event. */
@Composable
fun HomeScreen(
    pembuatId: Int,
    onCourseClick: (Course) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddCourseDialog by remember { mutableStateOf(false) }
    var courseName by remember { mutableStateOf("") }
    var courseDescription by remember { mutableStateOf("") }
    var courseImage by remember { mutableStateOf("") }

    HomeContent(
        state = state,
        onCourseClick = onCourseClick,
        onRetry = viewModel::loadCourses,
        onAddCourse = { showAddCourseDialog = true },
    )
    if (showAddCourseDialog) {
        AddCourseDialog(
            courseName = courseName,
            courseDescription = courseDescription,
            courseImage = courseImage,
            onNameChange = {
                courseName = it
            },
            onDescriptionChange = {
                courseDescription = it
            },
            onImageChange = {
                courseImage = it
            },
            onDismiss = {
                showAddCourseDialog = false
            },
            onSave = {
                viewModel.createCourse(
                    judul = courseName,
                    deskripsi = courseDescription,
                    gambar = courseImage,
                    pembuatId = pembuatId,
                )
                showAddCourseDialog = false
                courseName = ""
                courseDescription = ""
                courseImage = ""
            }
        )
    }
}

/** STATELESS: hanya menggambar UI dari state -> mudah di-preview & dites. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeUiState,
    onCourseClick: (Course) -> Unit,
    onRetry: () -> Unit,
    onAddCourse: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Course") }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onAddCourse()
                },
                containerColor = Color(0xFF405ED0),
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Course"
                )
            }
        },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding)

        when {
            state.isLoading -> LoadingBox(modifier)
            state.errorMessage != null -> ErrorBox(state.errorMessage, onRetry, modifier)
            state.courses.isEmpty() -> Text(
                text = "Belum ada course.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = modifier.padding(16.dp),
            )
            else -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.courses, key = { it.id }) { course ->
                    CourseListItem(
                        course = course,
                        onClick = { onCourseClick(course) },
                    )
                }
            }
        }
    }
}
