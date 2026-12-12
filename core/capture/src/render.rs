// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

use crate::time::{date_utc, iso_utc};
use crate::yaml::scalar;
use crate::{Draft, RenderedNote};

/// Pasta onde as notas novas são criadas.
const INBOX: &str = "_inbox";
/// Caracteres que não podem aparecer no nome de um arquivo (e `# ^ [ ]`, que quebram links do Obsidian).
const FORBIDDEN: &str = "\\/:*?\"<>|#^[]";
/// Tamanho máximo do nome do arquivo, sem a extensão, em caracteres.
const MAX_NAME_CHARS: usize = 100;

/// Monta a nota final a partir de um rascunho: caminho, frontmatter YAML e corpo em Markdown.
///
/// `now` é o instante da captura, em segundos Unix (UTC). A função é **pura**: a mesma entrada dá
/// sempre a mesma saída, e nada é lido nem gravado.
///
/// # Formato
///
/// - `path`: `_inbox/<título>.md`, sem os caracteres proibidos em nomes de arquivo
///   (`\ / : * ? " < > | # ^ [ ]`) e com no máximo 100 caracteres no nome. Título vazio vira
///   `Sem título AAAA-MM-DD`.
/// - Frontmatter com `title`, `created` (ISO 8601 em UTC) e `tags`. O campo `tags` só aparece se
///   sobrar alguma etiqueta depois da limpeza (sem `#`, sem repetidas, sem vazias, espaços viram `-`).
/// - Valores com `:`, `#`, aspas e afins ganham aspas no YAML.
/// - Corpo: `# Título` e depois o texto do rascunho, terminado por uma única quebra de linha.
///
/// # Exemplos
///
/// ```
/// use vox_capture::{render_note, Draft};
///
/// let draft = Draft {
///     title: "Ideia de app".to_string(),
///     body: "Gravar a voz e virar nota.".to_string(),
///     tags: vec!["#voz".to_string(), "ideia".to_string()],
/// };
/// let note = render_note(draft, 1_797_032_520);
///
/// assert_eq!(note.path, "_inbox/Ideia de app.md");
/// assert_eq!(
///     note.content,
///     "---\n\
///      title: Ideia de app\n\
///      created: 2026-12-11T23:42:00Z\n\
///      tags:\n\
///      \x20 - voz\n\
///      \x20 - ideia\n\
///      ---\n\
///      \n\
///      \x23 Ideia de app\n\
///      \n\
///      Gravar a voz e virar nota.\n"
/// );
/// ```
pub fn render_note(draft: Draft, now: i64) -> RenderedNote {
    let title = display_title(&draft.title, now);
    RenderedNote {
        path: format!("{INBOX}/{}.md", file_name(&draft.title, now)),
        content: content(&title, &draft, now),
    }
}

fn content(title: &str, draft: &Draft, now: i64) -> String {
    let mut out = String::from("---\n");
    out.push_str(&format!("title: {}\n", scalar(title)));
    out.push_str(&format!("created: {}\n", iso_utc(now)));
    let tags = clean_tags(&draft.tags);
    if !tags.is_empty() {
        out.push_str("tags:\n");
        for tag in tags {
            out.push_str(&format!("  - {}\n", scalar(&tag)));
        }
    }
    out.push_str("---\n\n");
    out.push_str(&format!("# {title}\n"));
    let body = draft.body.replace("\r\n", "\n");
    let body = body.trim_end();
    if !body.trim().is_empty() {
        out.push_str(&format!("\n{body}\n"));
    }
    out
}

/// O título como aparece na nota: sem quebras de linha e, se vazio, o título padrão.
pub(crate) fn display_title(title: &str, now: i64) -> String {
    let single_line: String = title
        .chars()
        .map(|c| if c.is_control() { ' ' } else { c })
        .collect();
    let trimmed = single_line.trim();
    if trimmed.is_empty() {
        default_title(now)
    } else {
        trimmed.to_string()
    }
}

fn default_title(now: i64) -> String {
    format!("Sem título {}", date_utc(now))
}

fn file_name(title: &str, now: i64) -> String {
    let cleaned: String = title
        .chars()
        .filter(|c| !FORBIDDEN.contains(*c) && !c.is_control())
        .take(MAX_NAME_CHARS)
        .collect();
    let cleaned = cleaned.trim().trim_end_matches('.').trim();
    if cleaned.is_empty() {
        default_title(now)
    } else {
        cleaned.to_string()
    }
}

