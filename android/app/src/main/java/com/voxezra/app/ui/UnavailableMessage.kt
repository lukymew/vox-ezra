/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.ui

import com.voxezra.app.engine.UnavailableReason

/** Texto, em português, para o motivo de o motor estar indisponível. */
fun UnavailableReason.message(): String = when (this) {
    is UnavailableReason.UnsupportedAbi ->
        "Este aparelho não é suportado. O Vox Ezra precisa de um processador arm64-v8a " +
            "e o aparelho informa: ${deviceAbis.joinToString().ifEmpty { "nenhum" }}."
    is UnavailableReason.LoadFailed ->
        "Não foi possível carregar o motor de captura: ${error::class.java.simpleName}: ${error.message}"
    is UnavailableReason.SelfTestFailed ->
        "O motor de captura carregou, mas falhou no teste inicial ($detail)."
}
