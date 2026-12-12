/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.vault

/** Por que uma nota não foi salva. */
sealed interface SaveFailure {
    /** O caminho devolvido pelo motor não é seguro ou está vazio. */
    data object InvalidPath : SaveFailure

    /** O app não tem (mais) acesso à pasta do vault. */
    data object PermissionLost : SaveFailure

    /** Qualquer outra falha de leitura ou escrita. */
    data class Io(val detail: String) : SaveFailure
}

/** Resultado de [VaultStorage.saveNote]. */
sealed interface SaveResult {
    /** [path] é o caminho relativo ao vault, com o nome final (que pode ter ganhado sufixo). */
    data class Saved(val path: String) : SaveResult

    data class Failed(val failure: SaveFailure) : SaveResult
}

/** Erro de gravação com motivo já classificado. */
class VaultException(val failure: SaveFailure, cause: Throwable? = null) : Exception(failure.toString(), cause)
