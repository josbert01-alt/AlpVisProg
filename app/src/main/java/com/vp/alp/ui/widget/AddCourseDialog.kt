package com.vp.alp.ui.widget

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@Composable
fun AddCourseDialog(
    courseName: String,
    courseDescription: String,
    courseImageUri: Uri?,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onChooseImage: () -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    isSaving: Boolean = false,
    title: String = "Add Course",
    subtitle: String = "Buat course baru",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Column {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    Text("Judul Course *", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = courseName,
                        onValueChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        placeholder = { Text("Masukkan judul course") },
                    )
                }
                Column {
                    Text("Deskripsi Course *", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = courseDescription,
                        onValueChange = onDescriptionChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        minLines = 3,
                        placeholder = { Text("Masukkan deskripsi course") },
                    )
                }
                Text("Gambar Course (Opsional)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Button(onClick = onChooseImage, modifier = Modifier.fillMaxWidth()) {
                    Text(if (courseImageUri == null) "Pilih gambar dari galeri" else "Ganti gambar")
                }
                if (courseImageUri != null) {
                    AsyncImage(
                        model = courseImageUri,
                        contentDescription = "Preview gambar course",
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = courseName.isNotBlank() && courseDescription.isNotBlank() && !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF405ED0)),
            ) { Text(if (isSaving) "Uploading..." else "Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Cancel", color = Color(0xFF405ED0))
            }
        },
    )
}
