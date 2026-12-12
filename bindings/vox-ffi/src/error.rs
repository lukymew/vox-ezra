// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

use std::fmt;

/// Erro do motor, como o Kotlin o recebe (`VoxException`). Espelho de `vox_shared::VoxError`.
///
/// `flat_error`: no Kotlin cada variante vira uma subclasse de `VoxException` cuja `message` é o
/// texto do `Display` (em português), por exemplo "não encontrado: _inbox/A.md". Sem isso, a
/// `message` viria como `detail=...`.
#[derive(Debug, Clone, PartialEq, Eq, uniffi::Error)]
#[uniffi(flat_error)]
pub enum VoxError {
    NotFound { detail: String },
    Io { detail: String },
    InvalidInput { detail: String },
    Unsupported { detail: String },
}

impl fmt::Display for VoxError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        let core: vox_shared::VoxError = self.clone().into();
        core.fmt(f)
    }
}

impl std::error::Error for VoxError {}
