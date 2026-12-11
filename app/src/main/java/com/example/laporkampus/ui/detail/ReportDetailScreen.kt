package com.example.laporkampus.ui.detail

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.laporkampus.data.model.ReportStatusHistory
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.components.EmptyView
import com.example.laporkampus.ui.components.ErrorView
import com.example.laporkampus.ui.components.LoadingView
import com.example.laporkampus.ui.components.StatusChip
import com.example.laporkampus.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportDetailScreen(
    viewModel: ReportDetailViewModel,
    onBack: () -> Unit
) {

    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {

        // Header TopBar
        AppTopBar(
            title = "Detail Laporan",
            onBack = onBack
        )

        when {
            uiState.isReportLoading -> {
                LoadingView(message = "Memuat detail laporan...")
            }

            uiState.reportError != null && uiState.report == null -> {
                ErrorView(
                    message = uiState.reportError!!,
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

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {

                    // 1. Status & Waktu Pembuatan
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

                    // 3. Detail Utama Laporan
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
                                    color = Gray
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

                    // 5. Catatan Admin Terakhir (Tampil HANYA jika ada)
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
                                        text = report.catatanAdminTerakhir!!,
                                        fontSize = 13.sp,
                                        color = Ink
                                    )
                                }
                            }
                        }
                    }

                    // 6. TIMELINE RIWAYAT STATUS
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
                                    message = uiState.historyError!!,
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
