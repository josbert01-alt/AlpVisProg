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
fun AddTopicDialog(
    topicName: String,
    topicDescription: String,
    topicImageUri: Uri?,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onChooseImage: () -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    isSaving: Boolean = false,
    title: String = "Add Topic",
    subtitle: String = "Buat topic baru untuk course",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = { Column {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        } },
        text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(topicName, onNameChange, modifier = Modifier.fillMaxWidth(), label = { Text("Judul Topic *") }, singleLine = true)
            OutlinedTextField(topicDescription, onDescriptionChange, modifier = Modifier.fillMaxWidth(), label = { Text("Deskripsi Topic *") }, minLines = 3)
            Text("Gambar Topic (Opsional)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Button(onClick = onChooseImage, modifier = Modifier.fillMaxWidth()) {
                Text(if (topicImageUri == null) "Pilih gambar dari galeri" else "Ganti gambar")
            }
            if (topicImageUri != null) AsyncImage(model = topicImageUri, contentDescription = "Preview gambar Topic", modifier = Modifier.fillMaxWidth().height(140.dp))
        } },
        confirmButton = { Button(onClick = onSave, enabled = topicName.isNotBlank() && topicDescription.isNotBlank() && !isSaving, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF405ED0))) { Text(if (isSaving) "Uploading..." else "Save") } },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel", color = Color(0xFF405ED0)) } }
    )
}
