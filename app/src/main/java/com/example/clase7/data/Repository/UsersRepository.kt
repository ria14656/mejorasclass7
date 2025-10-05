// data/UsersRepository.kt
package com.example.clase7.data.Repository

import com.example.clase7.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.tasks.await

private const val USERS_COLLECTION = "users"

class UsersRepository(
    private val db: FirebaseFirestore
) {
    // ---------- LECTURA ----------
    suspend fun getUsers(): List<User> {
        val snapshot = db.collection(USERS_COLLECTION)
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            val base = doc.toObject<User>()
            // Aseguramos id y campos manuales por si el documento no los mapea
            base?.copy(
                id = doc.id,
                email = (doc.get("email") as? String) ?: base.email,
                roles = when (val r = doc.get("roles")) {
                    is List<*> -> r.filterIsInstance<String>()
                    is String -> r.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    else -> base.roles
                }
            )
        }
    }

    suspend fun saveUser(user: User): String {
        val authUid = FirebaseAuth.getInstance().currentUser?.uid
        val docId = when {
            user.id.isNotBlank() -> user.id
            !authUid.isNullOrBlank() -> authUid
            else -> db.collection(USERS_COLLECTION).document().id
        }

        val data = mapOf(
            "email" to user.email.trim(),
            "roles" to user.roles.map { it.trim() }.filter { it.isNotEmpty() } // List<String>
        )

        db.collection(USERS_COLLECTION)
            .document(docId)
            .set(data)               // upsert (crea o reemplaza)
            .await()

        return docId
    }
}
