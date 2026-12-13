package com.vp.alp.ui.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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

@Composable
fun AddCourseDialog(
    courseName: String,
    courseDescription: String,
    courseImage: String,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onImageChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,

        title = {
            Column {
                Text(
                    text = "Add Course",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Buat course baru",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "Judul Course *",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = courseName,
                        onValueChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        placeholder = {
                            Text("Masukkan judul course")
                        }
                    )
                }
                Column {
                    Text(
                        text = "Deskripsi Course *",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = courseDescription,
                        onValueChange = onDescriptionChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        minLines = 3,
                        placeholder = {
                            Text("Masukkan deskripsi course")
                        }
                    )
                }
                Column {
                    Text(
                        text = "Gambar Course (Opsional)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = courseImage,
                        onValueChange = onImageChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        placeholder = {
                            Text("Masukkan URL gambar")
                        }
                    )
                }
            }
        },

        confirmButton = {
            Button(
                onClick = onSave,
                enabled = courseName.isNotBlank() &&
                        courseDescription.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF405ED0)
                )
            ) {
                Text("Save")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    text = "Cancel",
                    color = Color(0xFF405ED0)
                )
            }
        }
    )
}