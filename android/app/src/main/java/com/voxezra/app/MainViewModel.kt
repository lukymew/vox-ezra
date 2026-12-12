/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.voxezra.app.engine.EngineLoader
import com.voxezra.app.engine.EngineStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Guarda o estado do motor. A biblioteca nativa só é carregada aqui, fora da thread principal. */
class MainViewModel(private val loader: EngineLoader = defaultLoader()) : ViewModel() {
    private val mutableStatus = MutableStateFlow<EngineStatus>(EngineStatus.Loading)
    val status: StateFlow<EngineStatus> = mutableStatus

    init {
        viewModelScope.launch(Dispatchers.Default) { mutableStatus.value = loader.load() }
    }

    private companion object {
        fun defaultLoader() = EngineLoader(Build.SUPPORTED_ABIS.toList())
    }
}
