/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.engine

import com.voxezra.ffi.Draft
import com.voxezra.ffi.MarkdownMeta
import com.voxezra.ffi.RenderedNote

/**
 * O motor de captura (Rust), como a interface do app o enxerga. As funções são puras:
 * a mesma entrada dá sempre a mesma saída, e nenhuma toca em arquivos.
 */
interface CaptureEngine {
    /** Monta a nota (caminho e texto) a partir de um rascunho. [now] em segundos Unix (UTC). */
    fun renderNote(draft: Draft, now: Long): RenderedNote

    /** Lê um Markdown e devolve título, etiquetas e links. */
    fun parseMarkdown(content: String): MarkdownMeta

    /** Preenche um template do Obsidian com os dados do rascunho. */
    fun renderTemplate(template: String, draft: Draft, now: Long): String
}
