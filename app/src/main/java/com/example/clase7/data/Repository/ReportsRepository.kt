// data/repository/ReportsRepository.kt
package com.example.clase7.data.repository

import android.net.Uri
import com.example.clase7.models.Report
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class ReportsRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    suspend fun createReport(
        base: Report,
        attachments: List<Uri>
    ): String {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("No autenticado")
        val reportId = db.collection("reports").document().id

        // 1) Subir adjuntos
        val urls = attachments.mapIndexed { idx, uri ->
            val ref = storage.getReference("reports/$uid/$reportId/file_$idx")
            ref.putFile(uri).await()
            ref.downloadUrl.await().toString()
        }

        // 2) Guardar metadata
        val data = base.copy(
            id = reportId,
            uid = uid,
            archivos = urls
        )

        db.collection("reports").document(reportId)
            .set(
                mapOf(
                    "id" to data.id,
                    "uid" to data.uid,
                    "curso" to data.curso,
                    "anio" to data.anio,
                    "semestre" to data.semestre,
                    "fechaMillis" to data.fechaMillis,
                    "comentarios" to data.comentarios,
                    "archivos" to data.archivos
                )
            ).await()

        return reportId
    }
}
