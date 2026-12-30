package com.vp.alp.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vp.alp.domain.model.Profile
import com.vp.alp.ui.components.AlpTopBar
import com.vp.alp.ui.components.ErrorBox
import com.vp.alp.ui.components.LoadingBox
import com.vp.alp.ui.components.RemoteImage
import com.vp.alp.ui.components.WarnaLatar

/** STATEFUL: tahu ViewModel, membuka galeri, kembali kalau sudah tersimpan. */
@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit,
    viewModel: EditProfileViewModel = viewModel(factory = EditProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // pemilih foto bawaan Android. uri = foto yang dipilih, null = batal
    val pilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.uploadFoto(context.contentResolver, uri)
    }

    LaunchedEffect(state.selesai) {
        if (state.selesai) onBackClick()
    }

    EditProfileContent(
        state = state,
        onBackClick = onBackClick,
        onFotoClick = {
            pilihFoto.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onSaveClick = viewModel::saveProfile,
        onRetry = viewModel::loadProfile,
    )
}

/** STATELESS: hanya menggambar UI dari state. */
@Composable
fun EditProfileContent(
    state: EditProfileUiState,
    onBackClick: () -> Unit,
    onFotoClick: () -> Unit,
    onSaveClick: (String, String) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        containerColor = WarnaLatar,
        topBar = { AlpTopBar(title = "Edit Profile", onBackClick = onBackClick) },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding)

        when {
            state.profile != null -> EditProfileForm(
                profile = state.profile,
                isSaving = state.isSaving,
                errorMessage = state.errorMessage,
                onFotoClick = onFotoClick,
                onSaveClick = onSaveClick,
                modifier = modifier,
            )
            state.errorMessage != null -> ErrorBox(state.errorMessage, onRetry, modifier)
            else -> LoadingBox(modifier)
        }
    }
}

/** Foto, kolom nama, kolom bio, dan tombol Simpan. */
@Composable
private fun EditProfileForm(
    profile: Profile,
    isSaving: Boolean,
    errorMessage: String?,
    onFotoClick: () -> Unit,
    onSaveClick: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // isi awal kolom = data lama
    var nama by rememberSaveable(profile.id) { mutableStateOf(profile.nama) }
    var bio by rememberSaveable(profile.id) { mutableStateOf(profile.bio) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RemoteImage(
            url = profile.fotoUrl,
            contentDescription = "Foto profil",
            modifier = Modifier.size(120.dp).clip(CircleShape),
        )
        TextButton(onClick = onFotoClick, enabled = !isSaving) { Text("Ganti foto") }

        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text("Nama") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("Bio") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        if (errorMessage != null) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = { onSaveClick(nama, bio) },
            enabled = !isSaving && nama.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (isSaving) "Menyimpan..." else "Simpan")
        }
    }
}
