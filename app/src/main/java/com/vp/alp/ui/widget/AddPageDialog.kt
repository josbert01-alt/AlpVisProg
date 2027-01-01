package com.vp.alp.ui.widget

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@Composable
fun AddPageDialog(
    pageTitle: String,
    pageDescription: String,
    pageImageUri: Uri?,
    existingImageUrl: String?,
    isEdit: Boolean = false,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onChooseImage: () -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    isSaving: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = { Column {
            Text(if (isEdit) "Edit Page" else "Add Page", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(if (isEdit) "Ubah materi page" else "Buat materi page baru", fontSize = 12.sp, color = Color.Gray)
        } },
        text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(pageTitle, onTitleChange, modifier = Modifier.fillMaxWidth(), label = { Text("Judul Page *") }, singleLine = true)
            OutlinedTextField(pageDescription, onDescriptionChange, modifier = Modifier.fillMaxWidth(), label = { Text("Deskripsi / Penjelasan *") }, minLines = 4, maxLines = 6)
            Text("Gambar Page (Opsional)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Button(onClick = onChooseImage, modifier = Modifier.fillMaxWidth()) {
                Text(if (pageImageUri == null) "Pilih gambar dari galeri" else "Ganti gambar")
            }
            val hasPreview = pageImageUri != null || !existingImageUrl.isNullOrBlank()
            if (hasPreview) {
                AsyncImage(
                    model = pageImageUri ?: existingImageUrl,
                    contentDescription = "Preview gambar Page",
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )
            }
            if (isEdit && pageImageUri == null && !existingImageUrl.isNullOrBlank()) Text("Gambar lama akan tetap digunakan jika tidak memilih gambar baru.", fontSize = 11.sp, color = Color.Gray)
        } },
        confirmButton = { Button(onClick = onSave, enabled = pageTitle.isNotBlank() && pageDescription.isNotBlank() && !isSaving, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF405ED0))) { Text(if (isSaving) "Uploading..." else "Save") } },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel", color = Color(0xFF405ED0)) } }
    )
}
