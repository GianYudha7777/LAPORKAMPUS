package com.example.laporkampus.ui.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.report.components.ReportForm
import com.example.laporkampus.ui.theme.*
import com.example.laporkampus.ui.viewmodel.CreateReportViewModel

/**
 * Layar utama pembuatan laporan fasilitas kampus.
 */
@Composable
fun CreateReportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToLocationPicker: (() -> Unit)? = null,
    viewModel: CreateReportViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = SurfaceLight,
        topBar = {
            AppTopBar(
                title = "Buat Laporan Fasilitas",
                onBack = onBack
            )
        },
        bottomBar = {
            Surface(
                color = White,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    PrimaryButton(
                        text = "Kirim Laporan",
                        onClick = { viewModel.submitReport() },
                        loading = uiState.isLoading,
                        enabled = !uiState.isCompressingPhoto
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header pengantar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryTint.copy(alpha = 0.6f)),
                border = BorderStroke(1.dp, Primary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Campaign,
                            contentDescription = null,
                            tint = White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Formulir Laporan Baru",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Ink
                        )
                        Text(
                            text = "Laporkan fasilitas kampus yang rusak untuk segera ditindaklanjuti.",
                            fontSize = 12.sp,
                            color = Gray,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Pesan Error Formulir Umum
            if (uiState.errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftRed),
                    border = BorderStroke(1.dp, StatusRejected.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = StatusRejected,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = uiState.errorMessage ?: "",
                            color = StatusRejected,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.clearError() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Tutup error",
                                tint = StatusRejected,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Formulir Utama
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                border = BorderStroke(1.dp, Line)
            ) {
                ReportForm(
                    uiState = uiState,
                    categories = CreateReportViewModel.AVAILABLE_CATEGORIES,
                    onJudulChange = viewModel::updateJudul,
                    onDeskripsiChange = viewModel::updateDeskripsi,
                    onKategoriSelect = viewModel::updateKategori,
                    onPhotoSelected = { uri ->
                        viewModel.onPhotoSelected(uri, context)
                    },
                    onPhotoRemoved = viewModel::onPhotoRemoved,
                    onPhotoError = viewModel::onPhotoActionFailed,
                    onLocationChanged = { name, lat, lng ->
                        viewModel.updateLokasi(name, lat, lng)
                    },
                    onNavigateToPicker = onNavigateToLocationPicker,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(Modifier.height(10.dp))
        }
    }

    // Dialog Sukses
    if (uiState.isSuccess) {
        val draft = uiState.lastCreatedDraft
        AlertDialog(
            onDismissRequest = { viewModel.dismissSuccess() },
            icon = {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .background(SoftTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Sukses",
                        tint = StatusDone,
                        modifier = Modifier.size(34.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Laporan Siap Dikirim!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Ink
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Data laporan berhasil divalidasi dan foto telah dikompresi menjadi ByteArray siap kirim.",
                        fontSize = 13.sp,
                        color = Gray,
                        lineHeight = 18.sp
                    )

                    if (draft != null) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = Line
                        )
                        Text(
                            text = "Ringkasan Laporan:",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Ink
                        )
                        Text(
                            text = "• Judul: ${draft.judul}",
                            fontSize = 12.sp,
                            color = Gray
                        )
                        Text(
                            text = "• Kategori: ${draft.kategori}",
                            fontSize = 12.sp,
                            color = Gray
                        )
                        Text(
                            text = "• Lokasi: ${draft.namaLokasi}",
                            fontSize = 12.sp,
                            color = Gray
                        )
                        if (draft.photoBytes != null) {
                            Text(
                                text = "• Foto Utama: ${draft.photoBytes.size / 1024} KB (JPEG)",
                                fontSize = 12.sp,
                                color = StatusDone
                            )
                        }
                        if (draft.thumbnailBytes != null) {
                            Text(
                                text = "• Thumbnail: ${draft.thumbnailBytes.size / 1024} KB (JPEG)",
                                fontSize = 12.sp,
                                color = StatusDone
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissSuccess()
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Selesai")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        viewModel.resetState()
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Primary)
                ) {
                    Text("Buat Laporan Lain", color = Primary)
                }
            }
        )
    }
}
