// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

//! Motor de captura do Vox Ezra: formatação de notas, leitura de Markdown e templates.
//!
//! Todas as funções são **puras e sem estado**: o resultado depende só dos argumentos (até a hora
//! entra como argumento). Isso facilita testar e permite criar uma CLI para o Termux no futuro.
//!
//! **Estado:** `render_note` está implementada. As outras três funções ainda são stubs.

mod render;
mod time;
mod types;
mod yaml;

pub use render::render_note;
pub use types::{Draft, MarkdownMeta, ParsedCommand, RenderedNote};

/// Lê um texto Markdown e devolve o que o motor precisa saber dele (título, etiquetas, links).
pub fn parse_markdown(content: &str) -> MarkdownMeta {
    let _ = content;
    MarkdownMeta::default()
}

/// Preenche o template `template_id` com `vars`, um objeto JSON com os valores das variáveis.
pub fn render_template(template_id: &str, vars: &str) -> String {
    let _ = (template_id, vars);
    String::new()
}

/// Interpreta um texto digitado ou ditado como comando (por exemplo, "nova nota ideia").
pub fn parse_command(text: &str) -> ParsedCommand {
    let _ = text;
    ParsedCommand::default()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn stubs_restantes_devolvem_valores_vazios() {
        assert_eq!(parse_markdown("# Título"), MarkdownMeta::default());
        assert_eq!(render_template("diario", "{}"), "");
        assert_eq!(parse_command("nova nota"), ParsedCommand::default());
    }

    #[test]
    fn rascunho_sobrevive_a_serializacao() {
        let draft = Draft {
            title: "Ideia".to_string(),
            body: "Texto da ideia".to_string(),
            tags: vec!["voz".to_string()],
        };
        let json = serde_json::to_string(&draft).unwrap();
        assert_eq!(serde_json::from_str::<Draft>(&json).unwrap(), draft);
    }
}
