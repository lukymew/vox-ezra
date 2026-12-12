/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.voxezra.app.engine.EngineStatus
import com.voxezra.app.vault.SaveUiState
import com.voxezra.app.vault.VaultState
import com.voxezra.ffi.Draft

/** Tela única: estado do motor, escolha da pasta do vault e o formulário de captura. */
@Composable
fun CaptureScreen(
    status: EngineStatus,
    vault: VaultState,
    save: SaveUiState,
    onChooseVault: () -> Unit,
    onSave: (Draft) -> Unit,
    onResultShown: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Vox Ezra", style = MaterialTheme.typography.headlineMedium)
        when (status) {
            EngineStatus.Loading -> Text("Carregando o motor de captura…")
            is EngineStatus.Unavailable -> Text(status.reason.message(), color = MaterialTheme.colorScheme.error)
            is EngineStatus.Ready -> {
                VaultSection(vault, onChooseVault)
                CaptureForm(canSave = vault is VaultState.Ready && save !is SaveUiState.Saving, save, onSave, onResultShown)
            }
        }
    }
}

@Composable
private fun VaultSection(vault: VaultState, onChooseVault: () -> Unit) {
    when (vault) {
        VaultState.NotChosen -> {
            Text("Escolha a pasta do seu vault para salvar as notas.")
            Button(onClick = onChooseVault) { Text("Escolher pasta") }
        }
        VaultState.PermissionLost -> {
            Text("O app perdeu o acesso à pasta do vault. Escolha a pasta de novo.", color = MaterialTheme.colorScheme.error)
            Button(onClick = onChooseVault) { Text("Escolher pasta") }
        }
        is VaultState.Ready -> {
            Text("Vault: ${vault.name}", style = MaterialTheme.typography.labelLarge)
            TextButton(onClick = onChooseVault) { Text("Trocar pasta") }
        }
    }
}

@Composable
private fun CaptureForm(
    canSave: Boolean,
    save: SaveUiState,
    onSave: (Draft) -> Unit,
    onResultShown: () -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("") }

    // Depois de salvar, limpa os campos uma única vez (girar a tela não repete isto).
    LaunchedEffect(save) {
        if (save is SaveUiState.Saved && save.fresh) {
            title = ""
            body = ""
            tags = ""
            onResultShown()
        }
    }

    OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Título") }, singleLine = true)
    OutlinedTextField(body, { body = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 3)
    OutlinedTextField(tags, { tags = it }, Modifier.fillMaxWidth(), label = { Text("Etiquetas (separadas por vírgula)") }, singleLine = true)
    Button(onClick = { onSave(draftOf(title, body, tags)) }, enabled = canSave) { Text("Gerar nota") }

    when (save) {
        SaveUiState.Idle, SaveUiState.Saving -> Unit
        is SaveUiState.Saved -> {
            Text("Salva em: ${save.path}", style = MaterialTheme.typography.labelLarge)
            // Texto puro: o app não renderiza Markdown.
            Text(save.content, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
        }
        is SaveUiState.Failed -> Text(save.failure.message(), color = MaterialTheme.colorScheme.error)
    }
}

private fun draftOf(title: String, body: String, tags: String) =
    Draft(title, body, tags.split(',').map { it.trim() }.filter { it.isNotEmpty() })
