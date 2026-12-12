/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.engine

import kotlin.coroutines.cancellation.CancellationException

/**
 * Carrega o motor sem derrubar o app. Passos, nesta ordem:
 *
 * 1. Confere a arquitetura do aparelho, antes de tocar na biblioteca.
 * 2. Cria o motor e faz uma chamada de teste real.
 * 3. Qualquer falha (inclusive `UnsatisfiedLinkError`, que é um `Error` e não uma `Exception`)
 *    vira [EngineStatus.Unavailable].
 *
 * É bloqueante (carregar a biblioteca lê o disco): chame fora da thread principal.
 */
class EngineLoader(
    private val deviceAbis: List<String>,
    private val factory: () -> CaptureEngine = ::NativeCaptureEngine,
) {
    fun load(): EngineStatus {
        if (SUPPORTED_ABI !in deviceAbis) {
            return EngineStatus.Unavailable(UnavailableReason.UnsupportedAbi(deviceAbis))
        }
        return try {
            val engine = factory()
            selfTest(engine)?.let { EngineStatus.Unavailable(UnavailableReason.SelfTestFailed(it)) }
                ?: EngineStatus.Ready(engine)
        } catch (t: Throwable) {
            if (t is CancellationException || t is VirtualMachineError) throw t
            EngineStatus.Unavailable(UnavailableReason.LoadFailed(t))
        }
    }

    /** Devolve o motivo da falha, ou null se o motor respondeu como esperado. */
    private fun selfTest(engine: CaptureEngine): String? {
        val title = engine.parseMarkdown("# ok").title
        return if (title == "ok") null else "esperava o título \"ok\", veio \"$title\""
    }

    companion object {
        /** A única arquitetura para a qual a biblioteca é compilada (ADR 0003). */
        const val SUPPORTED_ABI = "arm64-v8a"
    }
}
