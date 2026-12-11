package com.example.laporkampus.ui.admin.review

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.data.model.ReportStatusHistory
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.components.EmptyView
import com.example.laporkampus.ui.components.ErrorView
import com.example.laporkampus.ui.components.LoadingView
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.components.StatusChip
import com.example.laporkampus.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminReviewScreen(
    viewModel: AdminReviewViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        // TopBar
        AppTopBar(
            title = "Tinjau Laporan",
            onBack = onBack
        )

        when {
            uiState.isReportLoading -> {
                LoadingView(message = "Memuat detail laporan...")
            }

            uiState.reportError != null && uiState.report == null -> {
                ErrorView(
                    message = uiState.reportError ?: "Gagal memuat detail laporan.",
                    onRetry = viewModel::loadReportDetail
                )
            }

            uiState.isReportNotFound || uiState.report == null -> {
                EmptyView(message = "Laporan tidak ditemukan.")
            }

            else -> {
                val report = uiState.report!!
                val photoBitmap = remember(report.fotoBase64, report.fotoThumbBase64) {
                    decodeBase64Image(report.fotoBase64 ?: report.fotoThumbBase64)
                }
                val allowedTransitions = remember(report.status) {
                    AdminReviewViewModel.getAllowedTransitions(report.status)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Pesan Sukses
                    if (uiState.actionSuccessMessage != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftTeal),
                            border = BorderStroke(1.dp, StatusDone.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusDone,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = uiState.actionSuccessMessage ?: "",
                                        fontSize = 13.sp,
                                        color = StatusDone,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                IconButton(
                                    onClick = viewModel::clearSuccessMessage,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Tutup",
                                        tint = StatusDone,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 1. Status & Waktu Dibuat
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusChip(status = report.status)

                        Text(
                            text = formatTimestamp(report.createdAtMillis),
                            fontSize = 12.sp,
                            color = Gray
                        )
                    }

                    // 2. Foto Laporan
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                        border = BorderStroke(1.dp, Line)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            val imageUrl = report.fotoUrl ?: report.fotoThumbUrl

                            when {
                                photoBitmap != null -> {
                                    Image(
                                        bitmap = photoBitmap.asImageBitmap(),
                                        contentDescription = "Foto laporan",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                !imageUrl.isNullOrBlank() -> {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Foto laporan",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                else -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ImageNotSupported,
                                            contentDescription = null,
                                            tint = Placeholder,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "Tidak ada foto",
                                            fontSize = 12.sp,
                                            color = Placeholder
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Detail Informasi Utama Laporan
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = BorderStroke(1.dp, Line)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = PrimaryTint,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = report.kategori,
                                        color = Primary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Text(
                                    text = "Pelapor: ${report.pelaporNama.ifBlank { "Mahasiswa" }}",
                                    fontSize = 11.sp,
                                    color = Gray,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Text(
                                text = report.judul,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Ink
                            )

                            HorizontalDivider(color = Line.copy(alpha = 0.6f))

                            Text(
                                text = "Deskripsi Kerusakan",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Gray
                            )

                            Text(
                                text = report.deskripsi,
                                fontSize = 14.sp,
                                color = Ink,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    // 4. Informasi Lokasi
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                        border = BorderStroke(1.dp, Line)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(28.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = report.namaLokasi.ifBlank { "Lokasi tidak ditentukan" },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Ink
                                )

                                if (report.lat != null && report.lng != null) {
                                    Text(
                                        text = "Koordinat: ${String.format(Locale.US, "%.5f", report.lat)}, ${String.format(Locale.US, "%.5f", report.lng)}",
                                        fontSize = 11.sp,
                                        color = Gray
                                    )
                                }
                            }
                        }
                    }

                    // 5. Catatan Admin Terakhir (jika ada)
                    if (!report.catatanAdminTerakhir.isNullOrBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftTeal),
                            border = BorderStroke(1.dp, StatusDone.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = StatusDone,
                                    modifier = Modifier.size(22.dp)
                                )

                                Spacer(Modifier.width(10.dp))

                                Column {
                                    Text(
                                        text = "Catatan Terbaru Admin",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusDone
                                    )

                                    Spacer(Modifier.height(4.dp))

                                    Text(
                                        text = report.catatanAdminTerakhir ?: "",
                                        fontSize = 13.sp,
                                        color = Ink
                                    )
                                }
                            }
                        }
                    }

                    // 6. FORM REVIEW DAN UPDATE STATUS ADMIN
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = BorderStroke(1.dp, Line)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RateReview,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Tinjau & Ubah Status",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Ink
                                )
                            }

                            if (allowedTransitions.isEmpty()) {
                                // Status Final (Selesai atau Ditolak)
                                val isSelesai = report.status == ReportStatus.SELESAI
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelesai) SoftTeal else SoftRed
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSelesai) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                                            contentDescription = null,
                                            tint = if (isSelesai) StatusDone else StatusRejected,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = "Laporan ini telah berstatus '${report.status.label}' (status final) dan tidak dapat diubah lagi.",
                                            fontSize = 13.sp,
                                            color = if (isSelesai) StatusDone else StatusRejected,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "Pilih Status Baru",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Gray
                                )

                                // Pilihan Status yang Tersedia
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    allowedTransitions.forEach { targetStatus ->
                                        val isSelected = uiState.selectedStatus == targetStatus
                                        SelectableStatusCard(
                                            modifier = Modifier.weight(1f),
                                            status = targetStatus,
                                            isSelected = isSelected,
                                            onClick = { viewModel.selectStatus(targetStatus) }
                                        )
                                    }
                                }

                                // TextField Catatan Admin
                                val isDitolakSelected = uiState.selectedStatus == ReportStatus.DITOLAK
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isDitolakSelected) "Catatan Admin (Wajib diisi)*" else "Catatan Admin (Opsional)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (uiState.noteError != null) StatusRejected else Ink
                                    )

                                    OutlinedTextField(
                                        value = uiState.adminNote,
                                        onValueChange = viewModel::updateAdminNote,
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = {
                                            Text(
                                                text = if (isDitolakSelected) {
                                                    "Berikan alasan mengapa laporan ini ditolak..."
                                                } else {
                                                    "Tambahkan catatan penanganan atau perbaikan..."
                                                },
                                                fontSize = 13.sp
                                            )
                                        },
                                        minLines = 3,
                                        maxLines = 5,
                                        shape = RoundedCornerShape(12.dp),
                                        isError = uiState.noteError != null,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Primary,
                                            unfocusedBorderColor = Line,
                                            errorBorderColor = StatusRejected
                                        )
                                    )

                                    if (uiState.noteError != null) {
                                        Text(
                                            text = uiState.noteError ?: "",
                                            fontSize = 11.sp,
                                            color = StatusRejected
                                        )
                                    }
                                }

                                // Pesan Error Aksi
                                if (uiState.actionErrorMessage != null) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = SoftRed)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ErrorOutline,
                                                contentDescription = null,
                                                tint = StatusRejected,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = uiState.actionErrorMessage ?: "",
                                                fontSize = 12.sp,
                                                color = StatusRejected
                                            )
                                        }
                                    }
                                }

                                // Tombol Submit
                                PrimaryButton(
                                    text = "Simpan Perubahan Status",
                                    onClick = viewModel::submitStatusUpdate,
                                    loading = uiState.isSubmitting,
                                    enabled = !uiState.isSubmitting && uiState.selectedStatus != null
                                )
                            }
                        }
                    }

                    // 7. TIMELINE RIWAYAT STATUS
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Riwayat Status Laporan",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink
                        )

                        when {
                            uiState.isHistoryLoading -> {
                                LoadingView(message = "Memuat riwayat status...")
                            }

                            uiState.isHistoryAccessDenied -> {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = SoftRed)
                                ) {
                                    Text(
                                        text = "Riwayat perubahan status hanya dapat diakses oleh pelapor atau admin.",
                                        fontSize = 12.sp,
                                        color = StatusRejected,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            uiState.historyError != null -> {
                                ErrorView(
                                    message = uiState.historyError ?: "Gagal memuat riwayat.",
                                    onRetry = viewModel::loadReportHistory
                                )
                            }

                            uiState.historyList.isEmpty() -> {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                                    border = BorderStroke(1.dp, Line)
                                ) {
                                    Text(
                                        text = "Belum ada riwayat perubahan status.",
                                        fontSize = 13.sp,
                                        color = Gray,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }

                            else -> {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    uiState.historyList.forEachIndexed { index, history ->
                                        TimelineItem(
                                            history = history,
                                            isLast = index == uiState.historyList.lastIndex
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

// Kartu Pilihan Status
@Composable
private fun SelectableStatusCard(
    modifier: Modifier = Modifier,
    status: ReportStatus,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val (accentColor, bgColor, icon) = when (status) {
        ReportStatus.DIPROSES -> Triple(StatusProcessing, SoftBlue, Icons.Outlined.Build)
        ReportStatus.SELESAI -> Triple(StatusDone, SoftTeal, Icons.Outlined.CheckCircle)
        ReportStatus.DITOLAK -> Triple(StatusRejected, SoftRed, Icons.Outlined.Cancel)
        ReportStatus.MENUNGGU -> Triple(StatusWaiting, PrimaryTint, Icons.Outlined.HourglassTop)
    }

    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) bgColor else SurfaceLight
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) accentColor else Line
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) accentColor else Gray,
                modifier = Modifier.size(22.dp)
            )

            Text(
                text = status.label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) accentColor else Ink
            )
        }
    }
}

