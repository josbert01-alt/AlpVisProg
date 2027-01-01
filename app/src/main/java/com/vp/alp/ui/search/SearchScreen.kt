package com.vp.alp.ui.search

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
fun SearchScreen(
    onCourseClick: (Course) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var keyword by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (keyword.isNotBlank()) viewModel.search(keyword)
    }

    SearchContent(
        state = state,
        keyword = keyword,
        onKeywordChange = {
            keyword = it
            viewModel.search(it)
        },
        onCourseClick = onCourseClick,
        onRetry = { viewModel.search(keyword) },
    )
}

/** STATELESS: hanya menggambar UI dari state. */
@Composable
fun SearchContent(
    state: SearchUiState,
    keyword: String,
    onKeywordChange: (String) -> Unit,
    onCourseClick: (Course) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        containerColor = WarnaLatar,
        topBar = { AlpTopBar(title = "Search") },
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            OutlinedTextField(
                value = keyword,
                onValueChange = onKeywordChange,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Cari judul course") },
            )

            when {
                state.isLoading -> LoadingBox()
                state.errorMessage != null -> ErrorBox(state.errorMessage, onRetry)
                !state.sudahCari -> Text(
                    text = "Ketik judul course yang mau dicari.",
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                state.courses.isEmpty() -> Text(
                    text = "Course tidak ditemukan.",
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.courses, key = { it.id }) { course ->
                        CourseListItem(course = course, onClick = { onCourseClick(course) })
                    }
                }
            }
        }
    }
}
