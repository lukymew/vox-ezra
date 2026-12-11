// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

use serde::{Deserialize, Serialize};

/// O que o usuário capturou, antes de virar nota.
#[derive(Debug, Clone, Default, PartialEq, Eq, Serialize, Deserialize)]
pub struct Draft {
    pub title: String,
    pub body: String,
    pub tags: Vec<String>,
}

/// A nota pronta para ser gravada: o nome do arquivo (relativo ao vault) e o texto Markdown.
#[derive(Debug, Clone, Default, PartialEq, Eq, Serialize, Deserialize)]
pub struct RenderedNote {
    pub path: String,
    pub content: String,
}

/// O que se descobre ao ler um texto Markdown.
#[derive(Debug, Clone, Default, PartialEq, Eq, Serialize, Deserialize)]
pub struct MarkdownMeta {
    pub title: Option<String>,
    pub tags: Vec<String>,
    pub links: Vec<String>,
}

/// Um comando reconhecido num texto: o nome e os argumentos. `name` é `None` se o texto não é um comando.
#[derive(Debug, Clone, Default, PartialEq, Eq, Serialize, Deserialize)]
pub struct ParsedCommand {
    pub name: Option<String>,
    pub args: Vec<String>,
}
