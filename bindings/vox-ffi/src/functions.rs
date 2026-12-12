// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

//! Funções exportadas para o Kotlin. Cada uma só converte os tipos e chama o motor.

use crate::{Draft, MarkdownMeta, RenderedNote};

/// Monta a nota final a partir de um rascunho. Veja `vox_capture::render_note`.
#[uniffi::export]
pub fn render_note(draft: Draft, now: i64) -> RenderedNote {
    vox_capture::render_note(draft.into(), now).into()
}

/// Lê um texto Markdown e devolve título, etiquetas e links. Veja `vox_capture::parse_markdown`.
#[uniffi::export]
pub fn parse_markdown(content: &str) -> MarkdownMeta {
    vox_capture::parse_markdown(content).into()
}

/// Preenche um template com os dados do rascunho. Veja `vox_capture::render_template`.
#[uniffi::export]
pub fn render_template(template: &str, draft: Draft, now: i64) -> String {
    vox_capture::render_template(template, &draft.into(), now)
}

#[cfg(test)]
mod tests {
    use super::*;

    const NOW: i64 = 1_797_032_520; // 2026-12-11T23:42:00Z

    fn draft() -> Draft {
        Draft {
            title: "Reunião".to_string(),
            body: "Pauta.".to_string(),
            tags: vec!["#voz".to_string()],
        }
    }

    #[test]
    fn render_note_da_o_mesmo_resultado_que_o_motor() {
        let direto = vox_capture::render_note(draft().into(), NOW);
        let pela_ponte = render_note(draft(), NOW);
        assert_eq!(pela_ponte.path, direto.path);
        assert_eq!(pela_ponte.content, direto.content);
        assert_eq!(pela_ponte.path, "_inbox/Reunião.md");
    }

    #[test]
    fn parse_markdown_da_o_mesmo_resultado_que_o_motor() {
        let texto = "---\ntags: [voz]\n---\n\x23 Título\n[[Nota]] #ideia\n";
        let direto = vox_capture::parse_markdown(texto);
        let pela_ponte = parse_markdown(texto);
        assert_eq!(pela_ponte.title, direto.title);
        assert_eq!(pela_ponte.tags, direto.tags);
        assert_eq!(pela_ponte.links, direto.links);
        assert_eq!(pela_ponte.tags, vec!["voz", "ideia"]);
    }

    #[test]
    fn render_template_da_o_mesmo_resultado_que_o_motor() {
        let direto = vox_capture::render_template("{{title}} {{date}}", &draft().into(), NOW);
        assert_eq!(render_template("{{title}} {{date}}", draft(), NOW), direto);
        assert!(direto.starts_with("Reunião 2026-12-11"));
    }
}
