/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.engine

import com.voxezra.ffi.Draft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testes de contrato com a biblioteca de verdade: carregam o `libvox_ffi.so` compilado para o Linux
 * (por `tools/prepare-android.sh`), chamam os bindings gerados e conferem o resultado do motor.
 * Provam que o Kotlin gerado e o Rust conversam; não provam o carregamento no Android.
 */
class NativeCaptureEngineTest {
    private val engine = NativeCaptureEngine()
    private val now = 1_797_032_520L // 2026-12-11T23:42:00Z

    private val draft = Draft("Reunião", "Pauta.", listOf("#voz"))

    @Test
    fun render_note_gera_o_caminho_e_o_frontmatter() {
        val note = engine.renderNote(draft, now)
        assertEquals("_inbox/Reunião.md", note.path)
        assertEquals(
            "---\ntitle: Reunião\ncreated: 2026-12-11T23:42:00Z\ntags:\n  - voz\n---\n\n# Reunião\n\nPauta.\n",
            note.content,
        )
    }

    @Test
    fun parse_markdown_acha_titulo_etiquetas_e_links() {
        val meta = engine.parseMarkdown("---\ntags: [voz]\n---\n# Título\n[[Nota]] #ideia\n")
        assertEquals("Título", meta.title)
        assertEquals(listOf("voz", "ideia"), meta.tags)
        assertEquals(listOf("Nota"), meta.links)
    }

    @Test
    fun parse_markdown_sem_titulo_devolve_null() {
        assertEquals(null, engine.parseMarkdown("só texto").title)
    }

    @Test
    fun render_template_troca_as_variaveis() {
        val out = engine.renderTemplate("{{title}} em {{date}}", draft, now)
        assertEquals("Reunião em 2026-12-11\n\nPauta.\n", out)
    }

    @Test
    fun o_carregador_com_a_biblioteca_real_fica_pronto() {
        val status = EngineLoader(listOf("arm64-v8a")).load()
        assertTrue("veio $status", status is EngineStatus.Ready)
    }
}
