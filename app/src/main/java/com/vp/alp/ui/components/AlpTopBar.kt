package com.vp.alp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

// warna yang sama dengan Menu Utama
val WarnaHijau = Color(0xFF92d050)
val WarnaLatar = Color(0xFFe6eef5)

/** Judul atas berwarna hijau, sama seperti di Menu Utama. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlpTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null, // null = tidak ada tombol back
) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold, color = Color.White) },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White,
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = WarnaHijau),
    )
}
