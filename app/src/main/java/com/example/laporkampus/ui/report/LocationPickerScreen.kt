package com.example.laporkampus.ui.report

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.laporkampus.ui.components.AppTextField
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.theme.*
import com.example.laporkampus.ui.viewmodel.CreateReportViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

// Lokasi Default: Politeknik Negeri Madiun (PNM) - Kampus 1
private const val PNM_KAMPUS_1_LAT = -7.6476858
private const val PNM_KAMPUS_1_LNG = 111.5265434
private const val PNM_DEFAULT_NAME = "Politeknik Negeri Madiun - Kampus 1"
private const val MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"

data class SearchResultItem(
    val name: String,
    val addressName: String,
    val lat: Double,
    val lng: Double
)

@Composable
fun LocationPickerScreen(
    viewModel: CreateReportViewModel,
    onBack: () -> Unit,
    onLocationConfirmed: (namaLokasi: String, lat: Double, lng: Double) -> Unit
) {

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    // Lokasi awal: Menggunakan data dari ViewModel jika ada, atau default Kampus 1 PNM Madiun
    val initialLat = uiState.lat ?: PNM_KAMPUS_1_LAT
    val initialLng = uiState.lng ?: PNM_KAMPUS_1_LNG
    val initialName = uiState.namaLokasi.ifBlank { PNM_DEFAULT_NAME }

    var selectedLat by remember { mutableDoubleStateOf(initialLat) }
    var selectedLng by remember { mutableDoubleStateOf(initialLng) }
    var locationNameInput by remember { mutableStateOf(initialName) }

    // State Search
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<SearchResultItem>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }

    // State Map & Status Error
    var isMapStyleLoaded by remember { mutableStateOf(false) }
    var mapLoadError by remember { mutableStateOf<String?>(null) }
    var gpsErrorMessage by remember { mutableStateOf<String?>(null) }
    var isLocatingUser by remember { mutableStateOf(false) }

    var showPermissionDeniedDialog by remember { mutableStateOf(false) }
    var mapLibreMapState by remember { mutableStateOf<MapLibreMap?>(null) }

    // Fused Location Client
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // Inisialisasi MapLibre SDK
    remember {
        MapLibre.getInstance(context)
    }

    // Inisialisasi MapView
    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
        }
    }

    // PENCARIAN DENGAN DEBOUNCE (500ms)
    LaunchedEffect(searchQuery) {
        val query = searchQuery.trim()
        if (query.length < 3) {
            searchResults = emptyList()
            isSearching = false
            return@LaunchedEffect
        }

        delay(500)

        isSearching = true
        val results = withContext(Dispatchers.IO) {
            performGeocoderSearch(context, query)
        }
        searchResults = results
        isSearching = false
    }

    // Fungsi memusatkan kamera ke lokasi GPS aktual pengguna
    fun centerToUserLocation() {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            return
        }

        isLocatingUser = true
        gpsErrorMessage = null

        try {
            val cancellationTokenSource = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).addOnSuccessListener { location ->
                isLocatingUser = false
                if (location != null) {
                    val userLatLng = LatLng(location.latitude, location.longitude)
                    selectedLat = location.latitude
                    selectedLng = location.longitude

                    mapLibreMapState?.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(userLatLng, 17.0)
                    )

                    coroutineScope.launch(Dispatchers.IO) {
                        val name = reverseGeocodeLocation(context, location.latitude, location.longitude)
                        withContext(Dispatchers.Main) {
                            locationNameInput = name
                        }
                    }
                } else {
                    fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            val userLatLng = LatLng(lastLoc.latitude, lastLoc.longitude)
                            selectedLat = lastLoc.latitude
                            selectedLng = lastLoc.longitude

                            mapLibreMapState?.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(userLatLng, 17.0)
                            )

                            coroutineScope.launch(Dispatchers.IO) {
                                val name = reverseGeocodeLocation(context, lastLoc.latitude, lastLoc.longitude)
                                withContext(Dispatchers.Main) {
                                    locationNameInput = name
                                }
                            }
                        } else {
                            gpsErrorMessage = "Gagal mengambil lokasi GPS. Pastikan layanan lokasi aktif."
                        }
                    }.addOnFailureListener {
                        gpsErrorMessage = "Gagal mengambil lokasi GPS terkini."
                    }
                }
            }.addOnFailureListener {
                isLocatingUser = false
                gpsErrorMessage = "Gagal mendapatkan lokasi GPS. Pastikan jaringan & GPS aktif."
            }
        } catch (_: SecurityException) {
            isLocatingUser = false
            gpsErrorMessage = "Izin lokasi tidak diberikan."
        }
    }

    // Permission Launcher untuk GPS
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineGranted || coarseGranted) {
            centerToUserLocation()
        } else {
            showPermissionDeniedDialog = true
        }
    }

    fun requestGpsPermission() {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            centerToUserLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Lifecycle MapView Observer
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    // Dialog Izin GPS Ditolak
    if (showPermissionDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDeniedDialog = false },
            title = {
                Text(
                    text = "Izin Lokasi Diperlukan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Ink
                )
            },
            text = {
                Text(
                    text = "Aplikasi memerlukan izin lokasi untuk mendeteksi posisi Anda saat ini secara otomatis. Anda dapat memberikan izin melalui Pengaturan aplikasi.",
                    fontSize = 13.sp,
                    color = Gray
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDeniedDialog = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                ) {
                    Text("Buka Pengaturan", color = Primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDeniedDialog = false }) {
                    Text("Batal", color = Gray)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {

        // Header TopBar
        AppTopBar(
            title = "Pilih Lokasi",
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            // AndroidView MapView
            AndroidView(
                factory = {
                    mapView.apply {
                        getMapAsync { mapLibreMap ->
                            mapLibreMapState = mapLibreMap

                            // Atur posisi awal kamera langsung ke Kampus 1 PNM Madiun
                            mapLibreMap.cameraPosition = CameraPosition.Builder()
                                .target(LatLng(initialLat, initialLng))
                                .zoom(16.5)
                                .build()

                            // Muat Style OpenFreeMap Liberty
                            mapLibreMap.setStyle(MAP_STYLE_URL) { style ->
                                if (style.isFullyLoaded) {
                                    isMapStyleLoaded = true
                                    mapLoadError = null
                                } else {
                                    mapLoadError = "Gagal memuat peta OpenFreeMap."
                                }
                            }

                            // Listener saat kamera berhenti menggeser
                            mapLibreMap.addOnCameraIdleListener {
                                val center = mapLibreMap.cameraPosition?.target
                                if (center != null) {
                                    selectedLat = center.latitude
                                    selectedLng = center.longitude

                                    coroutineScope.launch(Dispatchers.IO) {
                                        val name = reverseGeocodeLocation(context, selectedLat, selectedLng)
                                        withContext(Dispatchers.Main) {
                                            if (locationNameInput.isBlank() || locationNameInput.startsWith("Lokasi Terpilih")) {
                                                locationNameInput = name
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Pin Marker di tengah peta (Fixed Center Marker)
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = "Titik Lokasi Terpilih",
                tint = Primary,
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.Center)
                    .offset(y = (-24).dp)
            )

            // Search Bar Overlay di Atas Peta
            Card(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Cari lokasi",
                        tint = Primary,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    BasicTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            showSuggestions = true
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Cari gedung, ruangan, atau lokasi...",
                                        fontSize = 13.sp,
                                        color = Placeholder
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    if (isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Primary
                        )
                    } else if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                searchResults = emptyList()
                                showSuggestions = false
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Hapus pencarian",
                                tint = Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Dropdown Hasil Pencarian Lokasi
            if (showSuggestions && (searchResults.isNotEmpty() || (searchQuery.length >= 3 && !isSearching))) {
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 72.dp, start = 16.dp, end = 16.dp)
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    if (searchResults.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Lokasi tidak ditemukan.",
                                fontSize = 13.sp,
                                color = Gray
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(searchResults) { result ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showSuggestions = false
                                            searchQuery = result.name
                                            selectedLat = result.lat
                                            selectedLng = result.lng
                                            locationNameInput = result.name

                                            val targetLatLng = LatLng(result.lat, result.lng)
                                            mapLibreMapState?.animateCamera(
                                                CameraUpdateFactory.newLatLngZoom(targetLatLng, 17.0)
                                            )
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = result.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Ink
                                    )
                                    Text(
                                        text = result.addressName,
                                        fontSize = 11.sp,
                                        color = Gray,
                                        maxLines = 1
                                    )
                                }
                                HorizontalDivider(color = Line.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }

            // Pesan Error Map / GPS
            val currentMessage = mapLoadError ?: gpsErrorMessage
            if (currentMessage != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 74.dp, start = 16.dp, end = 16.dp)
                        .fillMaxWidth(),
                    color = SoftRed,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentMessage,
                            color = StatusRejected,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                mapLoadError = null
                                gpsErrorMessage = null
                            },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Tutup",
                                tint = StatusRejected
                            )
                        }
                    }
                }
            }

            // Container Bawah: FloatingActionButton "Lokasi Saya" + Panel Informasi Lokasi
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {

                // Tombol Floating "Lokasi Saya" (FAB GPS) - Posisi di sisi kanan tepat di atas panel informasi
                FloatingActionButton(
                    onClick = { requestGpsPermission() },
                    modifier = Modifier
                        .padding(end = 16.dp, bottom = 12.dp),
                    containerColor = White,
                    contentColor = Primary,
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
                ) {
                    if (isLocatingUser) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Primary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.MyLocation,
                            contentDescription = "Lokasi Saya"
                        )
                    }
                }

                // Panel Informasi Lokasi Terpilih di Bagian Bawah
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                    color = White,
                    shadowElevation = 10.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Lokasi Terpilih",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Ink
                        )

                        // Input / Edit Nama Lokasi
                        AppTextField(
                            label = "Nama Gedung / Ruangan",
                            value = locationNameInput,
                            onChange = { locationNameInput = it },
                            placeholder = "Contoh: Gedung Rektorat Lt. 2"
                        )

                        // Koordinat
                        Text(
                            text = "Koordinat: ${String.format(Locale.US, "%.6f", selectedLat)}, ${String.format(Locale.US, "%.6f", selectedLng)}",
                            fontSize = 12.sp,
                            color = Gray
                        )

                        Spacer(Modifier.height(4.dp))

                        // Tombol Konfirmasi Lokasi
                        PrimaryButton(
                            text = "Gunakan Lokasi Ini",
                            onClick = {
                                val finalName = if (locationNameInput.isNotBlank()) {
                                    locationNameInput.trim()
                                } else {
                                    "Lokasi Terpilih (${String.format(Locale.US, "%.5f", selectedLat)}, ${String.format(Locale.US, "%.5f", selectedLng)})"
                                }
                                onLocationConfirmed(finalName, selectedLat, selectedLng)
                            }
                        )
                    }
                }
            }
        }
    }
}

