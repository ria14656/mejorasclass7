package com.example.clase7.ui.screen.report

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clase7.models.Report
import com.example.clase7.data.repository.ReportsRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

@Composable
fun ReportScreen(
    onSaved: (String) -> Unit,
    vm: ReportsViewModel = viewModel(
        factory = ReportsViewModelFactory(
            ReportsRepository(
                FirebaseAuth.getInstance(),
                FirebaseFirestore.getInstance(),
                FirebaseStorage.getInstance()
            )
        )
    )
) {
    var curso by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR).toString()) }
    var semestre by remember { mutableStateOf("1") }
    var comentarios by remember { mutableStateOf("") }
    var fechaMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    val attachments = remember { mutableStateListOf<Uri>() }
    val pickFiles = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris -> attachments.clear(); attachments.addAll(uris) }
    )

    Column(Modifier.padding(16.dp)) {
        OutlinedTextField(value = curso, onValueChange = { curso = it }, label = { Text("Curso") })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = anio, onValueChange = { anio = it }, label = { Text("Año") })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = semestre, onValueChange = { semestre = it }, label = { Text("Semestre (1/2)") })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = comentarios, onValueChange = { comentarios = it }, label = { Text("Comentarios") })
        Spacer(Modifier.height(8.dp))

        Button(onClick = { pickFiles.launch(arrayOf("*/*")) }) {
            Text(if (attachments.isEmpty()) "Adjuntar archivos" else "Cambiar adjuntos (${attachments.size})")
        }

        Spacer(Modifier.height(16.dp))

        val isLoading by vm.isLoading
        val error by vm.error

        Button(enabled = !isLoading, onClick = {
            vm.saveReport(
                Report(
                    curso = curso.trim(),
                    anio = anio.toIntOrNull() ?: 0,
                    semestre = semestre.toIntOrNull() ?: 1,
                    fechaMillis = fechaMillis,
                    comentarios = comentarios.trim()
                ),
                attachments.toList(),
                onSaved = onSaved
            )
        }) { Text(if (isLoading) "Guardando..." else "Guardar informe") }

        if (!error.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
    }
}

class ReportsViewModel(private val repo: ReportsRepository) : androidx.lifecycle.ViewModel() {
    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> get() = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> get() = _error

    fun saveReport(base: Report, files: List<Uri>, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val id = withContext(Dispatchers.IO) {
                    repo.createReport(base, files)
                }
                _isLoading.value = false
                onSaved(id)
            } catch (e: Exception) {
                _isLoading.value = false
                _error.value = e.message ?: "Error al guardar"
            }
        }
    }
}

class ReportsViewModelFactory(
    private val repo: ReportsRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return ReportsViewModel(repo) as T
    }
}
