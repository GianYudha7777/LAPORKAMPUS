package com.example.laporkampus.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class CompressedImageResult(
    val mainImageBytes: ByteArray,
    val thumbnailBytes: ByteArray,
    val previewBitmap: Bitmap
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CompressedImageResult

        if (!mainImageBytes.contentEquals(other.mainImageBytes)) return false
        if (!thumbnailBytes.contentEquals(other.thumbnailBytes)) return false
        if (previewBitmap != other.previewBitmap) return false

        return true
    }

    override fun hashCode(): Int {
        var result = mainImageBytes.contentHashCode()
        result = 31 * result + thumbnailBytes.contentHashCode()
        result = 31 * result + previewBitmap.hashCode()
        return result
    }
}

object ReportImageCompressor {

    private const val TAG = "ReportImageCompressor"

    const val MAX_MAIN_DIMENSION = 1280
    const val MAX_THUMB_DIMENSION = 320
    const val INITIAL_JPEG_QUALITY = 70

    suspend fun compressFromUri(
        context: Context,
        uri: Uri
    ): Result<CompressedImageResult> = withContext(Dispatchers.IO) {
        runCatching {
            logUriMetadata(context, uri)

            // 1. Dapatkan orientasi EXIF pada stream/descriptor tersendiri
            val rotationDegrees = getExifRotation(context, uri)

            // 2. Baca dimensi gambar (bounds) pada stream/descriptor baru
            val bounds = decodeBounds(context, uri)
                ?: throw IllegalArgumentException("Tidak dapat membaca format atau dimensi berkas gambar.")

            // 3. Hitung inSampleSize yang sesuai untuk mencegah OOM
            val inSampleSize = calculateInSampleSize(
                bounds.outWidth,
                bounds.outHeight,
                MAX_MAIN_DIMENSION
            )
            Log.d(TAG, "Dimensi asli: ${bounds.outWidth}x${bounds.outHeight}, inSampleSize terhitung: $inSampleSize")

            // 4. Decode bitmap dengan inSampleSize pada stream/descriptor baru
            val decodedBitmap = decodeBitmapSafely(context, uri, inSampleSize)
                ?: throw IllegalArgumentException("Gagal melakukan decoding bitmap dari berkas gambar.")

            // 5. Perbaiki orientasi gambar jika diperlukan
            val orientedBitmap = if (rotationDegrees != 0) {
                rotateBitmap(decodedBitmap, rotationDegrees.toFloat())
            } else {
                decodedBitmap
            }

            // 6. Ubah ukuran foto utama (sisi terpanjang maksimal 1280 px)
            val mainBitmap = resizeBitmap(orientedBitmap, MAX_MAIN_DIMENSION)

            // 7. Kompresi gambar foto utama menjadi JPEG dengan kualitas 70
            val mainBytes = compressToJpegBytes(mainBitmap, INITIAL_JPEG_QUALITY)
            Log.d(TAG, "Foto utama berhasil dikompresi: ${mainBitmap.width}x${mainBitmap.height}, ukuran=${mainBytes.size / 1024} KB")

            // 8. Buat thumbnail (sisi terpanjang maksimal 320 px)
            val thumbBitmap = resizeBitmap(orientedBitmap, MAX_THUMB_DIMENSION)

            // 9. Kompresi gambar thumbnail menjadi JPEG dengan kualitas 70
            val thumbBytes = compressToJpegBytes(thumbBitmap, INITIAL_JPEG_QUALITY)
            Log.d(TAG, "Thumbnail berhasil dikompresi: ${thumbBitmap.width}x${thumbBitmap.height}, ukuran=${thumbBytes.size / 1024} KB")

            CompressedImageResult(
                mainImageBytes = mainBytes,
                thumbnailBytes = thumbBytes,
                previewBitmap = orientedBitmap
            )
        }.onFailure { error ->
            Log.e(TAG, "Kegagalan pada tahap kompresi gambar untuk URI $uri: ${error.message}", error)
        }
    }

