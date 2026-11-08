package com.example.laporkampus.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

data class CompressedImageResult(
    val mainFile: File,
    val thumbFile: File
)

object ReportImageCompressor {

    private const val MAX_MAIN_DIMENSION = 1280
    private const val MAX_THUMB_DIMENSION = 320

    private const val MAX_MAIN_BYTES = 450 * 1024  // 450 KiB
    private const val MAX_THUMB_BYTES = 60 * 1024   // 60 KiB

    private const val INITIAL_QUALITY = 75

    suspend fun compressImage(
        context: Context,
        imageUri: Uri
    ): Result<CompressedImageResult> = withContext(Dispatchers.IO) {
        runCatching {
            // 1. Baca orientasi EXIF dari InputStream
            val orientation = getExifOrientation(context, imageUri)

            // 2. Baca dimensi gambar asli tanpa memuat seluruh Bitmap ke memory
            val (originalWidth, originalHeight) = getImageDimensions(context, imageUri)
            if (originalWidth <= 0 || originalHeight <= 0) {
                throw IllegalArgumentException("Tidak dapat membaca dimensi gambar.")
            }

            // 3. Direktori cache hasil kompresi
            val outputDir = File(context.cacheDir, "report_images").apply {
                if (!exists()) mkdirs()
            }

            val uniqueId = UUID.randomUUID().toString().take(8)
            val mainFile = File(outputDir, "report_main_$uniqueId.jpg")
            val thumbFile = File(outputDir, "report_thumb_$uniqueId.jpg")

            // 4. Kompresi Foto Utama (Max 1280px, Max 450 KiB)
            compressTargetToFile(
                context = context,
                imageUri = imageUri,
                originalWidth = originalWidth,
                originalHeight = originalHeight,
                maxDimension = MAX_MAIN_DIMENSION,
                maxBytes = MAX_MAIN_BYTES,
                orientation = orientation,
                outputFile = mainFile,
                tag = "Foto Utama"
            )

            // 5. Kompresi Thumbnail (Max 320px, Max 60 KiB)
            compressTargetToFile(
                context = context,
                imageUri = imageUri,
                originalWidth = originalWidth,
                originalHeight = originalHeight,
                maxDimension = MAX_THUMB_DIMENSION,
                maxBytes = MAX_THUMB_BYTES,
                orientation = orientation,
                outputFile = thumbFile,
                tag = "Thumbnail"
            )

            CompressedImageResult(
                mainFile = mainFile,
                thumbFile = thumbFile
            )
        }
    }

    private fun compressTargetToFile(
        context: Context,
        imageUri: Uri,
        originalWidth: Int,
        originalHeight: Int,
        maxDimension: Int,
        maxBytes: Int,
        orientation: Int,
        outputFile: File,
        tag: String
    ) {
        var currentMaxDim = maxDimension
        var currentQuality = INITIAL_QUALITY

        var success = false

        for (attempt in 0..4) {
            val bitmap = decodeAndScaleBitmap(
                context = context,
                imageUri = imageUri,
                originalWidth = originalWidth,
                originalHeight = originalHeight,
                maxDimension = currentMaxDim,
                orientation = orientation
            ) ?: throw IllegalStateException("Gagal memuat $tag.")

            var quality = currentQuality
            var bytes = compressBitmapToBytes(bitmap, quality)

            // Stepwise penyesuaian kualitas JPEG
            while (bytes.size > maxBytes && quality > 15) {
                quality -= 15
                bytes = compressBitmapToBytes(bitmap, quality)
            }

            bitmap.recycle()

            if (bytes.size <= maxBytes) {
                FileOutputStream(outputFile).use { fos ->
                    fos.write(bytes)
                    fos.flush()
                }
                success = true
                break
            } else {
                // Jika ukuran masih melampaui batas, kurangi resolusi sebesar 20%
                currentMaxDim = (currentMaxDim * 0.8).toInt()
                currentQuality = (currentQuality - 10).coerceAtLeast(20)
            }
        }

        if (!success || !outputFile.exists() || outputFile.length() > maxBytes) {
            outputFile.delete()
            throw IllegalStateException("Ukuran $tag melebihi batas maksimum (${maxBytes / 1024} KiB).")
        }
    }

    private fun compressBitmapToBytes(bitmap: Bitmap, quality: Int): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        val byteArray = stream.toByteArray()
        try { stream.close() } catch (_: Exception) {}
        return byteArray
    }

    private fun getExifOrientation(context: Context, uri: Uri): Int {
        var inputStream: InputStream? = null
        return try {
            inputStream = context.contentResolver.openInputStream(uri)
            if (inputStream != null) {
                val exif = ExifInterface(inputStream)
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } else {
                ExifInterface.ORIENTATION_NORMAL
            }
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        } finally {
            try {
                inputStream?.close()
            } catch (_: Exception) {}
        }
    }

    private fun getImageDimensions(context: Context, uri: Uri): Pair<Int, Int> {
        var inputStream: InputStream? = null
        return try {
            inputStream = context.contentResolver.openInputStream(uri)
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(inputStream, null, options)
            Pair(options.outWidth, options.outHeight)
        } catch (_: Exception) {
            Pair(-1, -1)
        } finally {
            try {
                inputStream?.close()
            } catch (_: Exception) {}
        }
    }

    private fun decodeAndScaleBitmap(
        context: Context,
        imageUri: Uri,
        originalWidth: Int,
        originalHeight: Int,
        maxDimension: Int,
        orientation: Int
    ): Bitmap? {
        var inputStream: InputStream? = null
        return try {
            val maxOriginal = maxOf(originalWidth, originalHeight)
            var sampleSize = 1
            while (maxOriginal / (sampleSize * 2) >= maxDimension) {
                sampleSize *= 2
            }

            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            inputStream = context.contentResolver.openInputStream(imageUri)
            val decodedBitmap = BitmapFactory.decodeStream(inputStream, null, options)
                ?: return null

            val currentMax = maxOf(decodedBitmap.width, decodedBitmap.height)
            val scale = if (currentMax > maxDimension) {
                maxDimension.toFloat() / currentMax.toFloat()
            } else {
                1.0f
            }

            val matrix = Matrix()
            if (scale != 1.0f) {
                matrix.postScale(scale, scale)
            }

            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }

            val finalBitmap = if (!matrix.isIdentity) {
                val transformed = Bitmap.createBitmap(
                    decodedBitmap,
                    0,
                    0,
                    decodedBitmap.width,
                    decodedBitmap.height,
                    matrix,
                    true
                )
                if (transformed != decodedBitmap) {
                    decodedBitmap.recycle()
                }
                transformed
            } else {
                decodedBitmap
            }

            finalBitmap
        } catch (_: Exception) {
            null
        } finally {
            try {
                inputStream?.close()
            } catch (_: Exception) {}
        }
    }

    fun clearTempCache(context: Context) {
        try {
            val outputDir = File(context.cacheDir, "report_images")
            if (outputDir.exists()) {
                outputDir.listFiles()?.forEach { file ->
                    file.delete()
                }
            }
        } catch (_: Exception) {}
    }
}
