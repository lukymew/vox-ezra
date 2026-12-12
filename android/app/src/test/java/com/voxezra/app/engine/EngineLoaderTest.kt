/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.engine

import com.voxezra.ffi.Draft
import com.voxezra.ffi.MarkdownMeta
import com.voxezra.ffi.RenderedNote
import kotlin.coroutines.cancellation.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class EngineLoaderTest {
    private val arm64 = listOf("arm64-v8a", "armeabi-v7a")

    /** Motor falso: `parseMarkdown` devolve o título configurado. */
    private class FakeEngine(private val title: String? = "ok") : CaptureEngine {
        override fun renderNote(draft: Draft, now: Long) = RenderedNote("", "")

        override fun parseMarkdown(content: String) = MarkdownMeta(title, emptyList(), emptyList())

        override fun renderTemplate(template: String, draft: Draft, now: Long) = ""
    }

    @Test
    fun motor_que_responde_certo_fica_pronto() {
        val engine = FakeEngine()
        val status = EngineLoader(arm64) { engine }.load()
        assertSame(engine, (status as EngineStatus.Ready).engine)
    }

    @Test
    fun aparelho_sem_arm64_nem_tenta_criar_o_motor() {
        var created = false
        val status = EngineLoader(listOf("x86_64", "armeabi-v7a")) { created = true; FakeEngine() }.load()
        assertFalse("não pode tocar na biblioteca", created)
        val reason = (status as EngineStatus.Unavailable).reason as UnavailableReason.UnsupportedAbi
        assertEquals(listOf("x86_64", "armeabi-v7a"), reason.deviceAbis)
    }

    @Test
    fun lista_de_abis_vazia_e_nao_suportada() {
        val status = EngineLoader(emptyList()) { FakeEngine() }.load()
        assertTrue((status as EngineStatus.Unavailable).reason is UnavailableReason.UnsupportedAbi)
    }

    @Test
    fun unsatisfied_link_error_vira_indisponivel_sem_derrubar() {
        // É um Error, não uma Exception: um catch comum de Exception não pegaria.
        val erro = UnsatisfiedLinkError("libvox_ffi.so não encontrada")
        val status = EngineLoader(arm64) { throw erro }.load()
        val reason = (status as EngineStatus.Unavailable).reason as UnavailableReason.LoadFailed
        assertSame(erro, reason.error)
    }

    @Test
    fun excecao_comum_tambem_vira_indisponivel() {
        val status = EngineLoader(arm64) { throw IllegalStateException("contrato diferente") }.load()
        assertTrue((status as EngineStatus.Unavailable).reason is UnavailableReason.LoadFailed)
    }

    @Test
    fun teste_inicial_com_resultado_errado_vira_indisponivel() {
        val status = EngineLoader(arm64) { FakeEngine(title = "outro") }.load()
        val reason = (status as EngineStatus.Unavailable).reason as UnavailableReason.SelfTestFailed
        assertTrue(reason.detail.contains("outro"))
    }

    @Test
    fun cancelamento_nao_e_engolido() {
        try {
            EngineLoader(arm64) { throw CancellationException("cancelado") }.load()
            fail("devia relançar")
        } catch (e: CancellationException) {
            assertEquals("cancelado", e.message)
        }
    }
}
