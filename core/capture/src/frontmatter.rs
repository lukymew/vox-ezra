// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

//! Leitura do frontmatter YAML de uma nota, só no que o motor precisa: `title` e `tags`.
//!
//! Não usa biblioteca de YAML (as disponíveis são pesadas ou descontinuadas). YAML mais complexo
//! que o suportado é ignorado em silêncio.

/// O que se lê do frontmatter.
#[derive(Debug, Default, PartialEq, Eq)]
pub(crate) struct FrontMatter {
    pub title: Option<String>,
    pub tags: Vec<String>,
}

/// Separa o frontmatter do corpo. Só existe se o texto **começar** com `---` e houver uma linha de
/// fechamento (`---` ou `...`). Devolve as linhas do frontmatter e o resto do texto.
pub(crate) fn split(content: &str) -> (Option<Vec<&str>>, &str) {
    let text = content.strip_prefix('\u{feff}').unwrap_or(content);
    let mut lines = text.split_inclusive('\n');
    match lines.next() {
        Some(first) if first.trim_end() == "---" => {}
        _ => return (None, text),
    }
    let mut offset = text.split_inclusive('\n').next().map_or(0, str::len);
    let mut inner = Vec::new();
    for line in lines {
        offset += line.len();
        let bare = line.trim_end();
        if bare == "---" || bare == "..." {
            return (Some(inner), &text[offset..]);
        }
        inner.push(bare);
    }
    (None, text)
}

/// Lê `title` e `tags` (ou `tag`) das linhas do frontmatter.
pub(crate) fn parse(lines: &[&str]) -> FrontMatter {
    let mut meta = FrontMatter::default();
    let mut i = 0;
    while i < lines.len() {
        let line = lines[i];
        i += 1;
        let Some((key, value)) = top_level_pair(line) else {
            continue;
        };
        match key.as_str() {
            "title" if meta.title.is_none() => {
                meta.title = Some(unquote(value)).filter(|t| !t.is_empty());
            }
            "tags" | "tag" => {
                let (tags, used) = tag_values(value, &lines[i..]);
                meta.tags.extend(tags);
                i += used;
            }
            _ => {}
        }
    }
    meta
}

/// `chave: valor` na raiz (sem recuo). A chave vem em minúsculas.
fn top_level_pair(line: &str) -> Option<(String, &str)> {
    if line.starts_with([' ', '\t', '-', '#']) {
        return None;
    }
    let (key, value) = line.split_once(':')?;
    Some((key.trim().to_lowercase(), value.trim()))
}

/// Etiquetas de um campo `tags`. Devolve também quantas linhas seguintes foram consumidas (lista em bloco).
fn tag_values(value: &str, next: &[&str]) -> (Vec<String>, usize) {
    if value.is_empty() {
        let items: Vec<&str> = next.iter().map_while(|l| list_item(l)).collect();
        let used = items.len();
        return (clean(items.into_iter().map(unquote)), used);
    }
    let inner = value
        .strip_prefix('[')
        .and_then(|v| v.strip_suffix(']'))
        .unwrap_or(value);
    let parts: Vec<&str> = if inner.contains(',') {
        inner.split(',').collect()
    } else {
        inner.split_whitespace().collect()
    };
    (clean(parts.into_iter().map(unquote)), 0)
}

/// Texto de um item `- valor` de lista em bloco.
fn list_item(line: &str) -> Option<&str> {
    let rest = line.trim_start().strip_prefix('-')?;
    (rest.is_empty() || rest.starts_with(' ')).then(|| rest.trim())
}

fn clean(items: impl Iterator<Item = String>) -> Vec<String> {
    items
        .map(|t| t.trim_start_matches('#').trim().to_string())
        .filter(|t| !t.is_empty())
        .collect()
}

/// Tira as aspas de um valor YAML (`"..."` com escapes `\"` e `\\`, ou `'...'` com `''`).
fn unquote(value: &str) -> String {
    let value = value.trim();
    let quote = match value.chars().next() {
        Some(q @ ('"' | '\'')) if value.len() >= 2 && value.ends_with(q) => q,
        _ => return value.to_string(),
    };
    let inner = &value[1..value.len() - 1];
    if quote == '"' {
        inner.replace("\\\"", "\"").replace("\\\\", "\\")
    } else {
        inner.replace("''", "'")
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn read(text: &str) -> FrontMatter {
        let (lines, _) = split(text);
        parse(&lines.expect("tem frontmatter"))
    }

    #[test]
    fn separa_frontmatter_e_corpo() {
        let (lines, body) = split("---\ntitle: A\n---\ncorpo\n");
        assert_eq!(lines, Some(vec!["title: A"]));
        assert_eq!(body, "corpo\n");
    }

    #[test]
    fn aceita_crlf_bom_e_reticencias() {
        let (lines, body) = split("\u{feff}---\r\ntitle: A\r\n...\r\ncorpo");
        assert_eq!(lines, Some(vec!["title: A"]));
        assert_eq!(body, "corpo");
    }

    #[test]
    fn sem_fechamento_ou_fora_do_comeco_nao_e_frontmatter() {
        assert_eq!(split("---\ntitle: A\ncorpo").0, None);
        assert_eq!(split("\n---\ntitle: A\n---\n").0, None);
        assert_eq!(split("texto\n---\nx\n---\n").0, None);
    }

    #[test]
    fn titulo_com_e_sem_aspas() {
        assert_eq!(
            read("---\ntitle: Minha nota\n---\n").title.as_deref(),
            Some("Minha nota")
        );
        assert_eq!(
            read("---\ntitle: \"Plano: fase 1\"\n---\n")
                .title
                .as_deref(),
            Some("Plano: fase 1")
        );
        assert_eq!(
            read("---\ntitle: 'Não'\n---\n").title.as_deref(),
            Some("Não")
        );
        assert_eq!(read("---\ntitle:\n---\n").title, None);
    }

    #[test]
    fn etiquetas_em_lista_de_bloco() {
        let meta = read("---\ntags:\n  - voz\n  - \"#ideia\"\ntitle: A\n---\n");
        assert_eq!(meta.tags, vec!["voz", "ideia"]);
        assert_eq!(meta.title.as_deref(), Some("A"));
    }

    #[test]
    fn etiquetas_em_lista_inline_e_texto() {
        assert_eq!(
            read("---\ntags: [voz, ideia]\n---\n").tags,
            vec!["voz", "ideia"]
        );
        assert_eq!(
            read("---\ntags: voz, ideia\n---\n").tags,
            vec!["voz", "ideia"]
        );
        assert_eq!(
            read("---\ntags: voz ideia\n---\n").tags,
            vec!["voz", "ideia"]
        );
        assert_eq!(read("---\ntag: unica\n---\n").tags, vec!["unica"]);
    }

    #[test]
    fn chaves_desconhecidas_e_yaml_aninhado_sao_ignorados() {
        let meta = read("---\nautor:\n  nome: X\n  tags: nao\naliases: [a]\n---\n");
        assert_eq!(meta, FrontMatter::default());
    }
}
