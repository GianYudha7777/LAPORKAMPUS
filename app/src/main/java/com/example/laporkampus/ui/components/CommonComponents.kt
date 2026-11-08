package com.example.laporkampus.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.ui.navigation.Routes
import com.example.laporkampus.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ========================================
// TOMBOL UTAMA
// ========================================

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Primary,
            contentColor = White
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = White,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ========================================
// TOMBOL OUTLINED
// ========================================

@Composable
fun OutlinedActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Primary)
    ) {
        Text(
            text = text,
            color = Primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ========================================
// TEXT FIELD
// ========================================

@Composable
fun AppTextField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String = "",
    error: String? = null,
    isPassword: Boolean = false,
    minLines: Int = 1,
    modifier: Modifier = Modifier
) {

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Ink
        )

        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(placeholder)
            },
            singleLine = minLines == 1,
            minLines = minLines,
            shape = RoundedCornerShape(12.dp),
            isError = error != null,
            visualTransformation = if (
                isPassword && !passwordVisible
            ) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = "Tampilkan password"
                        )
                    }
                }
            } else {
                null
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Primary,
                unfocusedBorderColor = Line,
                errorBorderColor = StatusRejected
            )
        )

        if (error != null) {
            Text(
                text = error,
                color = StatusRejected,
                fontSize = 12.sp
            )
        }
    }
}

// ========================================
// HEADER ORANYE
// ========================================

@Composable
fun OrangeHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    bottomStart = 28.dp,
                    bottomEnd = 28.dp
                )
            )
            .background(Primary)
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 24.dp,
                bottom = 28.dp
            )
    ) {

        Text(
            text = title,
            color = White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = subtitle,
            color = White.copy(alpha = 0.9f),
            fontSize = 13.sp
        )
    }
}

// ========================================
// TOP BAR
// ========================================

@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = White,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .height(58.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Outlined.ArrowBack,
                        contentDescription = "Kembali"
                    )
                }

                Spacer(Modifier.width(6.dp))
            }

            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        }
    }
}

// ========================================
// STATUS CHIP
// ========================================

@Composable
fun StatusChip(status: ReportStatus) {

    val backgroundColor = when (status) {
        ReportStatus.MENUNGGU -> StatusWaiting
        ReportStatus.DIPROSES -> StatusProcessing
        ReportStatus.SELESAI -> StatusDone
        ReportStatus.DITOLAK -> StatusRejected
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = status.label,
            color = White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 5.dp
            )
        )
    }
}

// ========================================
// FILTER CHIPS
// ========================================

@Composable
fun FilterChips(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(
            horizontal = 16.dp
        )
    ) {

        items(options.size) { index ->

            val option = options[index]

            FilterChip(
                selected = selected == option,
                onClick = {
                    onSelect(option)
                },
                label = {
                    Text(option)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Primary,
                    selectedLabelColor = White
                )
            )
        }
    }
}

// ========================================
// KARTU LAPORAN
// ========================================

