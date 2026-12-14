package com.lectortotal.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lectortotal.util.CandidateType
import com.lectortotal.util.SelectorCandidate
import com.lectortotal.util.WebScraper
import kotlinx.coroutines.launch

/**
 * Pantalla para añadir una fuente de novelas.
 * Incluye:
 * - Modo manual (pegar selectores CSS)
 * - Modo asistido: pega URL → detecta candidatos → el usuario elige con 2-3 toques
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSourceScreen(
    onBack: () -> Unit,
    onSave: (name: String, baseUrl: String, titleSel: String, contentSel: String, nextSel: String) -> Unit = { _, _, _, _, _ -> }
) {
    var name by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf("") }
    var titleSelector by remember { mutableStateOf("") }
    var contentSelector by remember { mutableStateOf("") }
    var nextSelector by remember { mutableStateOf("") }
    var testUrl by remember { mutableStateOf("") }

    var isDetecting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var candidates by remember { mutableStateOf<List<SelectorCandidate>>(emptyList()) }
    var selectedType by remember { mutableStateOf<CandidateType?>(null) }

    val scope = rememberCoroutineScope()
    val scraper = remember { WebScraper() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Añadir fuente") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // --- Datos básicos ---
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre de la fuente") },
                placeholder = { Text("Ej. NovelBin, WuxiaWorld…") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                label = { Text("URL base") },
                placeholder = { Text("https://novela.example.com") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(20.dp))
            Text(
                "Modo asistido (recomendado)",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Pega la URL de un capítulo y la app detectará candidatos. Toca el que corresponda a título, contenido y siguiente.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = testUrl,
                onValueChange = { testUrl = it },
                label = { Text("URL de un capítulo de prueba") },
                placeholder = { Text("https://…/capitulo-1") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (testUrl.isBlank()) return@Button
                    isDetecting = true
                    errorMessage = null
                    candidates = emptyList()
                    scope.launch {
                        val result = scraper.detectCandidates(testUrl)
                        isDetecting = false
                        result.onSuccess { candidates = it }
                            .onFailure { errorMessage = it.message ?: "Error al detectar" }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = testUrl.isNotBlank() && !isDetecting
            ) {
                if (isDetecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.padding(8.dp))
                    Text("Detectando…")
                } else {
                    Text("Detectar selectores automáticamente")
                }
            }

            errorMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            // --- Candidatos detectados ---
            if (candidates.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Elige el tipo y luego toca un candidato:", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        CandidateType.TITLE to "Título",
                        CandidateType.CONTENT to "Contenido",
                        CandidateType.NEXT_LINK to "Siguiente"
                    ).forEach { (type, label) ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                val filtered = if (selectedType != null) {
                    candidates.filter { it.type == selectedType }
                } else {
                    candidates
                }

                filtered.forEach { candidate ->
                    CandidateCard(
                        candidate = candidate,
                        onClick = {
                            when (candidate.type) {
                                CandidateType.TITLE, CandidateType.NOVEL_TITLE ->
                                    titleSelector = candidate.selector
                                CandidateType.CONTENT ->
                                    contentSelector = candidate.selector
                                CandidateType.NEXT_LINK ->
                                    nextSelector = candidate.selector
                            }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }

            // --- Selectores (se rellenan al tocar candidatos o manualmente) ---
            Spacer(Modifier.height(24.dp))
            Text("Selectores CSS (editables)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = titleSelector,
                onValueChange = { titleSelector = it },
                label = { Text("Selector título del capítulo") },
                placeholder = { Text("h1.chapter-title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = contentSelector,
                onValueChange = { contentSelector = it },
                label = { Text("Selector contenido") },
                placeholder = { Text("#content, .chapter-content, article") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = nextSelector,
                onValueChange = { nextSelector = it },
                label = { Text("Selector siguiente capítulo") },
                placeholder = { Text("a.next-chapter, a[rel=next]") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    onSave(name, baseUrl, titleSelector, contentSelector, nextSelector)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && contentSelector.isNotBlank()
            ) {
                Text("Guardar fuente")
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun CandidateCard(
    candidate: SelectorCandidate,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = candidate.type.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = candidate.selector,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = candidate.sampleText,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        }
    }
}
