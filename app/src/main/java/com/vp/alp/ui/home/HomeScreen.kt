package com.vp.alp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vp.alp.ui.components.CourseListItem
import com.vp.alp.ui.components.ErrorBox
import com.vp.alp.ui.components.LoadingBox

/** STATEFUL: tahu ViewModel, mengumpulkan state, meneruskan event. */
@Composable
fun HomeScreen(
    onCourseClick: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        state = state,
        onCourseClick = onCourseClick,
        onRetry = viewModel::loadCourses,
    )
}

/** STATELESS: hanya menggambar UI dari state -> mudah di-preview & dites. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeUiState,
    onCourseClick: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Course") }) },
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
                        onClick = { onCourseClick(course.id) },
                    )
                }
            }
        }
    }
}