@Composable
fun ReportCard(
    report: Report,
    onClick: () -> Unit,
    showAdminNote: Boolean = false
) {

    val photoBitmap = remember(report.fotoThumbBase64, report.fotoBase64) {
        decodeBase64Image(report.fotoThumbBase64 ?: report.fotoBase64)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = White
        ),
        border = BorderStroke(
            width = 1.dp,
            color = Line
        )
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Foto laporan.
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceLight),
                contentAlignment = Alignment.Center
            ) {

                val imageUrl = report.fotoThumbUrl ?: report.fotoUrl

                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Foto laporan",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap.asImageBitmap(),
                        contentDescription = "Foto laporan",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = Placeholder,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {

                Text(
                    text = report.judul,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Ink
                )

                Text(
                    text = "${report.kategori} • ${report.namaLokasi}",
                    fontSize = 11.sp,
                    color = Gray,
                    maxLines = 2
                )

                StatusChip(report.status)

                if (
                    showAdminNote &&
                    !report.catatanAdminTerakhir.isNullOrBlank()
                ) {
                    Text(
                        text = "Catatan: ${report.catatanAdminTerakhir}",
                        fontSize = 11.sp,
                        color = Gray
                    )
                }

                Text(
                    text = formatRelativeTime(
                        report.createdAtMillis
                    ),
                    fontSize = 10.sp,
                    color = Placeholder
                )
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Placeholder,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}

// ========================================
// BOTTOM NAVIGATION
// ========================================

@Composable
fun AppBottomBar(
    selectedRoute: String,
    onNavigate: (String) -> Unit,
    isAdmin: Boolean = false
) {

    val items = if (isAdmin) {
        listOf(
            Triple(
                "Dashboard",
                Routes.ADMIN_DASHBOARD,
                Icons.Outlined.Dashboard
            ),
            Triple(
                "Semua Laporan",
                Routes.ADMIN_REPORTS,
                Icons.Outlined.Assignment
            ),
            Triple(
                "Profil",
                Routes.PROFILE,
                Icons.Outlined.Person
            )
        )
    } else {
        listOf(
            Triple(
                "Beranda",
                Routes.HOME,
                Icons.Outlined.Home
            ),
            Triple(
                "Riwayat",
                Routes.HISTORY,
                Icons.Outlined.Assignment
            ),
            Triple(
                "Profil",
                Routes.PROFILE,
                Icons.Outlined.Person
            )
        )
    }

    NavigationBar(
        containerColor = White
    ) {

        items.forEach { item ->

            NavigationBarItem(
                selected = selectedRoute == item.second,
                onClick = {
                    onNavigate(item.second)
                },
                icon = {
                    Icon(
                        imageVector = item.third,
                        contentDescription = item.first
                    )
                },
                label = {
                    Text(
                        text = item.first,
                        fontSize = 10.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Primary,
                    selectedTextColor = Primary,
                    indicatorColor = PrimaryTint
                )
            )
        }
    }
}

// ========================================
// LOADING, EMPTY, DAN ERROR
// ========================================

@Composable
fun LoadingView(
    message: String = "Memuat data..."
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        CircularProgressIndicator(
            color = Primary
        )

        Text(
            text = message,
            color = Gray,
            fontSize = 13.sp
        )
    }
}

@Composable
fun EmptyView(
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = Icons.Outlined.Inbox,
            contentDescription = null,
            tint = Placeholder,
            modifier = Modifier.size(48.dp)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = message,
            color = Gray,
            fontSize = 13.sp
        )
    }
}

@Composable
fun ErrorView(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = StatusRejected,
            modifier = Modifier.size(42.dp)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = message,
            color = Ink
        )

        Spacer(Modifier.height(12.dp))

        OutlinedActionButton(
            text = "Coba Lagi",
            onClick = onRetry,
            modifier = Modifier.width(160.dp)
        )
    }
}

// ========================================
// UTILITAS GAMBAR BASE64
// ========================================

private fun decodeBase64Image(
    value: String?
): android.graphics.Bitmap? {

    if (value.isNullOrBlank()) return null

    return try {
        val cleanValue = value.substringAfter(
            "base64,",
            value
        )

        val bytes = Base64.decode(
            cleanValue,
            Base64.DEFAULT
        )

        BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size
        )
    } catch (_: Exception) {
        null
    }
}

// ========================================
// FORMAT WAKTU
// ========================================

private fun formatRelativeTime(
    timestamp: Long
): String {

    val difference = System.currentTimeMillis() - timestamp

    val minutes = difference / 60_000
    val hours = difference / 3_600_000
    val days = difference / 86_400_000

    return when {
        minutes < 1 -> "Baru saja"
        minutes < 60 -> "$minutes menit lalu"
        hours < 24 -> "$hours jam lalu"
        days < 7 -> "$days hari lalu"
        else -> SimpleDateFormat(
            "dd MMM yyyy",
            Locale("id", "ID")
        ).format(Date(timestamp))
    }
}