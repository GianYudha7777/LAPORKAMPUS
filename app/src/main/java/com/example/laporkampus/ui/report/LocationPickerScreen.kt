package com.example.laporkampus.ui.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.report.components.CampusLocationPreset
import com.example.laporkampus.ui.report.components.DEFAULT_CAMPUS_PRESETS
import com.example.laporkampus.ui.theme.*

/**
 * Layar pemilihan lokasi fasilitas untuk tahap pertama (tanpa GPS/peta eksternal).
 */
@Composable
fun LocationPickerScreen(
    currentLocationName: String = "",
    currentLat: Double? = null,
    currentLng: Double? = null,
    onLocationSelected: (name: String, lat: Double, lng: Double) -> Unit,
    onBack: () -> Unit
) {
    var selectedName by remember { mutableStateOf(currentLocationName) }
    var selectedLat by remember { mutableStateOf(currentLat ?: -6.200000) }
    var selectedLng by remember { mutableStateOf(currentLng ?: 106.816666) }

    var isCustomLocation by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var customLatText by remember { mutableStateOf("-6.200000") }
    var customLngText by remember { mutableStateOf("106.816666") }
    var customError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = SurfaceLight,
        topBar = {
            AppTopBar(
                title = "Pilih Lokasi Fasilitas",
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
                        .padding(16.dp)
                ) {
                    PrimaryButton(
                        text = "Terapkan Lokasi",
                        onClick = {
                            if (isCustomLocation) {
                                if (customName.isBlank()) {
                                    customError = "Nama lokasi tidak boleh kosong"
                                    return@PrimaryButton
                                }
                                val lat = customLatText.toDoubleOrNull()
                                val lng = customLngText.toDoubleOrNull()
                                if (lat == null || lng == null) {
                                    customError = "Koordinat tidak valid"
                                    return@PrimaryButton
                                }
                                if (lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) {
                                    customError = "Koordinat di luar batas valid"
                                    return@PrimaryButton
                                }
                                onLocationSelected(customName.trim(), lat, lng)
                            } else {
                                if (selectedName.isBlank()) {
                                    // Default ke preset pertama jika belum ada yang terpilih
                                    val first = DEFAULT_CAMPUS_PRESETS.first()
                                    onLocationSelected(first.name, first.lat, first.lng)
                                } else {
                                    onLocationSelected(selectedName, selectedLat, selectedLng)
                                }
                            }
                            onBack()
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Banner info tahap 1
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SoftBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = StatusProcessing,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Tahap 1: Pemilihan lokasi gedung kampus terdaftar atau input koordinat manual. Fitur GPS dan peta interaktif akan diintegrasikan pada tahap selanjutnya.",
                            fontSize = 12.sp,
                            color = Ink,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Daftar Gedung & Area Kampus",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Ink
                )
            }

            items(DEFAULT_CAMPUS_PRESETS) { preset ->
                val isSelected = !isCustomLocation && selectedName == preset.name
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            isCustomLocation = false
                            selectedName = preset.name
                            selectedLat = preset.lat
                            selectedLng = preset.lng
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) PrimaryTint.copy(alpha = 0.5f) else White
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) Primary else Line
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                isCustomLocation = false
                                selectedName = preset.name
                                selectedLat = preset.lat
                                selectedLng = preset.lng
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = Primary)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Ink
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Koordinat: %.6f, %.6f".format(preset.lat, preset.lng),
                                fontSize = 11.sp,
                                color = Gray
                            )
                        }

                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = if (isSelected) Primary else Placeholder,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Opsi Input Manual
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Atau Tentukan Lokasi Lain Secara Manual",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Ink
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isCustomLocation = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCustomLocation) PrimaryTint.copy(alpha = 0.5f) else White
                    ),
                    border = BorderStroke(
                        width = if (isCustomLocation) 1.5.dp else 1.dp,
                        color = if (isCustomLocation) Primary else Line
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RadioButton(
                                selected = isCustomLocation,
                                onClick = { isCustomLocation = true },
                                colors = RadioButtonDefaults.colors(selectedColor = Primary)
                            )
                            Text(
                                text = "Lokasi Kustom / Ruangan Khusus",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Ink
                            )
                        }

                        if (isCustomLocation) {
                            OutlinedTextField(
                                value = customName,
                                onValueChange = {
                                    customName = it
                                    customError = null
                                },
                                label = { Text("Nama Lokasi / Ruangan") },
                                placeholder = { Text("Misal: Gedung C Lab Bahasa") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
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
                                    value = customLatText,
                                    onValueChange = {
                                        customLatText = it
                                        customError = null
                                    },
                                    label = { Text("Latitude") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Primary,
                                        unfocusedBorderColor = Line
                                    )
                                )

                                OutlinedTextField(
                                    value = customLngText,
                                    onValueChange = {
                                        customLngText = it
                                        customError = null
                                    },
                                    label = { Text("Longitude") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Primary,
                                        unfocusedBorderColor = Line
                                    )
                                )
                            }

                            if (customError != null) {
                                Text(
                                    text = customError ?: "",
                                    color = StatusRejected,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
