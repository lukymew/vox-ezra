// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

//! Traits comuns e tipos globais do motor Vox Ezra.
//!
//! Este crate não tem lógica de negócio: só o que mais de um crate precisa compartilhar.

mod error;
mod fs;

pub use error::{Result, VoxError};
pub use fs::FileSystem;
