/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.vault

import com.voxezra.ffi.RenderedNote
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteSaverTest {
    /** Pasta em memória. */
    private class FakeDirectory : VaultDirectory {
        val files = linkedMapOf<String, String>()
        val dirs = linkedMapOf<String, FakeDirectory>()
        var failure: Throwable? = null

        override fun childNames(): List<String> = files.keys.toList() + dirs.keys

        override fun subdirectory(name: String): VaultDirectory =
            dirs.getOrPut(name) { FakeDirectory().also { it.failure = failure } }

        override fun createFile(name: String, content: String): String {
            failure?.let { throw it }
            files[name] = content
            return name
        }
    }

    private val root = FakeDirectory()
    private val saver = NoteSaver(root)

    @Test
    fun cria_a_inbox_e_grava_a_nota() {
        val result = saver.saveNote(RenderedNote("_inbox/Reunião.md", "texto"))
        assertEquals(SaveResult.Saved("_inbox/Reunião.md"), result)
        assertEquals("texto", root.dirs.getValue("_inbox").files["Reunião.md"])
    }

    @Test
    fun usa_a_inbox_que_ja_existe() {
        root.dirs["_inbox"] = FakeDirectory().also { it.files["Velha.md"] = "x" }
        saver.saveNote(RenderedNote("_inbox/Nova.md", "y"))
        assertEquals(listOf("Velha.md", "Nova.md"), root.dirs.getValue("_inbox").files.keys.toList())
    }

    @Test
    fun nunca_sobrescreve_e_usa_sufixo() {
        assertEquals(SaveResult.Saved("_inbox/A.md"), saver.saveNote(RenderedNote("_inbox/A.md", "um")))
        assertEquals(SaveResult.Saved("_inbox/A 2.md"), saver.saveNote(RenderedNote("_inbox/A.md", "dois")))
        assertEquals(SaveResult.Saved("_inbox/A 3.md"), saver.saveNote(RenderedNote("_inbox/A.md", "tres")))
        val inbox = root.dirs.getValue("_inbox").files
        assertEquals("um", inbox["A.md"])
        assertEquals("dois", inbox["A 2.md"])
        assertEquals("tres", inbox["A 3.md"])
    }

    @Test
    fun caminhos_inseguros_ou_vazios_sao_recusados() {
        for (path in listOf("", "/", "../fora.md", "_inbox/../fora.md", "./a.md")) {
            assertEquals(path, SaveResult.Failed(SaveFailure.InvalidPath), saver.saveNote(RenderedNote(path, "x")))
        }
        assertTrue(root.files.isEmpty() && root.dirs.isEmpty())
    }

    @Test
    fun seguranca_vira_permissao_perdida() {
        root.failure = SecurityException("sem permissão")
        assertEquals(SaveResult.Failed(SaveFailure.PermissionLost), saver.saveNote(RenderedNote("_inbox/A.md", "x")))
    }

    @Test
    fun erro_de_disco_vira_io_com_a_mensagem() {
        root.failure = IOException("disco cheio")
        assertEquals(SaveResult.Failed(SaveFailure.Io("disco cheio")), saver.saveNote(RenderedNote("_inbox/A.md", "x")))
    }

    @Test
    fun falha_ja_classificada_passa_sem_mudar() {
        root.failure = VaultException(SaveFailure.Io("já existe um arquivo"))
        assertEquals(SaveResult.Failed(SaveFailure.Io("já existe um arquivo")), saver.saveNote(RenderedNote("_inbox/A.md", "x")))
    }
}
