/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.vault

/** Escolha de nomes que nunca sobrescreve um arquivo existente. */
object NoteNaming {
    /**
     * Devolve [desired] se estiver livre; senão `Nome 2.md`, `Nome 3.md` e assim por diante.
     * A comparação ignora maiúsculas e minúsculas (vaults costumam ser sincronizados com outros sistemas).
     */
    fun uniqueName(desired: String, existing: List<String>): String {
        val taken = existing.map { it.lowercase() }.toSet()
        if (desired.lowercase() !in taken) return desired
        val dot = desired.lastIndexOf('.')
        val base = if (dot > 0) desired.substring(0, dot) else desired
        val extension = if (dot > 0) desired.substring(dot) else ""
        var n = 2
        while ("$base $n$extension".lowercase() in taken) n++
        return "$base $n$extension"
    }
}
