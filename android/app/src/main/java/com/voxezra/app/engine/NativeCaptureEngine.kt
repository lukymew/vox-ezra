/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package com.voxezra.app.engine

import com.voxezra.ffi.Draft
import com.voxezra.ffi.MarkdownMeta
import com.voxezra.ffi.RenderedNote
import com.voxezra.ffi.parseMarkdown as nativeParseMarkdown
import com.voxezra.ffi.renderNote as nativeRenderNote
import com.voxezra.ffi.renderTemplate as nativeRenderTemplate

/**
 * [CaptureEngine] que chama a biblioteca nativa pelos bindings do UniFFI.
 *
 * Criar esta classe não carrega a biblioteca; o carregamento acontece na primeira chamada.
 * Por isso ela só deve ser usada por meio do [EngineLoader], que trata as falhas.
 */
class NativeCaptureEngine : CaptureEngine {
    override fun renderNote(draft: Draft, now: Long): RenderedNote = nativeRenderNote(draft, now)

    override fun parseMarkdown(content: String): MarkdownMeta = nativeParseMarkdown(content)

    override fun renderTemplate(template: String, draft: Draft, now: Long): String =
        nativeRenderTemplate(template, draft, now)
}
