// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

use crate::Result;

/// Acesso a arquivos, do ponto de vista do motor.
///
/// O motor nunca toca no disco diretamente: quem chama (o app Android, uma CLI no Termux ou um teste)
/// entrega uma implementação desta trait. Os caminhos são relativos à raiz do vault, com "/" como separador.
pub trait FileSystem {
    /// Lê o arquivo inteiro como texto UTF-8.
    fn read_to_string(&self, path: &str) -> Result<String>;

    /// Grava `contents` em `path`, criando o arquivo (e as pastas) se for preciso.
    fn write(&self, path: &str, contents: &str) -> Result<()>;

    /// Diz se existe um arquivo em `path`.
    fn exists(&self, path: &str) -> bool;
}
