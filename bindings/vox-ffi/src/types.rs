// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

/// O que o usuário capturou, antes de virar nota. Espelho de `vox_capture::Draft`.
#[derive(Debug, Clone, Default, PartialEq, Eq, uniffi::Record)]
pub struct Draft {
    pub title: String,
    pub body: String,
    pub tags: Vec<String>,
}

/// A nota pronta para gravar. Espelho de `vox_capture::RenderedNote`.
#[derive(Debug, Clone, Default, PartialEq, Eq, uniffi::Record)]
pub struct RenderedNote {
    pub path: String,
    pub content: String,
}

/// O que se descobre ao ler um Markdown. Espelho de `vox_capture::MarkdownMeta`.
#[derive(Debug, Clone, Default, PartialEq, Eq, uniffi::Record)]
pub struct MarkdownMeta {
    pub title: Option<String>,
    pub tags: Vec<String>,
    pub links: Vec<String>,
}
