package com.example.laporkampus.ui.report.components

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.ui.components.AppTextField
import com.example.laporkampus.ui.theme.*
import com.example.laporkampus.ui.viewmodel.CreateReportUiState

/**
 * Komponen formulir utama pengisian laporan fasilitas.
 */
@Composable
fun ReportForm(
    uiState: CreateReportUiState,
    categories: List<String>,
    onJudulChange: (String) -> Unit,
    onDeskripsiChange: (String) -> Unit,
    onKategoriSelect: (String) -> Unit,
    onPhotoSelected: (Uri) -> Unit,
    onPhotoRemoved: () -> Unit,
    onPhotoError: (String) -> Unit,
    onLocationChanged: (name: String, lat: Double?, lng: Double?) -> Unit,
    onNavigateToPicker: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // ==========================================
        // 1. KATEGORI LAPORAN
        // ==========================================
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Kategori Fasilitas",
                    style = MaterialTheme.typography.labelLarge,
                    color = Ink,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = " *",
                    color = StatusRejected,
                    fontWeight = FontWeight.Bold
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(categories) { category ->
                    val isSelected = uiState.kategori == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onKategoriSelect(category) },
                        label = {
                            Text(
                                text = category,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Primary,
                            selectedLabelColor = White,
                            containerColor = White,
                            labelColor = Ink
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) Primary else Line
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            if (uiState.kategoriError != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = StatusRejected,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = uiState.kategoriError,
                        color = StatusRejected,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // ==========================================
        // 2. JUDUL LAPORAN
        // ==========================================
        AppTextField(
            label = "Judul Laporan *",
            value = uiState.judul,
            onChange = onJudulChange,
            placeholder = "Contoh: Kerusakan Lampu di Ruang 301",
            error = uiState.judulError,
            modifier = Modifier.fillMaxWidth()
        )

        // ==========================================
        // 3. DESKRIPSI LAPORAN
        // ==========================================
        AppTextField(
            label = "Deskripsi Laporan *",
            value = uiState.deskripsi,
            onChange = onDeskripsiChange,
            placeholder = "Jelaskan permasalahan, letak spesifik, atau gejala kerusakan secara detail...",
            error = uiState.deskripsiError,
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        // ==========================================
        // 4. BAGIAN FOTO BUKTI
        // ==========================================
        PhotoPickerSection(
            photoBitmap = uiState.photoPreviewBitmap,
            isCompressing = uiState.isCompressingPhoto,
            error = uiState.photoError,
            onPhotoSelected = onPhotoSelected,
            onPhotoRemoved = onPhotoRemoved,
            onError = onPhotoError
        )

        // ==========================================
        // 5. BAGIAN INFORMASI LOKASI
        // ==========================================
        LocationSection(
            namaLokasi = uiState.namaLokasi,
            latitude = uiState.latitude,
            longitude = uiState.longitude,
            error = uiState.lokasiError,
            onLocationChanged = onLocationChanged,
            onNavigateToPicker = onNavigateToPicker
        )
    }
}
