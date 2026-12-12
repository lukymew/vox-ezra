/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app

import android.app.Application
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.voxezra.app.engine.EngineLoader
import com.voxezra.app.engine.EngineStatus
import com.voxezra.app.vault.SaveFailure
import com.voxezra.app.vault.SaveResult
import com.voxezra.app.vault.SaveUiState
import com.voxezra.app.vault.VaultAccess
import com.voxezra.app.vault.VaultState
import com.voxezra.ffi.Draft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Guarda o estado do motor, da pasta do vault e da última gravação.
 * A biblioteca nativa e o disco só são tocados aqui, fora da thread principal.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val loader = EngineLoader(Build.SUPPORTED_ABIS.toList())
    private val access = VaultAccess(application)

    private val mutableStatus = MutableStateFlow<EngineStatus>(EngineStatus.Loading)
    val status: StateFlow<EngineStatus> = mutableStatus

    private val mutableVault = MutableStateFlow<VaultState>(VaultState.NotChosen)
    val vault: StateFlow<VaultState> = mutableVault

    private val mutableSave = MutableStateFlow<SaveUiState>(SaveUiState.Idle)
    val save: StateFlow<SaveUiState> = mutableSave

    init {
        viewModelScope.launch(Dispatchers.Default) { mutableStatus.value = loader.load() }
        viewModelScope.launch(Dispatchers.IO) { mutableVault.value = access.state() }
    }

    /** Chamado com a pasta que o usuário escolheu no seletor do Android. */
    fun onVaultChosen(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            mutableSave.value = try {
                access.choose(uri)
                SaveUiState.Idle
            } catch (e: SecurityException) {
                SaveUiState.Failed(SaveFailure.Io("o Android não deixou guardar a permissão desta pasta"))
            }
            mutableVault.value = access.state()
        }
    }

    /** Gera a nota com o motor e grava na pasta do vault. */
    fun saveNote(draft: Draft) {
        val engine = (mutableStatus.value as? EngineStatus.Ready)?.engine ?: return
        if (mutableSave.value is SaveUiState.Saving) return
        mutableSave.value = SaveUiState.Saving
        viewModelScope.launch(Dispatchers.IO) {
            val storage = access.storage()
            mutableSave.value = if (storage == null) {
                SaveUiState.Failed(SaveFailure.PermissionLost)
            } else {
                try {
                    val note = engine.renderNote(draft, System.currentTimeMillis() / 1000)
                    when (val result = storage.saveNote(note)) {
                        is SaveResult.Saved -> SaveUiState.Saved(result.path, note.content, fresh = true)
                        is SaveResult.Failed -> SaveUiState.Failed(result.failure)
                    }
                } catch (e: Exception) {
                    SaveUiState.Failed(SaveFailure.Io(e.message ?: e::class.java.simpleName))
                }
            }
            mutableVault.value = access.state()
        }
    }

    /** A tela já limpou os campos depois de uma gravação. */
    fun onResultShown() {
        mutableSave.update { if (it is SaveUiState.Saved) it.copy(fresh = false) else it }
    }
}
