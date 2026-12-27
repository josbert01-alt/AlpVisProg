package com.vp.alp.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vp.alp.domain.model.Course
import com.vp.alp.domain.model.Profile
import com.vp.alp.ui.components.AlpTopBar
import com.vp.alp.ui.components.CourseListItem
import com.vp.alp.ui.components.ErrorBox
import com.vp.alp.ui.components.LoadingBox
import com.vp.alp.ui.components.RemoteImage
import com.vp.alp.ui.components.WarnaLatar

/** STATEFUL: tahu ViewModel, mengumpulkan state, meneruskan event. */
@Composable
fun ProfileScreen(
    onEditClick: () -> Unit,
    onLogout: () -> Unit,
    onCourseClick: (Course) -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // dijalankan setiap layar ini dibuka, supaya datanya terbaru setelah Edit Profile
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    ProfileContent(
        state = state,
        onEditClick = onEditClick,
        onLogoutClick = {
            viewModel.logout()
            onLogout()
        },
        onCourseClick = onCourseClick,
        onRetry = viewModel::loadProfile,
    )
}

/** STATELESS: hanya menggambar UI dari state. */
@Composable
fun ProfileContent(
    state: ProfileUiState,
    onEditClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onCourseClick: (Course) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        containerColor = WarnaLatar,
        topBar = { AlpTopBar(title = "My Profile") },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding)

        when {
            state.profile != null -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { ProfileHeader(state.profile, onEditClick, onLogoutClick) }

                item {
                    Text(
                        text = "Course buatan saya",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (state.profile.courses.isEmpty()) {
                    item { Text("Kamu belum membuat course.") }
                }
                items(state.profile.courses, key = { it.id }) { course ->
                    CourseListItem(course = course, onClick = { onCourseClick(course) })
                }
            }
            state.errorMessage != null -> ErrorBox(state.errorMessage, onRetry, modifier)
            else -> LoadingBox(modifier)
        }
    }
}

/** Foto, nama, email, role, bio, dan tombol di bagian atas profil. */
@Composable
private fun ProfileHeader(profile: Profile, onEditClick: () -> Unit, onLogoutClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        RemoteImage(
            url = profile.fotoUrl,
            contentDescription = "Foto profil",
            modifier = Modifier.size(96.dp).clip(CircleShape),
        )
        Text(
            text = profile.nama,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text("${profile.email} (${profile.role})", style = MaterialTheme.typography.bodySmall)
        Text(
            text = profile.bio.ifEmpty { "Belum ada bio." },
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onEditClick) { Text("Edit Profile") }
            OutlinedButton(onClick = onLogoutClick) { Text("Logout") }
        }
    }
}
