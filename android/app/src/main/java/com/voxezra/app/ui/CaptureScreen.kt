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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.voxezra.app.engine.CaptureEngine
import com.voxezra.app.engine.EngineStatus
import com.voxezra.ffi.Draft
import com.voxezra.ffi.RenderedNote

/** Tela única do esqueleto: mostra o estado do motor e, se pronto, gera uma nota a partir do que foi digitado. */
@Composable
fun CaptureScreen(status: EngineStatus) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Vox Ezra", style = MaterialTheme.typography.headlineMedium)
        when (status) {
            EngineStatus.Loading -> Text("Carregando o motor de captura…")
            is EngineStatus.Unavailable -> Text(status.reason.message(), color = MaterialTheme.colorScheme.error)
            is EngineStatus.Ready -> CaptureForm(status.engine)
        }
    }
}

@Composable
private fun CaptureForm(engine: CaptureEngine) {
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("") }
    var note by remember { mutableStateOf<RenderedNote?>(null) }
    OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Título") }, singleLine = true)
    OutlinedTextField(body, { body = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 3)
    OutlinedTextField(tags, { tags = it }, Modifier.fillMaxWidth(), label = { Text("Etiquetas (separadas por vírgula)") }, singleLine = true)
    Button(onClick = { note = engine.renderNote(draftOf(title, body, tags), nowSeconds()) }) { Text("Gerar nota") }
    note?.let { NotePreview(it) }
}

/** O resultado como texto puro: o app não renderiza Markdown. */
@Composable
private fun NotePreview(note: RenderedNote) {
    Text("Caminho: ${note.path}", style = MaterialTheme.typography.labelLarge)
    Text(note.content, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
}

private fun draftOf(title: String, body: String, tags: String) =
    Draft(title, body, tags.split(',').map { it.trim() }.filter { it.isNotEmpty() })

private fun nowSeconds(): Long = System.currentTimeMillis() / 1000