/// Tira `#`, espaços nas pontas e repetições (sem diferenciar maiúsculas); espaços internos viram `-`.
fn clean_tags(tags: &[String]) -> Vec<String> {
    let mut seen: Vec<String> = Vec::new();
    let mut result = Vec::new();
    for raw in tags {
        let tag = raw
            .trim_start_matches(|c: char| c == '#' || c.is_whitespace())
            .split_whitespace()
            .collect::<Vec<_>>()
            .join("-");
        if tag.is_empty() || seen.contains(&tag.to_lowercase()) {
            continue;
        }
        seen.push(tag.to_lowercase());
        result.push(tag);
    }
    result
}

#[cfg(test)]
mod tests {
    use super::*;

    const NOW: i64 = 1_797_032_520; // 2026-12-11T23:42:00Z

    fn draft(title: &str, body: &str, tags: &[&str]) -> Draft {
        Draft {
            title: title.to_string(),
            body: body.to_string(),
            tags: tags.iter().map(|t| t.to_string()).collect(),
        }
    }

    #[test]
    fn nota_completa() {
        let note = render_note(draft("Ideia", "Texto.", &["voz"]), NOW);
        assert_eq!(note.path, "_inbox/Ideia.md");
        assert_eq!(
            note.content,
            "---\ntitle: Ideia\ncreated: 2026-12-11T23:42:00Z\ntags:\n  - voz\n---\n\n# Ideia\n\nTexto.\n"
        );
    }

    #[test]
    fn sem_etiquetas_omite_o_campo() {
        let note = render_note(draft("Ideia", "Texto.", &[]), NOW);
        assert!(!note.content.contains("tags"));
    }

    #[test]
    fn etiquetas_sao_limpas() {
        let tags = ["#voz", "  Voz ", "##ideia", "", "   ", "meu projeto"];
        let note = render_note(draft("A", "", &tags), NOW);
        assert!(note
            .content
            .contains("tags:\n  - voz\n  - ideia\n  - meu-projeto\n---"));
    }

    #[test]
    fn corpo_vazio_so_tem_o_titulo() {
        let note = render_note(draft("Ideia", "  \n\n", &[]), NOW);
        assert!(note.content.ends_with("---\n\n# Ideia\n"));
    }

    #[test]
    fn corpo_termina_com_uma_unica_quebra_de_linha() {
        let note = render_note(draft("A", "linha 1\r\nlinha 2\n\n\n", &[]), NOW);
        assert!(note.content.ends_with("\n\nlinha 1\nlinha 2\n"));
    }

    #[test]
    fn titulo_vazio_vira_titulo_padrao() {
        let note = render_note(draft("   ", "x", &[]), NOW);
        assert_eq!(note.path, "_inbox/Sem título 2026-12-11.md");
        assert!(note.content.contains("title: Sem título 2026-12-11\n"));
        assert!(note.content.contains("# Sem título 2026-12-11\n"));
    }

    #[test]
    fn caracteres_proibidos_saem_do_nome_mas_nao_do_titulo() {
        let note = render_note(draft("Plano: fase 1/2?", "", &[]), NOW);
        assert_eq!(note.path, "_inbox/Plano fase 12.md");
        assert!(note.content.contains("title: \"Plano: fase 1/2?\"\n"));
        assert!(note.content.contains("# Plano: fase 1/2?\n"));
    }

    #[test]
    fn titulo_so_com_proibidos_usa_nome_padrao() {
        let note = render_note(draft("///", "", &[]), NOW);
        assert_eq!(note.path, "_inbox/Sem título 2026-12-11.md");
    }

    #[test]
    fn nome_nao_termina_em_ponto_e_tem_limite() {
        assert_eq!(
            render_note(draft("Fim...", "", &[]), NOW).path,
            "_inbox/Fim.md"
        );
        let longo = "a".repeat(300);
        let path = render_note(draft(&longo, "", &[]), NOW).path;
        assert_eq!(path.chars().count(), "_inbox/.md".len() + MAX_NAME_CHARS);
    }

    #[test]
    fn titulo_com_quebra_de_linha_vira_uma_linha() {
        let note = render_note(draft("Linha 1\nLinha 2", "", &[]), NOW);
        assert!(note.content.contains("title: Linha 1 Linha 2\n"));
    }

    #[test]
    fn mesma_entrada_mesma_saida() {
        let d = draft("A", "b", &["c"]);
        assert_eq!(render_note(d.clone(), NOW), render_note(d, NOW));
    }
}
