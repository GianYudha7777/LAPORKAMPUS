package com.example.laporkampus.ui.report.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.ui.theme.*

/**
 * Data preset lokasi kampus untuk memudahkan pengisian lokasi pada tahap pertama.
 */
data class CampusLocationPreset(
    val name: String,
    val lat: Double,
    val lng: Double
)

val DEFAULT_CAMPUS_PRESETS = listOf(
    CampusLocationPreset("Gedung Kuliah A", -6.200000, 106.816666),
    CampusLocationPreset("Gedung Kuliah B", -6.200150, 106.816900),
    CampusLocationPreset("Perpustakaan Pusat", -6.200500, 106.817200),
    CampusLocationPreset("Lab Komputer Terpadu", -6.200300, 106.816400),
    CampusLocationPreset("Gedung Rektorat", -6.199800, 106.816100),
    CampusLocationPreset("Kantin Utama Kampus", -6.200700, 106.816800)
)

/**
 * Komponen bagian informasi lokasi laporan.
 */
@Composable
fun LocationSection(
    namaLokasi: String,
    latitude: Double?,
    longitude: Double?,
    error: String?,
    onLocationChanged: (name: String, lat: Double?, lng: Double?) -> Unit,
    onNavigateToPicker: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showManualInputDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Lokasi Fasilitas",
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

            if (namaLokasi.isNotBlank()) {
                TextButton(
                    onClick = {
                        if (onNavigateToPicker != null) {
                            onNavigateToPicker()
                        } else {
                            showManualInputDialog = true
                        }
                    },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Ubah Lokasi",
                        fontSize = 12.sp,
                        color = Primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (namaLokasi.isNotBlank() && latitude != null && longitude != null) {
            // Tampilan lokasi sudah dipilih
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                border = BorderStroke(1.dp, Line)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PrimaryTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = namaLokasi,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Ink
                        )
                        Text(
                            text = "Koordinat: %.6f, %.6f".format(latitude, longitude),
                            fontSize = 11.sp,
                            color = Gray
                        )
                    }

                    IconButton(
                        onClick = {
                            if (onNavigateToPicker != null) {
                                onNavigateToPicker()
                            } else {
                                showManualInputDialog = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit lokasi",
                            tint = Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        } else {
            // Tampilan lokasi belum dipilih
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (onNavigateToPicker != null) {
                            onNavigateToPicker()
                        } else {
                            showManualInputDialog = true
                        }
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                border = BorderStroke(
                    1.dp,
                    if (error != null) StatusRejected else Line
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Line.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddLocationAlt,
                            contentDescription = null,
                            tint = Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Tentukan Lokasi Fasilitas",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Ink
                        )
                        Text(
                            text = "Pilih lokasi gedung atau masukkan manual",
                            fontSize = 11.sp,
                            color = Gray
                        )
                    }

                    Button(
                        onClick = {
                            if (onNavigateToPicker != null) {
                                onNavigateToPicker()
                            } else {
                                showManualInputDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Pilih",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Preset lokasi cepat
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Pilihan Cepat Lokasi Kampus:",
                fontSize = 11.sp,
                color = Gray
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(DEFAULT_CAMPUS_PRESETS) { preset ->
                    val isSelected = namaLokasi == preset.name
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            onLocationChanged(preset.name, preset.lat, preset.lng)
                        },
                        label = {
                            Text(preset.name, fontSize = 11.sp)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryTint,
                            selectedLabelColor = PrimaryDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) Primary else Line
                        )
                    )
                }
            }
        }

        if (error != null) {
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
                    text = error,
                    color = StatusRejected,
                    fontSize = 12.sp
                )
            }
        }
    }

    if (showManualInputDialog) {
        ManualLocationDialog(
            initialName = namaLokasi,
            initialLat = latitude,
            initialLng = longitude,
            onDismiss = { showManualInputDialog = false },
            onSave = { name, lat, lng ->
                onLocationChanged(name, lat, lng)
                showManualInputDialog = false
            }
        )
    }
}

/**
 * Dialog untuk input manual nama lokasi beserta koordinat latitude dan longitude.
 */
@Composable
fun ManualLocationDialog(
    initialName: String,
    initialLat: Double?,
    initialLng: Double?,
    onDismiss: () -> Unit,
    onSave: (name: String, lat: Double, lng: Double) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var latText by remember { mutableStateOf(initialLat?.toString() ?: "-6.200000") }
    var lngText by remember { mutableStateOf(initialLng?.toString() ?: "106.816666") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Tentukan Lokasi Fasilitas",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        validationError = null
                    },
                    label = { Text("Nama Lokasi / Ruangan") },
                    placeholder = { Text("Contoh: Gedung A Lt. 2 R.201") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = Line
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = latText,
                        onValueChange = {
                            latText = it
                            validationError = null
                        },
                        label = { Text("Latitude") },
                        placeholder = { Text("-90 s/d 90") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = Line
                        )
                    )

                    OutlinedTextField(
                        value = lngText,
                        onValueChange = {
                            lngText = it
                            validationError = null
                        },
                        label = { Text("Longitude") },
                        placeholder = { Text("-180 s/d 180") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = Line
                        )
                    )
                }

                if (validationError != null) {
                    Text(
                        text = validationError ?: "",
                        color = StatusRejected,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = "*Catatan: Koordinat valid berada pada -90 s/d 90 (lat) dan -180 s/d 180 (lng).",
                    fontSize = 11.sp,
                    color = Gray
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        validationError = "Nama lokasi tidak boleh kosong."
                        return@Button
                    }
                    val parsedLat = latText.toDoubleOrNull()
                    val parsedLng = lngText.toDoubleOrNull()

                    if (parsedLat == null || parsedLng == null) {
                        validationError = "Format koordinat tidak valid."
                        return@Button
                    }

                    if (parsedLat < -90.0 || parsedLat > 90.0 || parsedLng < -180.0 || parsedLng > 180.0) {
                        validationError = "Koordinat di luar batas (-90 s/d 90, -180 s/d 180)."
                        return@Button
                    }

                    onSave(name.trim(), parsedLat, parsedLng)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Simpan Lokasi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
