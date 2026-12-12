// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

use std::fmt;

use serde::{Deserialize, Serialize};

/// Erro comum a todos os crates do motor. É serializável para poder atravessar a ponte para o Kotlin.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub enum VoxError {
    /// O arquivo ou recurso pedido não existe.
    NotFound(String),
    /// Falha de leitura ou escrita.
    Io(String),
    /// A entrada recebida não é válida.
    InvalidInput(String),
    /// A operação ainda não existe ou não é suportada.
    Unsupported(String),
}

/// Resultado padrão do motor.
pub type Result<T> = std::result::Result<T, VoxError>;

impl fmt::Display for VoxError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            VoxError::NotFound(what) => write!(f, "não encontrado: {what}"),
            VoxError::Io(what) => write!(f, "erro de leitura ou escrita: {what}"),
            VoxError::InvalidInput(what) => write!(f, "entrada inválida: {what}"),
            VoxError::Unsupported(what) => write!(f, "não suportado: {what}"),
        }
    }
}

impl std::error::Error for VoxError {}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn mensagem_do_erro_e_legivel() {
        let erro = VoxError::NotFound("_inbox/ideia.md".to_string());
        assert_eq!(erro.to_string(), "não encontrado: _inbox/ideia.md");
    }

    #[test]
    fn erro_sobrevive_a_serializacao() {
        let erro = VoxError::InvalidInput("título vazio".to_string());
        let json = serde_json::to_string(&erro).unwrap();
        assert_eq!(serde_json::from_str::<VoxError>(&json).unwrap(), erro);
    }
}
