// ui/users/UserScreen.kt
package com.example.clase7.ui.screen.users

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.clase7.ViewModel.UsersViewModel
import com.example.clase7.ViewModel.UsersViewModelFactory
import com.example.clase7.data.Repository.UsersRepository
import com.example.clase7.models.User
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import androidx.compose.ui.unit.dp
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Users(
    navController: NavController,
    // Si no usas Hilt, crea el VM aquí
    vm: UsersViewModel = run {
        val repo = remember { UsersRepository(Firebase.firestore) }
        val factory = remember { UsersViewModelFactory(repo) }
        viewModel(factory = factory)
    }
) {
    val state by vm.uiState

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Usuarios", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refrescar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("users_form") },
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo usuario")
            }
        }
    ) { innerPadding ->
        Box(
            Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when {
                state.isLoading -> {
                    LoadingState()
                }
                state.error != null -> {
                    ErrorState(
                        message = state.error ?: "Error",
                        onRetry = { vm.refresh() }
                    )
                }
                state.users.isEmpty() -> {
                    EmptyState(onCreate = { navController.navigate("users_form") })
                }
                else -> {
                    UsersList(users = state.users)
                }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text("Cargando usuarios...")
        }
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Ocurrió un problema",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(text = message)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry) { Text("Reintentar") }
        }
    }
}

@Composable
private fun EmptyState(onCreate: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No hay usuarios",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text("Crea tu primer usuario para empezar.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = onCreate) { Text("Nuevo usuario") }
        }
    }
}

@Composable
private fun UsersList(users: List<User>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(users, key = { it.id }) { user ->
            UserItemCard(user)
        }
    }
}

@Composable
private fun UserItemCard(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar inicial
            val initial = (user.email.firstOrNull()?.uppercaseChar() ?: 'U').toString()
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = user.email.ifBlank { "(sin correo)" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                RolesRow(user.roles)
            }
        }
    }
}

@Composable
private fun RolesRow(roles: List<String>) {
    if (roles.isEmpty()) {
        AssistChip(
            onClick = {},
            label = { Text("Sin roles") },
            enabled = false
        )
        return
    }
    FlowRow(
        horizontalGap = 8.dp,
        verticalGap = 8.dp
    ) {
        roles.forEach { r ->
            AssistChip(
                onClick = {},
                label = { Text(r) }
            )
        }
    }
}

// Pequeña implementación de FlowRow sin libs externas
@Composable
private fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalGap: Dp = 8.dp,
    verticalGap: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(horizontalGap)) {
            content()
        }
    }
}
