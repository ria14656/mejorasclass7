// ui/screen/users/UsersFormScreen.kt
package com.example.clase7.ui.screen.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.clase7.ViewModel.UsersViewModel
import com.example.clase7.ViewModel.UsersViewModelFactory
import com.example.clase7.data.Repository.UsersRepository
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun UsersFormScreen(navController: NavController) {

    // VM usando tu Factory y Repository
    val vm: UsersViewModel = viewModel(
        factory = UsersViewModelFactory(
            UsersRepository(FirebaseFirestore.getInstance())
        )
    )
    val ui by vm.uiState   // isLoading / error (según tu VM)

    var stateEmail by remember { mutableStateOf("") }
    var stateRoles by remember { mutableStateOf("") } // texto separado por comas
    var stateMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        OutlinedTextField(
            value = stateEmail,
            onValueChange = { stateEmail = it },
            leadingIcon = { Icon(imageVector = Icons.Filled.Email, contentDescription = "email icon") },
            label = { Text("Email") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = stateRoles,
            onValueChange = { stateRoles = it },
            leadingIcon = { Icon(imageVector = Icons.Filled.Email, contentDescription = "roles icon") },
            label = { Text("Roles (separados por comas, ej: admin,editor)") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            enabled = !ui.isLoading,
            onClick = {
                stateMessage = ""
                if (stateEmail.isBlank()) {
                    stateMessage = "Ingresa un email válido."
                    return@Button
                }
                // Llamada al VM que internamente usa el Repository.saveUser(...)
                vm.saveUser(
                    email = stateEmail,
                    rolesText = stateRoles
                ) { err ->
                    if (err == null) {
                        navController.navigate("users") // ajusta si tu ruta es distinta
                    } else {
                        stateMessage = "Error al guardar: $err"
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC9252B),
                contentColor = Color.White
            )
        ) {
            Text(if (ui.isLoading) "Guardando..." else "Guardar")
        }

        Spacer(modifier = Modifier.height(8.dp))

        IconButton(onClick = { navController.popBackStack() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Volver"
            )
        }

        val errorToShow = if (stateMessage.isNotBlank()) stateMessage else (ui.error ?: "")
        if (errorToShow.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = errorToShow, color = Color.Red)
        }
    }
}
