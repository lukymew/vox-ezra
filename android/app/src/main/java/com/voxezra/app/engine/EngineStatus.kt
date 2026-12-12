/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.engine

/** Por que o motor não está disponível. */
sealed interface UnavailableReason {
    /** O aparelho não tem a arquitetura para a qual a biblioteca foi compilada. */
    data class UnsupportedAbi(val deviceAbis: List<String>) : UnavailableReason

    /** A biblioteca não carregou (arquivo ausente, versão do contrato diferente, erro do sistema). */
    data class LoadFailed(val error: Throwable) : UnavailableReason

    /** A biblioteca carregou, mas a chamada de teste deu um resultado errado. */
    data class SelfTestFailed(val detail: String) : UnavailableReason
}

/** Estado do motor de captura. */
sealed interface EngineStatus {
    data object Loading : EngineStatus

    data class Ready(val engine: CaptureEngine) : EngineStatus

    data class Unavailable(val reason: UnavailableReason) : EngineStatus
}