// Helper Geocoder Search (Pencarian Lokasi)
private suspend fun performGeocoderSearch(
    context: Context,
    query: String
): List<SearchResultItem> = withContext(Dispatchers.IO) {
    val results = mutableListOf<SearchResultItem>()
    try {
        val geocoder = Geocoder(context, Locale("id", "ID"))

        // Prioritaskan hasil di Kota Madiun jika tidak ada kata Madiun
        val searchQueryWithMadiun = if (query.contains("Madiun", ignoreCase = true)) {
            query
        } else {
            "$query, Madiun"
        }

        // Bounding box Madiun
        val lowerLeftLat = -7.75
        val lowerLeftLng = 111.40
        val upperRightLat = -7.50
        val upperRightLng = 111.65

        val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val latch = CountDownLatch(1)
            var fetchedAddresses = emptyList<Address>()
            geocoder.getFromLocationName(
                searchQueryWithMadiun,
                5,
                lowerLeftLat,
                lowerLeftLng,
                upperRightLat,
                upperRightLng,
                object : Geocoder.GeocodeListener {
                    override fun onGeocode(list: MutableList<Address>) {
                        fetchedAddresses = list
                        latch.countDown()
                    }
                    override fun onError(errorMessage: String?) {
                        latch.countDown()
                    }
                }
            )
            latch.await(3, TimeUnit.SECONDS)
            fetchedAddresses
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocationName(
                searchQueryWithMadiun,
                5,
                lowerLeftLat,
                lowerLeftLng,
                upperRightLat,
                upperRightLng
            ) ?: emptyList()
        }

        addresses.forEach { address ->
            val lat = address.latitude
            val lng = address.longitude
            val displayName = formatAddress(address, lat, lng)
            val fullAddress = address.getAddressLine(0) ?: displayName
            results.add(
                SearchResultItem(
                    name = displayName,
                    addressName = fullAddress,
                    lat = lat,
                    lng = lng
                )
            )
        }
    } catch (_: Exception) {}

    return@withContext results
}

