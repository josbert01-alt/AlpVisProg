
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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AddPageDialog(
    pageTitle: String,
    pageDescription: String,
    pageImage: String,
    isEdit: Boolean = false,
    onTitleChange: (String) -> Unit,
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
                    text = if (isEdit) "Edit Page" else "Add Page",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (isEdit)
                        "Ubah materi page"
                    else
                        "Buat materi page baru",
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
                        text = "Judul Page *",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = pageTitle,
                        onValueChange = onTitleChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        placeholder = {
                            Text("Masukkan judul page")
                        }
                    )
                }

                Column {
                    Text(
                        text = "Deskripsi / Penjelasan *",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = pageDescription,
                        onValueChange = onDescriptionChange,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        minLines = 4,
                        maxLines = 6,
                        placeholder = {
                            Text("Masukkan penjelasan materi")
                        }
                    )
                }

                Column {
                    Text(
                        text = "Gambar Page (Opsional)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    OutlinedTextField(
                        value = pageImage,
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
                enabled = pageTitle.isNotBlank() &&
                        pageDescription.isNotBlank(),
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