    private fun logUriMetadata(context: Context, uri: Uri) {
        val mimeType = context.contentResolver.getType(uri) ?: "unknown"
        var fileSizeString = "unknown"
        try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                val size = pfd.statSize
                if (size > 0) {
                    fileSizeString = "$size bytes (${size / 1024} KB)"
                }
            }
        } catch (_: Exception) {
        }
        Log.i(TAG, "Memproses gambar URI: $uri | MIME: $mimeType | Ukuran: $fileSizeString")
    }

    private fun getExifRotation(context: Context, uri: Uri): Int {
        var rotation = 0
        try {
            // Coba buka via FileDescriptor jika memungkinkan (sangat stabil pada content:// di Android & Samsung)
            val rotationFromFd = try {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    val exif = ExifInterface(pfd.fileDescriptor)
                    exifOrientationToDegrees(
                        exif.getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )
                    )
                }
            } catch (e: Exception) {
                Log.d(TAG, "EXIF via FileDescriptor tidak tersedia: ${e.message}")
                null
            }

            if (rotationFromFd != null) {
                Log.d(TAG, "EXIF orientasi diperoleh via FileDescriptor: $rotationFromFd derajat")
                return rotationFromFd
            }

            // Fallback: buka InputStream baru khusus untuk membaca EXIF
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bufferedStream = BufferedInputStream(stream)
                val exif = ExifInterface(bufferedStream)
                rotation = exifOrientationToDegrees(
                    exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                )
            }
            Log.d(TAG, "EXIF orientasi diperoleh via BufferedInputStream: $rotation derajat")
        } catch (e: Exception) {
            Log.w(TAG, "Gagal membaca EXIF orientasi, menggunakan rotasi 0: ${e.message}")
        }
        return rotation
    }

    private fun exifOrientationToDegrees(exifOrientation: Int): Int {
        return when (exifOrientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
    }

    private fun decodeBounds(context: Context, uri: Uri): BitmapFactory.Options? {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        // Coba via FileDescriptor
        val fdSuccess = try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                BitmapFactory.decodeFileDescriptor(pfd.fileDescriptor, null, options)
                options.outWidth > 0 && options.outHeight > 0
            } ?: false
        } catch (e: Exception) {
            Log.d(TAG, "decodeBounds via FileDescriptor gagal: ${e.message}")
            false
        }

        if (fdSuccess) {
            Log.d(TAG, "decodeBounds berhasil via FileDescriptor: ${options.outWidth}x${options.outHeight}, mime=${options.outMimeType}")
            return options
        }

        // Fallback: Coba via BufferedInputStream
        val streamSuccess = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedInputStream(stream).use { bufferedStream ->
                    BitmapFactory.decodeStream(bufferedStream, null, options)
                    options.outWidth > 0 && options.outHeight > 0
                }
            } ?: false
        } catch (e: Exception) {
            Log.d(TAG, "decodeBounds via BufferedInputStream gagal: ${e.message}")
            false
        }

        if (streamSuccess) {
            Log.d(TAG, "decodeBounds berhasil via BufferedInputStream: ${options.outWidth}x${options.outHeight}, mime=${options.outMimeType}")
            return options
        }

        // Fallback: Coba baca bytes jika stream tidak mendukung seek
        try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null && bytes.isNotEmpty()) {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
                if (options.outWidth > 0 && options.outHeight > 0) {
                    Log.d(TAG, "decodeBounds berhasil via ByteArray: ${options.outWidth}x${options.outHeight}, mime=${options.outMimeType}")
                    return options
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "decodeBounds via ByteArray gagal: ${e.message}", e)
        }

        Log.e(TAG, "decodeBounds gagal membaca dimensi gambar dari URI: $uri (outWidth=${options.outWidth}, outHeight=${options.outHeight})")
        return null
    }

    private fun calculateInSampleSize(
        originalWidth: Int,
        originalHeight: Int,
        maxTargetDimension: Int
    ): Int {
        var inSampleSize = 1
        val maxDim = max(originalWidth, originalHeight)
        while ((maxDim / (inSampleSize * 2)) >= maxTargetDimension) {
            inSampleSize *= 2
        }
        return inSampleSize
    }

    private fun decodeBitmapSafely(
        context: Context,
        uri: Uri,
        inSampleSize: Int
    ): Bitmap? {
        val decodeOptions = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        // 1. Coba decode via FileDescriptor
        try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                val bitmap = BitmapFactory.decodeFileDescriptor(pfd.fileDescriptor, null, decodeOptions)
                if (bitmap != null) {
                    Log.d(TAG, "Bitmap berhasil di-decode via FileDescriptor: ${bitmap.width}x${bitmap.height} (sampleSize=$inSampleSize)")
                    return bitmap
                }
            }
        } catch (e: OutOfMemoryError) {
            Log.w(TAG, "OOM saat decode via FileDescriptor dengan sampleSize $inSampleSize, mencoba sampleSize lebih besar...")
            return decodeBitmapSafely(context, uri, inSampleSize * 2)
        } catch (e: Exception) {
            Log.d(TAG, "Decode via FileDescriptor gagal: ${e.message}")
        }

        // 2. Fallback: decode via BufferedInputStream
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedInputStream(stream).use { bufferedStream ->
                    val bitmap = BitmapFactory.decodeStream(bufferedStream, null, decodeOptions)
                    if (bitmap != null) {
                        Log.d(TAG, "Bitmap berhasil di-decode via BufferedInputStream: ${bitmap.width}x${bitmap.height} (sampleSize=$inSampleSize)")
                        return bitmap
                    }
                }
            }
        } catch (e: OutOfMemoryError) {
            Log.w(TAG, "OOM saat decode via BufferedInputStream dengan sampleSize $inSampleSize, mencoba sampleSize lebih besar...")
            return decodeBitmapSafely(context, uri, inSampleSize * 2)
        } catch (e: Exception) {
            Log.d(TAG, "Decode via BufferedInputStream gagal: ${e.message}")
        }

        // 3. Fallback: decode via ByteArray
        try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null && bytes.isNotEmpty()) {
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
                if (bitmap != null) {
                    Log.d(TAG, "Bitmap berhasil di-decode via ByteArray: ${bitmap.width}x${bitmap.height} (sampleSize=$inSampleSize)")
                    return bitmap
                }
            }
        } catch (e: OutOfMemoryError) {
            Log.w(TAG, "OOM saat decode via ByteArray dengan sampleSize $inSampleSize, mencoba sampleSize lebih besar...")
            return decodeBitmapSafely(context, uri, inSampleSize * 2)
        } catch (e: Exception) {
            Log.e(TAG, "Decode via ByteArray gagal: ${e.message}", e)
        }

        return null
    }

    private fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
    }

    private fun resizeBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val maxSide = max(width, height)

        if (maxSide <= maxDimension) {
            return bitmap
        }

        val scale = maxDimension.toFloat() / maxSide.toFloat()
        val targetWidth = (width * scale).roundToInt()
        val targetHeight = (height * scale).roundToInt()

        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    private fun compressToJpegBytes(bitmap: Bitmap, quality: Int): ByteArray {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        return outputStream.toByteArray()
    }
}
