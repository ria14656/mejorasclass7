
package com.example.clase7.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clase7.data.Repository.UsersRepository
import com.example.clase7.models.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class UsersUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: String? = null
)

class UsersViewModel(
    private val repo: UsersRepository
) : ViewModel() {

    var uiState: androidx.compose.runtime.MutableState<UsersUiState> =
        androidx.compose.runtime.mutableStateOf(UsersUiState(isLoading = true))
        private set

    init {
        refresh()
    }
    fun saveUser(
        email: String,
        rolesText: String,
        onDone: (String?) -> Unit = {}
    ) {
        viewModelScope.launch {
            // Estamos en Main → seguro para tocar estado de Compose
            uiState.value = uiState.value.copy(isLoading = true, error = null)

            val roles = rolesText.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            val model = User(
                email = email.trim(),
                roles = roles
            )

            try {
                // Trabajo de I/O en hilo de I/O
                withContext(Dispatchers.IO) {
                    repo.saveUser(model)
                }

                // Si quieres refrescar la lista:
                val list = withContext(Dispatchers.IO) {
                    repo.getUsers()
                }

                // De vuelta en Main → actualizar estado y callback
                uiState.value = UsersUiState(isLoading = false, users = list, error = null)
                onDone(null)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(isLoading = false, error = e.message ?: "Error al guardar")
                onDone(e.message ?: "Error al guardar")
            }
        }
    }

    private fun UsersRepository.saveUser(model: com.example.clase7.models.User) {}

    fun refresh() {
        uiState.value = uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val list = repo.getUsers()
                uiState.value = UsersUiState(
                    isLoading = false,
                    users = list,
                    error = null
                )
            } catch (e: Exception) {
                uiState.value = UsersUiState(
                    isLoading = false,
                    users = emptyList(),
                    error = e.message ?: "Error inesperado"
                )
            }
        }
    }
}
