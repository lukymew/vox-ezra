// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

//! Ponte UniFFI entre o motor (`core/`) e o app Kotlin.
//!
//! Este crate **espelha** os tipos e as funções do motor com as macros do UniFFI e converte nas
//! bordas. O motor continua puro: não depende do UniFFI. Nenhuma regra de negócio mora aqui.
//!
//! O Kotlin recebe `data class` para os tipos, funções comuns para as funções e `VoxException`
//! para os erros. Os bindings usam JNA (não JNI escrito à mão).

mod convert;
mod error;
mod functions;
mod types;

pub use error::VoxError;
pub use functions::{parse_markdown, render_note, render_template};
pub use types::{Draft, MarkdownMeta, RenderedNote};

uniffi::setup_scaffolding!();
