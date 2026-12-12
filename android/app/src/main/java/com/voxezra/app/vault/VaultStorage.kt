/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.vault

import com.voxezra.ffi.RenderedNote

/** Onde as notas são gravadas. A interface só conhece esta abstração. É bloqueante: chame fora da thread principal. */
interface VaultStorage {
    fun saveNote(note: RenderedNote): SaveResult
}

/** Uma pasta do vault. Existe uma implementação com o SAF e uma em memória para os testes. */
interface VaultDirectory {
    /** Nomes (de arquivos e pastas) que existem diretamente nesta pasta. */
    fun childNames(): List<String>

    /** Acha a subpasta [name] ou cria, se não existir. */
    fun subdirectory(name: String): VaultDirectory

    /**
     * Cria o arquivo [name] com [content] em UTF-8 e devolve o nome que ele realmente ficou.
     * Se a escrita falhar, não deixa arquivo pela metade.
     */
    fun createFile(name: String, content: String): String
}
