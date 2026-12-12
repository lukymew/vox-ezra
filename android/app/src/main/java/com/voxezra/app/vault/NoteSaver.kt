/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.vault

import com.voxezra.ffi.RenderedNote
import java.io.IOException

/**
 * Grava a nota (caminho relativo + texto) dentro de [root]: cria as pastas que faltarem
 * (como a `_inbox`), escolhe um nome livre e escreve. Nunca sobrescreve.
 */
class NoteSaver(private val root: VaultDirectory) : VaultStorage {
    override fun saveNote(note: RenderedNote): SaveResult {
        val segments = note.path.split('/').filter { it.isNotEmpty() }
        if (segments.isEmpty() || segments.any { it == "." || it == ".." }) {
            return SaveResult.Failed(SaveFailure.InvalidPath)
        }
        val folders = segments.dropLast(1)
        return try {
            var directory = root
            for (folder in folders) directory = directory.subdirectory(folder)
            val name = NoteNaming.uniqueName(segments.last(), directory.childNames())
            val actual = directory.createFile(name, note.content)
            SaveResult.Saved((folders + actual).joinToString("/"))
        } catch (e: VaultException) {
            SaveResult.Failed(e.failure)
        } catch (e: SecurityException) {
            SaveResult.Failed(SaveFailure.PermissionLost)
        } catch (e: IOException) {
            SaveResult.Failed(SaveFailure.Io(e.describe()))
        } catch (e: IllegalArgumentException) {
            SaveResult.Failed(SaveFailure.Io(e.describe()))
        } catch (e: IllegalStateException) {
            SaveResult.Failed(SaveFailure.Io(e.describe()))
        } catch (e: UnsupportedOperationException) {
            SaveResult.Failed(SaveFailure.Io(e.describe()))
        }
    }

    private fun Exception.describe(): String = message ?: this::class.java.simpleName
}
