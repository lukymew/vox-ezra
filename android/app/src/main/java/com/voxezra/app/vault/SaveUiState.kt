/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.vault

/** O que a tela mostra sobre a gravação. */
sealed interface SaveUiState {
    data object Idle : SaveUiState

    data object Saving : SaveUiState

    /** [fresh] é true até a tela limpar os campos, para que girar a tela não apague o que for digitado depois. */
    data class Saved(val path: String, val content: String, val fresh: Boolean) : SaveUiState

    data class Failed(val failure: SaveFailure) : SaveUiState
}
