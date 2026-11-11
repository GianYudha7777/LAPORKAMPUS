package com.example.laporkampus.data.repository

import android.util.Log
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.data.model.ReportStatusHistory
import com.example.laporkampus.data.model.ReportsSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreReportRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ReportRepository {

    private val reportsCollection = firestore.collection("reports")

    override fun observeAllReports(): Flow<ReportsSnapshot> = callbackFlow {
        val listenerRegistration = reportsCollection
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.d("LaporKampusDiag", "FirestoreReportRepository observeAllReports: error = ${error.message}", error)
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val isFromCache = snapshot.metadata.isFromCache
                    val reports = snapshot.documents.mapNotNull { doc ->
                        mapDocumentToReport(doc.id, doc.data)
                    }
                    Log.d("LaporKampusDiag", "FirestoreReportRepository observeAllReports: count = ${reports.size}, isFromCache = $isFromCache")
                    trySend(ReportsSnapshot(reports = reports, isFromCache = isFromCache))
                }
            }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    override fun observeMyReports(pelaporId: String): Flow<ReportsSnapshot> = callbackFlow {
        Log.d("LaporKampusDiag", "FirestoreReportRepository observeMyReports: query untuk UID '$pelaporId'")

        val listenerRegistration = reportsCollection
            .whereEqualTo("pelaporId", pelaporId)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.d("LaporKampusDiag", "FirestoreReportRepository observeMyReports: error = ${error.message}", error)
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val isFromCache = snapshot.metadata.isFromCache
                    val reports = snapshot.documents.mapNotNull { doc ->
                        mapDocumentToReport(doc.id, doc.data)
                    }.sortedByDescending { it.createdAtMillis }

                    Log.d("LaporKampusDiag", "FirestoreReportRepository observeMyReports: count = ${reports.size}, isFromCache = $isFromCache")
                    trySend(ReportsSnapshot(reports = reports, isFromCache = isFromCache))
                }
            }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    override fun observeReportById(reportId: String): Flow<Report?> = callbackFlow {
        if (reportId.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val documentRef = reportsCollection.document(reportId)
        val listenerRegistration = documentRef.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) {
                Log.d("LaporKampusDiag", "FirestoreReportRepository observeReportById: error = ${error.message}", error)
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val report = mapDocumentToReport(snapshot.id, snapshot.data)
                trySend(report)
            } else {
                trySend(null)
            }
        }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    override fun observeReportHistory(reportId: String): Flow<List<ReportStatusHistory>> = callbackFlow {
        if (reportId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val riwayatCollection = reportsCollection.document(reportId).collection("riwayat")
        val listenerRegistration = riwayatCollection
            .orderBy("createdAtMillis", Query.Direction.ASCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.d("LaporKampusDiag", "FirestoreReportRepository observeReportHistory: error = ${error.message}", error)
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val historyList = snapshot.documents.mapNotNull { doc ->
                        mapDocumentToReportStatusHistory(doc.id, reportId, doc.data)
                    }.sortedBy { it.createdAtMillis }

                    Log.d("LaporKampusDiag", "FirestoreReportRepository observeReportHistory for reportId '$reportId': count = ${historyList.size}")
                    trySend(historyList)
                }
            }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    override suspend fun createReport(report: Report): Result<String> {
        return runCatching {
            if (report.pelaporId.isBlank()) {
                throw IllegalStateException("Pelapor ID tidak boleh kosong. Pengguna belum terautentikasi.")
            }

            if (report.pelaporNama.isBlank()) {
                throw IllegalStateException("Nama pelapor tidak ditemukan.")
            }

            // Gunakan document ID baru di Firestore
            val newDocRef = reportsCollection.document()
            val reportId = newDocRef.id

            val cleanBase64 = report.fotoBase64?.takeIf { it.isNotBlank() }
            val cleanThumbBase64 = report.fotoThumbBase64?.takeIf { it.isNotBlank() }

            val finalReportMap = mapOf(
                "id" to reportId,
                "judul" to report.judul,
                "deskripsi" to report.deskripsi,
                "kategori" to report.kategori,
                "namaLokasi" to report.namaLokasi,
                "lat" to report.lat,
                "lng" to report.lng,
                "fotoUrl" to null,
                "fotoThumbUrl" to null,
                "fotoBase64" to cleanBase64,
                "fotoThumbBase64" to cleanThumbBase64,
                "status" to report.status.firestoreValue,
                "pelaporId" to report.pelaporId,
                "pelaporNama" to report.pelaporNama,
                "createdAtMillis" to report.createdAtMillis,
                "updatedAtMillis" to report.updatedAtMillis,
                "catatanAdminTerakhir" to report.catatanAdminTerakhir,
                "jumlahDukungan" to report.jumlahDukungan
            )

            newDocRef.set(finalReportMap).await()

            reportId
        }
    }

    override suspend fun updateReportStatus(
        reportId: String,
        statusBaru: ReportStatus,
        catatan: String?,
        adminId: String,
        adminNama: String
    ): Result<Unit> {
        return runCatching {
            if (reportId.isBlank()) {
                throw IllegalArgumentException("Report ID tidak boleh kosong.")
            }
            if (adminId.isBlank()) {
                throw IllegalArgumentException("Admin ID tidak boleh kosong.")
            }
            if (adminNama.isBlank()) {
                throw IllegalArgumentException("Nama admin tidak boleh kosong.")
            }

            val cleanCatatan = catatan?.trim()?.takeIf { it.isNotBlank() }
            val nowMillis = System.currentTimeMillis()

            firestore.runTransaction { transaction ->
                val reportDocRef = reportsCollection.document(reportId)
                val snapshot = transaction.get(reportDocRef)

                if (!snapshot.exists()) {
                    throw IllegalStateException("Laporan dengan ID '$reportId' tidak ditemukan.")
                }

                val statusLamaStr = snapshot.getString("status")
                val statusLama = ReportStatus.fromValueOrNull(statusLamaStr)
                    ?: throw IllegalStateException("Status laporan saat ini tidak valid di database: '$statusLamaStr'")

                if (statusBaru == statusLama) {
                    throw IllegalStateException("Status baru ($statusBaru) tidak boleh sama dengan status saat ini ($statusLama).")
                }

                if (!isValidStatusTransition(statusLama, statusBaru)) {
                    throw IllegalStateException("Transisi status dari '${statusLama.label}' ke '${statusBaru.label}' tidak diizinkan.")
                }

                val historyDocRef = reportDocRef.collection("riwayat").document()

                val reportUpdates = mapOf<String, Any?>(
                    "status" to statusBaru.firestoreValue,
                    "catatanAdminTerakhir" to cleanCatatan,
                    "updatedAtMillis" to nowMillis
                )

                val historyData = mapOf<String, Any?>(
                    "statusLama" to statusLama.firestoreValue,
                    "statusBaru" to statusBaru.firestoreValue,
                    "catatan" to cleanCatatan,
                    "createdBy" to adminId,
                    "createdByName" to adminNama,
                    "createdAtMillis" to nowMillis
                )

                transaction.update(reportDocRef, reportUpdates)
                transaction.set(historyDocRef, historyData)
            }.await()

            Unit
        }.onFailure { exception ->
            if (exception is CancellationException) throw exception
            Log.e("LaporKampusDiag", "FirestoreReportRepository updateReportStatus: error = ${exception.message}", exception)
        }
    }

    private fun isValidStatusTransition(
        statusLama: ReportStatus,
        statusBaru: ReportStatus
    ): Boolean {
        return when (statusLama) {
            ReportStatus.MENUNGGU -> statusBaru == ReportStatus.DIPROSES || statusBaru == ReportStatus.DITOLAK
            ReportStatus.DIPROSES -> statusBaru == ReportStatus.SELESAI || statusBaru == ReportStatus.DITOLAK
            ReportStatus.SELESAI -> false
            ReportStatus.DITOLAK -> false
        }
    }

    private fun mapDocumentToReport(docId: String, data: Map<String, Any>?): Report? {
        if (data == null) return null

        val statusStr = data["status"] as? String
        val status = ReportStatus.fromValue(statusStr)

        return Report(
            id = docId,
            judul = data["judul"] as? String ?: "",
            deskripsi = data["deskripsi"] as? String ?: "",
            kategori = data["kategori"] as? String ?: "Lainnya",
            fotoUrl = data["fotoUrl"] as? String,
            fotoThumbUrl = data["fotoThumbUrl"] as? String,
            fotoBase64 = data["fotoBase64"] as? String,
            fotoThumbBase64 = data["fotoThumbBase64"] as? String,
            lat = (data["lat"] as? Number)?.toDouble(),
            lng = (data["lng"] as? Number)?.toDouble(),
            namaLokasi = data["namaLokasi"] as? String ?: "",
            status = status,
            pelaporId = data["pelaporId"] as? String ?: "",
            pelaporNama = data["pelaporNama"] as? String ?: "",
            createdAtMillis = (data["createdAtMillis"] as? Number)?.toLong() ?: System.currentTimeMillis(),
            updatedAtMillis = (data["updatedAtMillis"] as? Number)?.toLong() ?: System.currentTimeMillis(),
            catatanAdminTerakhir = data["catatanAdminTerakhir"] as? String,
            jumlahDukungan = (data["jumlahDukungan"] as? Number)?.toInt() ?: 0
        )
    }

    private fun mapDocumentToReportStatusHistory(
        docId: String,
        reportId: String,
        data: Map<String, Any>?
    ): ReportStatusHistory? {
        if (data == null) return null

        val statusLamaStr = data["statusLama"] as? String
        val statusBaruStr = data["statusBaru"] as? String

        val statusLama = ReportStatus.fromValueOrNull(statusLamaStr)
        val statusBaru = ReportStatus.fromValueOrNull(statusBaruStr)

        if (statusLama == null || statusBaru == null) {
            Log.d(
                "LaporKampusDiag",
                "FirestoreReportRepository: Document '$docId' memiliki status tidak valid (statusLama: $statusLamaStr, statusBaru: $statusBaruStr)"
            )
        }

        val rawCreatedAt = (data["createdAtMillis"] as? Number)?.toLong() ?: 0L

        return ReportStatusHistory(
            id = docId,
            reportId = reportId,
            statusLama = statusLama ?: ReportStatus.MENUNGGU,
            statusBaru = statusBaru ?: ReportStatus.MENUNGGU,
            catatan = data["catatan"] as? String,
            createdBy = data["createdBy"] as? String ?: "",
            createdByName = data["createdByName"] as? String ?: "",
            createdAtMillis = rawCreatedAt
        )
    }
}
