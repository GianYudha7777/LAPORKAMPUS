
package com.example.laporkampus.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.ui.theme.Ink
import com.example.laporkampus.ui.theme.Primary
import com.example.laporkampus.ui.theme.White

@Composable
fun AuthBrandHeader(
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Logo hanya sebagai identitas visual.
        // Tidak menggunakan clickable atau aksi navigasi.
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(
                    color = Primary,
                    shape = RoundedCornerShape(13.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Logo LaporKampus",
                tint = White,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        // Nama dan deskripsi aplikasi hanya berupa teks.
        Column {

            Text(
                text = "LaporKampus",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            Text(
                text = "Aplikasi pelaporan fasilitas",
                fontSize = 12.sp,
                color = Color(0xFF6B7A80)
            )
        }
    }
}
