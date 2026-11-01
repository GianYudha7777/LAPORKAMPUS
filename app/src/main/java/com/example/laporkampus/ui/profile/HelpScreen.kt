package com.example.laporkampus.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.theme.White

@Composable
fun HelpScreen(
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {

        AppTopBar(
            title = "Bantuan",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "Panduan LaporKampus",
                style = MaterialTheme.typography.headlineMedium
            )

            HelpCard(
                title = "1. Login atau Daftar",
                description = "Gunakan email kampus untuk masuk. Mahasiswa baru dapat membuat akun melalui halaman Daftar Akun."
            )

            HelpCard(
                title = "2. Membuat Laporan",
                description = "Tekan tombol tambah pada Beranda, isi judul, kategori, deskripsi, foto kerusakan, dan lokasi fasilitas kampus."
            )

            HelpCard(
                title = "3. Memantau Laporan",
                description = "Buka menu Riwayat untuk melihat laporan yang pernah dikirim beserta status terbarunya."
            )

            HelpCard(
                title = "4. Status Laporan",
                description = "Menunggu berarti laporan belum ditangani. Diproses berarti sedang ditangani. Selesai berarti penanganan telah selesai. Ditolak berarti laporan tidak dapat diproses dan memiliki alasan dari Admin."
            )

            HelpCard(
                title = "5. Bantuan Akun",
                description = "Jika lupa password, gunakan fitur Lupa Password pada halaman Login."
            )
        }
    }
}

@Composable
private fun HelpCard(
    title: String,
    description: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F6F7)
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}