// Helper Reverse Geocoding
private suspend fun reverseGeocodeLocation(
    context: Context,
    lat: Double,
    lng: Double
): String = withContext(Dispatchers.IO) {
    try {
        val geocoder = Geocoder(context, Locale("id", "ID"))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            var resultName = ""
            val latch = CountDownLatch(1)
            geocoder.getFromLocation(lat, lng, 1, object : Geocoder.GeocodeListener {
                override fun onGeocode(addresses: MutableList<Address>) {
                    val address = addresses.firstOrNull()
                    resultName = formatAddress(address, lat, lng)
                    latch.countDown()
                }
                override fun onError(errorMessage: String?) {
                    resultName = formatFallbackName(lat, lng)
                    latch.countDown()
                }
            })
            latch.await(3, TimeUnit.SECONDS)
            if (resultName.isNotBlank()) resultName else formatFallbackName(lat, lng)
        } else {
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            formatAddress(addresses?.firstOrNull(), lat, lng)
        }
    } catch (_: Exception) {
        formatFallbackName(lat, lng)
    }
}

private fun formatAddress(address: Address?, lat: Double, lng: Double): String {
    if (address == null) return formatFallbackName(lat, lng)

    val feature = address.featureName
    val thoroughfare = address.thoroughfare
    val subLocality = address.subLocality ?: address.locality

    val parts = mutableListOf<String>()
    if (!feature.isNullOrBlank() && feature != thoroughfare) {
        parts.add(feature)
    }
    if (!thoroughfare.isNullOrBlank()) {
        parts.add(thoroughfare)
    }
    if (!subLocality.isNullOrBlank()) {
        parts.add(subLocality)
    }

    return if (parts.isNotEmpty()) {
        parts.joinToString(", ")
    } else {
        address.getAddressLine(0) ?: formatFallbackName(lat, lng)
    }
}

private fun formatFallbackName(lat: Double, lng: Double): String {
    return "Lokasi Terpilih (${String.format(Locale.US, "%.5f", lat)}, ${String.format(Locale.US, "%.5f", lng)})"
}
