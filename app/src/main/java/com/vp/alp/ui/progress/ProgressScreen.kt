package com.vp.alp.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vp.alp.domain.model.Course
import com.vp.alp.ui.components.AlpTopBar
import com.vp.alp.ui.components.CourseListItem
import com.vp.alp.ui.components.ErrorBox
import com.vp.alp.ui.components.LoadingBox
import com.vp.alp.ui.components.WarnaLatar

/** STATEFUL: tahu ViewModel, mengumpulkan state, meneruskan event. */
@Composable
fun ProgressScreen(
    onCourseClick: (Course) -> Unit,
    viewModel: ProgressViewModel = viewModel(factory = ProgressViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // dijalankan setiap layar ini dibuka, supaya course yang baru diikuti langsung muncul
    LaunchedEffect(Unit) {
        viewModel.loadCourses()
    }

    ProgressContent(
        state = state,
        onCourseClick = onCourseClick,
        onRetry = viewModel::loadCourses,
    )
}

/** STATELESS: hanya menggambar UI dari state. */
@Composable
fun ProgressContent(
    state: ProgressUiState,
    onCourseClick: (Course) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        containerColor = WarnaLatar,
        topBar = { AlpTopBar(title = "My Progress") },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding)

        when {
            state.isLoading -> LoadingBox(modifier)
            state.errorMessage != null -> ErrorBox(state.errorMessage, onRetry, modifier)
            state.courses.isEmpty() -> Text(
                text = "Belum ada course yang diikuti. Buka course lalu tekan Ikuti course.",
                modifier = modifier.padding(16.dp),
            )
            else -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.courses, key = { it.id }) { course ->
                    CourseListItem(course = course, onClick = { onCourseClick(course) })
                }
            }
        }
    }
}
