package com.example.laporkampus.ui.report

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.ui.components.AppTextField
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.theme.*
import com.example.laporkampus.ui.viewmodel.CreateReportViewModel

@Composable
fun CreateReportScreen(
    viewModel: CreateReportViewModel,
    onBack: () -> Unit,
    onPickLocation: () -> Unit,
    onSubmit: (reportId: String) -> Unit
) {

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var currentCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Launcher untuk mengambil foto dari kamera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentCameraUri != null) {
            viewModel.onFotoSelected(context, currentCameraUri!!)
        }
    }

    // Launcher untuk memilih foto dari galeri (Photo Picker)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onFotoSelected(context, uri)
        }
    }

    // Decode bitmap preview dari cache Uri
    val previewBitmap = remember(uiState.fotoUri) {
        uiState.fotoUri?.let { uri ->
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    // Dialog Pilihan Sumber Foto (Kamera / Galeri)
    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            title = {
                Text(
                    text = "Pilih Sumber Foto",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Ink
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Pilih metode pengambilan foto kerusakan fasilitas:",
                        fontSize = 13.sp,
                        color = Gray
                    )

                    OutlinedButton(
                        onClick = {
                            showPhotoSourceDialog = false
                            val uri = viewModel.createCameraTempUri(context)
                            if (uri != null) {
                                currentCameraUri = uri
                                cameraLauncher.launch(uri)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Primary)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Kamera (Ambil Foto)", color = Primary)
                    }

                    OutlinedButton(
                        onClick = {
                            showPhotoSourceDialog = false
                            galleryLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Primary)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Galeri (Pilih Foto)", color = Primary)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoSourceDialog = false }) {
                    Text("Batal", color = Gray)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .imePadding()
    ) {

        // Header dengan tombol kembali.
        AppTopBar(
            title = "Buat Laporan",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // Header deskripsi singkat
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Pelaporan Fasilitas Kampus",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )

                Text(
                    text = "Isi formulir berikut untuk melaporkan fasilitas yang mengalami kerusakan.",
                    fontSize = 13.sp,
                    color = Gray
                )
            }

            // 1. JUDUL LAPORAN
            AppTextField(
                label = "Judul Laporan *",
                value = uiState.judul,
                onChange = viewModel::onJudulChanged,
                placeholder = "Contoh: AC Mati di Ruang R301",
                error = uiState.judulError
            )

            // 2. KATEGORI FASILITAS
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Kategori Fasilitas *",
                    style = MaterialTheme.typography.labelLarge,
                    color = Ink
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(viewModel.availableCategories) { category ->
                        val isSelected = uiState.kategori == category

                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                viewModel.onKategoriSelected(category)
                            },
                            label = {
                                Text(
                                    text = category,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Primary,
                                selectedLabelColor = White,
                                containerColor = SurfaceLight,
                                labelColor = Ink
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = Line,
                                selectedBorderColor = Primary
                            )
                        )
                    }
                }

                if (uiState.kategoriError != null) {
                    Text(
                        text = uiState.kategoriError!!,
                        color = StatusRejected,
                        fontSize = 12.sp
                    )
                }
            }

            // 3. DESKRIPSI KERUSAKAN
            AppTextField(
                label = "Deskripsi Kerusakan *",
                value = uiState.deskripsi,
                onChange = viewModel::onDeskripsiChanged,
                placeholder = "Jelaskan secara detail kerusakan atau keluhan fasilitas...",
                minLines = 4,
                error = uiState.deskripsiError
            )

            // 4. LOKASI FASILITAS
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Lokasi Fasilitas *",
                    style = MaterialTheme.typography.labelLarge,
                    color = Ink
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onPickLocation),
                    color = SurfaceLight,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (uiState.lokasiError != null) StatusRejected else Line
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = if (uiState.namaLokasi.isNotBlank()) Primary else Placeholder,
                                modifier = Modifier.size(24.dp)
                            )

                            Column {
                                if (uiState.namaLokasi.isNotBlank()) {
                                    Text(
                                        text = uiState.namaLokasi,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Ink
                                    )
                                    if (uiState.lat != null && uiState.lng != null) {
                                        Text(
                                            text = "Koordinat: ${uiState.lat}, ${uiState.lng}",
                                            fontSize = 11.sp,
                                            color = Gray
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Pilih lokasi pada peta",
                                        fontSize = 14.sp,
                                        color = Placeholder
                                    )
                                    Text(
                                        text = "Ketuk untuk memilih lokasi gedung/ruangan",
                                        fontSize = 11.sp,
                                        color = Gray
                                    )
                                }
                            }
                        }

                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = "Pilih Lokasi",
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (uiState.lokasiError != null) {
                    Text(
                        text = uiState.lokasiError!!,
                        color = StatusRejected,
                        fontSize = 12.sp
                    )
                }
            }

            // 5. FOTO KERUSAKAN (OPSIONAL)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Foto Kerusakan",
                        style = MaterialTheme.typography.labelLarge,
                        color = Ink
                    )

                    Text(
                        text = "(Opsional)",
                        fontSize = 12.sp,
                        color = Gray
                    )
                }

                when {
                    // State: Sedang Mengompres Foto
                    uiState.isCompressingFoto -> {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                            border = BorderStroke(1.dp, Line)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Mengompres & memproses foto...",
                                    fontSize = 13.sp,
                                    color = Gray
                                )
                            }
                        }
                    }

                    // State: Foto Berhasil Dipilih & Ada Preview
                    previewBitmap != null -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Line)
                            ) {
                                Image(
                                    bitmap = previewBitmap,
                                    contentDescription = "Preview foto kerusakan",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showPhotoSourceDialog = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Primary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        tint = Primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ganti Foto", color = Primary, fontSize = 13.sp)
                                }

                                OutlinedButton(
                                    onClick = { viewModel.removeFoto() },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, StatusRejected)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = StatusRejected,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Hapus Foto", color = StatusRejected, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    // State: Belum Ada Foto (Placeholder)
                    else -> {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clickable { showPhotoSourceDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = SurfaceLight
                            ),
                            border = BorderStroke(1.dp, Line)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddAPhoto,
                                    contentDescription = "Tambah foto",
                                    tint = Primary,
                                    modifier = Modifier.size(36.dp)
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = "Tambah Foto Kerusakan",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Ink
                                )

                                Text(
                                    text = "Ambil dari kamera atau pilih dari galeri",
                                    fontSize = 12.sp,
                                    color = Gray
                                )
                            }
                        }
                    }
                }

                if (uiState.fotoError != null) {
                    Text(
                        text = uiState.fotoError!!,
                        color = StatusRejected,
                        fontSize = 12.sp
                    )
                }
            }

            // PESAN ERROR GENERAL
            if (uiState.generalError != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SoftRed,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = uiState.generalError!!,
                        color = StatusRejected,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // TOMBOL SUBMIT
            PrimaryButton(
                text = "Kirim Laporan",
                onClick = {
                    viewModel.submitReport { reportId ->
                        onSubmit(reportId)
                    }
                },
                loading = uiState.isLoading,
                enabled = !uiState.isLoading,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
        }
    }
}
