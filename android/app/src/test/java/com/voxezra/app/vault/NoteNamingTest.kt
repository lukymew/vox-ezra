/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.vault

import org.junit.Assert.assertEquals
import org.junit.Test

class NoteNamingTest {
    @Test
    fun nome_livre_fica_como_esta() {
        assertEquals("A.md", NoteNaming.uniqueName("A.md", emptyList()))
        assertEquals("A.md", NoteNaming.uniqueName("A.md", listOf("A 2.md", "B.md")))
    }

    @Test
    fun nome_existente_ganha_sufixo_2() {
        assertEquals("A 2.md", NoteNaming.uniqueName("A.md", listOf("A.md")))
    }

    @Test
    fun sufixo_continua_subindo() {
        assertEquals("A 3.md", NoteNaming.uniqueName("A.md", listOf("A.md", "A 2.md")))
        assertEquals("A 4.md", NoteNaming.uniqueName("A.md", listOf("A.md", "A 2.md", "A 3.md")))
    }

    @Test
    fun comparacao_ignora_maiusculas() {
        assertEquals("A 2.md", NoteNaming.uniqueName("A.md", listOf("a.MD")))
        assertEquals("Reunião 2.md", NoteNaming.uniqueName("Reunião.md", listOf("REUNIÃO.md")))
    }

    @Test
    fun nome_sem_extensao() {
        assertEquals("Nota 2", NoteNaming.uniqueName("Nota", listOf("Nota")))
    }

    @Test
    fun nome_que_comeca_com_ponto_nao_tem_extensao() {
        assertEquals(".md 2", NoteNaming.uniqueName(".md", listOf(".md")))
    }
}
