/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.voxezra.app.engine.EngineStatus
import com.voxezra.app.ui.theme.VoxDimens
import com.voxezra.app.ui.theme.VoxPill
import com.voxezra.app.ui.theme.VoxTheme
import com.voxezra.app.vault.SaveUiState
import com.voxezra.app.vault.VaultState
import com.voxezra.ffi.Draft
import kotlinx.coroutines.delay

/** Tela de captura, no estilo do protótipo: barra de topo, campos grandes e barra inferior com o botão. */
@Composable
fun CaptureScreen(
    status: EngineStatus,
    vault: VaultState,
    save: SaveUiState,
    onChooseVault: () -> Unit,
    onSave: (Draft) -> Unit,
    onResultShown: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()) {
        TopBar(vault, onChooseVault)
        when (status) {
            EngineStatus.Loading -> Message("Carregando o motor de captura…")
            is EngineStatus.Unavailable -> Message(status.reason.message(), error = true)
            is EngineStatus.Ready -> CaptureContent(vault, save, onChooseVault, onSave, onResultShown)
        }
    }
}

/** `.topbar`: 48 dp, título à esquerda e, à direita, a pasta do vault (toque para trocar). */
@Composable
private fun TopBar(vault: VaultState, onChooseVault: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(VoxDimens.TopBarHeight).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Vox Ezra",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (vault is VaultState.Ready) {
            // `.tmpl`: pílula de 36 dp, "Vault: <nome>", o nome em destaque.
            Row(
                Modifier.widthIn(max = 220.dp).height(36.dp).clip(VoxPill).clickable(onClickLabel = "Trocar pasta do vault", onClick = onChooseVault)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Vault: ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Text(
                    vault.name,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CaptureContent(
    vault: VaultState,
    save: SaveUiState,
    onChooseVault: () -> Unit,
    onSave: (Draft) -> Unit,
    onResultShown: () -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("") }
    var toast by remember { mutableStateOf(false) }
    val bodyFocus = remember { FocusRequester() }
    val saving = save is SaveUiState.Saving
    val canSave = vault is VaultState.Ready && !saving && (title.isNotBlank() || body.isNotBlank())

    // Como no protótipo, o campo de texto recebe o foco quando a captura está pronta.
    LaunchedEffect(vault is VaultState.Ready) {
        if (vault is VaultState.Ready) {
            try {
                bodyFocus.requestFocus()
            } catch (ignored: IllegalStateException) {
                // o campo ainda não estava na tela; o usuário toca nele
            }
        }
    }

    // Depois de salvar: limpa os campos uma única vez (girar a tela não repete isto) e mostra o aviso.
    LaunchedEffect(save) {
        if (save is SaveUiState.Saved && save.fresh) {
            title = ""
            body = ""
            tags = ""
            toast = true
            onResultShown()
        }
    }
    LaunchedEffect(toast) {
        if (toast) {
            delay(1800)
            toast = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            ) {
                if (vault !is VaultState.Ready) VaultPrompt(vault, onChooseVault)
                VoxTextField(
                    title,
                    { title = it },
                    placeholder = "Título",
                    modifier = Modifier.fillMaxWidth().padding(
                        start = VoxDimens.FieldPaddingHorizontal,
                        end = VoxDimens.FieldPaddingHorizontal,
                        top = VoxDimens.FieldPaddingVertical,
                    ),
                    textStyle = MaterialTheme.typography.titleMedium,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                VoxTextField(
                    body,
                    { body = it },
                    placeholder = "Escreva aqui...",
                    modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp).focusRequester(bodyFocus).padding(
                        horizontal = VoxDimens.FieldPaddingHorizontal,
                        vertical = VoxDimens.FieldPaddingVertical,
                    ),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                VoxTextField(
                    tags,
                    { tags = it },
                    placeholder = "Etiquetas, separadas por vírgula",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = VoxDimens.FieldPaddingHorizontal, vertical = 4.dp),
                    textStyle = MaterialTheme.typography.labelMedium,
                    singleLine = true,
                )
                Column(
                    Modifier.padding(horizontal = VoxDimens.ScreenPadding).padding(top = VoxDimens.SectionGap, bottom = VoxDimens.SectionGap),
                ) {
                    when (save) {
                        SaveUiState.Idle, SaveUiState.Saving -> Unit
                        is SaveUiState.Saved -> LastNote(save.path, save.content)
                        is SaveUiState.Failed -> Text(save.failure.message(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            BottomBar(canSave = canSave, saving = saving) { onSave(draftOf(title, body, tags)) }
        }
        AnimatedVisibility(toast, Modifier.align(Alignment.BottomCenter).padding(bottom = 76.dp)) {
            Text(
                "Nota salva",
                modifier = Modifier.clip(VoxPill).background(VoxTheme.colors.toastBackground).padding(horizontal = 16.dp, vertical = 10.dp),
                color = VoxTheme.colors.toastContent,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            )
        }
    }
}

/** `.bottombar`: 56 dp com linha no topo; o botão primário fica à direita. */
@Composable
private fun BottomBar(canSave: Boolean, saving: Boolean, onClick: () -> Unit) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = VoxDimens.Hairline)
    Row(
        Modifier.fillMaxWidth().height(VoxDimens.BottomBarHeight).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = onClick,
            enabled = canSave,
            modifier = Modifier.height(VoxDimens.ButtonHeight).widthIn(min = VoxDimens.ButtonMinWidth),
            shape = MaterialTheme.shapes.medium,
            contentPadding = PaddingValues(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        ) {
            if (saving) {
                CircularProgressIndicator(Modifier.size(16.dp), color = LocalContentColor.current, strokeWidth = 2.dp)
            } else {
                Text("Gerar nota", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** `.empty.small`: cartão com borda tracejada que pede a pasta do vault. */
@Composable
private fun VaultPrompt(vault: VaultState, onChooseVault: () -> Unit) {
    val lost = vault is VaultState.PermissionLost
    DashedCard(Modifier.padding(VoxDimens.ScreenPadding)) {
        Text(
            if (lost) "O app perdeu o acesso à pasta do vault. Escolha a pasta de novo." else "Escolha a pasta do seu vault para salvar as notas.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = MaterialTheme.typography.bodyLarge.fontSize),
            color = if (lost) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
        Button(
            onClick = onChooseVault,
            modifier = Modifier.height(VoxDimens.ButtonHeight),
            shape = MaterialTheme.shapes.medium,
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) { Text("Escolher pasta", style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
private fun DashedCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val line = MaterialTheme.colorScheme.outline
    Column(
        modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .drawBehind {
                drawRoundRect(
                    color = line,
                    cornerRadius = CornerRadius(VoxDimens.Radius.toPx()),
                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
                )
            }
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
}

/** Mensagem centralizada (carregando ou motor indisponível). */
@Composable
private fun Message(text: String, error: Boolean = false) {
    DashedCard(Modifier.padding(VoxDimens.ScreenPadding)) {
        Text(
            text,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Última nota salva: caminho e texto puro (o app não renderiza Markdown). Estilo `.sec` + `.list`. */
@Composable
private fun LastNote(path: String, content: String) {
    Text(
        "ÚLTIMA NOTA SALVA",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 10.dp),
    )
    Column(
        Modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .border(VoxDimens.Hairline, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .padding(VoxDimens.CardPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(path, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
        Text(
            content,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun draftOf(title: String, body: String, tags: String) =
    Draft(title, body, tags.split(',').map { it.trim() }.filter { it.isNotEmpty() })
