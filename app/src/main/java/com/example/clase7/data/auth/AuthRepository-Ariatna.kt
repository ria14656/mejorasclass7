
package com.example.clase7.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    suspend fun registerIfAllowed(email: String, pass: String) {
        val exists = db.collection("allowed_users")
            .whereEqualTo("email", email.trim().lowercase())
            .limit(1)
            .get()
            .await()
            .isEmpty
            .not()

        if (!exists) throw IllegalStateException("El correo no está autorizado por coordinación.")

        // Si está permitido, crea cuenta en Auth
        auth.createUserWithEmailAndPassword(email, pass).await()

        // Crea perfil en /users/{uid}
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Fallo al obtener UID")
        db.collection("users").document(uid).set(
            mapOf(
                "email" to email.trim().lowercase(),
                // El rol lo puedes setear desde allowed_users o dejar vacío
                "roles" to listOf("catedratico") // o []
            )
        ).await()
    }
}