// Item Timeline Komponen
@Composable
private fun TimelineItem(
    history: ReportStatusHistory,
    isLast: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Indikator Garis & Titik Timeline
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(end = 12.dp, top = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Primary)
            )

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(60.dp)
                        .background(Line)
                )
            }
        }

        // Kartu Detail Item Timeline
        Card(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
            border = BorderStroke(1.dp, Line)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusChip(status = history.statusLama)
                        Icon(
                            imageVector = Icons.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        StatusChip(status = history.statusBaru)
                    }

                    Text(
                        text = formatTimestamp(history.createdAtMillis),
                        fontSize = 11.sp,
                        color = Placeholder
                    )
                }

                if (history.createdByName.isNotBlank()) {
                    Text(
                        text = "Oleh: ${history.createdByName}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Gray
                    )
                }

                if (!history.catatan.isNullOrBlank()) {
                    Text(
                        text = "Catatan: ${history.catatan}",
                        fontSize = 12.sp,
                        color = Ink
                    )
                }
            }
        }
    }
}

// Format Waktu Helper
private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0L) return "-"
    return try {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        sdf.format(Date(timestamp))
    } catch (_: Exception) {
        "-"
    }
}

// Base64 Image Decoder Helper
private fun decodeBase64Image(value: String?): Bitmap? {
    if (value.isNullOrBlank()) return null
    return try {
        val cleanValue = value.substringAfter("base64,", value)
        val bytes = Base64.decode(cleanValue, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}
