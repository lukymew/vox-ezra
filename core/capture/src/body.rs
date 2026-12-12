// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

//! Leitura do corpo de uma nota: primeiro título `#`, links `[[...]]` e etiquetas `#tag`.
//! Código (blocos e inline) é ignorado.

/// O que se encontra no corpo.
#[derive(Debug, Default, PartialEq, Eq)]
pub(crate) struct Body {
    pub title: Option<String>,
    pub tags: Vec<String>,
    pub links: Vec<String>,
}

pub(crate) fn scan(text: &str) -> Body {
    let mut body = Body::default();
    let mut fence: Option<char> = None;
    for line in text.lines() {
        if in_code_block(line, &mut fence) {
            continue;
        }
        let visible = blank_inline_code(line);
        if body.title.is_none() {
            body.title = heading_one(&visible);
        }
        let masked = take_links(&visible, &mut body.links);
        take_tags(&masked, &mut body.tags);
    }
    body
}

/// Acompanha os blocos ``` e ~~~. Devolve verdadeiro para as linhas que são (ou abrem/fecham) código.
fn in_code_block(line: &str, fence: &mut Option<char>) -> bool {
    let trimmed = line.trim_start();
    let marker = ['`', '~']
        .into_iter()
        .find(|m| trimmed.starts_with(&m.to_string().repeat(3)));
    match (*fence, marker) {
        (Some(open), Some(m)) if open == m => {
            *fence = None;
            true
        }
        (None, Some(m)) => {
            *fence = Some(m);
            true
        }
        (Some(_), _) => true,
        (None, None) => false,
    }
}

/// Troca por espaços o que está entre crases (`código`), respeitando o tamanho da sequência de crases.
fn blank_inline_code(line: &str) -> String {
    let chars: Vec<char> = line.chars().collect();
    let mut out = chars.clone();
    let mut i = 0;
    while i < chars.len() {
        if chars[i] != '`' {
            i += 1;
            continue;
        }
        let open = run_len(&chars, i);
        match find_closing(&chars, i + open, open) {
            Some(end) => {
                out[i..end + open].fill(' ');
                i = end + open;
            }
            None => i += open,
        }
    }
    out.into_iter().collect()
}

fn run_len(chars: &[char], start: usize) -> usize {
    chars[start..].iter().take_while(|c| **c == '`').count()
}

fn find_closing(chars: &[char], from: usize, len: usize) -> Option<usize> {
    let mut i = from;
    while i < chars.len() {
        if chars[i] == '`' {
            let n = run_len(chars, i);
            if n == len {
                return Some(i);
            }
            i += n;
        } else {
            i += 1;
        }
    }
    None
}

/// Texto de um título de nível 1 (`# Texto`), sem a sequência de fechamento (`# Texto #`).
fn heading_one(line: &str) -> Option<String> {
    let indent = line.len() - line.trim_start_matches(' ').len();
    let rest = line[indent..].strip_prefix("# ").filter(|_| indent <= 3)?;
    let mut text = rest.trim();
    let without_hashes = text.trim_end_matches('#');
    if without_hashes.len() != text.len() && without_hashes.ends_with(char::is_whitespace) {
        text = without_hashes.trim_end();
    }
    (!text.is_empty()).then(|| text.to_string())
}

/// Extrai os alvos dos `[[...]]` (sem incorporações `![[...]]`) e devolve a linha com todos os
/// wikilinks apagados, para que o que está dentro deles não vire etiqueta.
fn take_links(line: &str, links: &mut Vec<String>) -> String {
    let mut masked = String::with_capacity(line.len());
    let mut rest = line;
    while let Some(start) = rest.find("[[") {
        let after = &rest[start + 2..];
        let Some(len) = after.find("]]").filter(|l| !after[..*l].contains('[')) else {
            masked.push_str(&rest[..start + 2]);
            rest = after;
            continue;
        };
        masked.push_str(&rest[..start]);
        masked.push(' ');
        if !rest[..start].ends_with('!') {
            push_unique(links, link_target(&after[..len]));
        }
        rest = &after[len + 2..];
    }
    masked.push_str(rest);
    masked
}

/// O alvo de um link: o texto antes de `|`, `#` ou `^`.
fn link_target(inner: &str) -> &str {
    let end = inner.find(['|', '#', '^']).unwrap_or(inner.len());
    inner[..end].trim()
}

fn take_tags(line: &str, tags: &mut Vec<String>) {
    let mut previous: Option<char> = None;
    for (i, c) in line.char_indices() {
        if c == '#' && previous.is_none_or(char::is_whitespace) {
            let tag: String = line[i + 1..]
                .chars()
                .take_while(|c| is_tag_char(*c))
                .collect();
            if tag.chars().any(|c| !c.is_numeric()) {
                push_unique(tags, &tag);
            }
        }
        previous = Some(c);
    }
}

fn is_tag_char(c: char) -> bool {
    c.is_alphanumeric() || matches!(c, '_' | '-' | '/')
}

/// Acrescenta `value` se ainda não existe (sem diferenciar maiúsculas) e não é vazio.
pub(crate) fn push_unique(list: &mut Vec<String>, value: &str) {
    if !value.is_empty()
        && !list
            .iter()
            .any(|v| v.to_lowercase() == value.to_lowercase())
    {
        list.push(value.to_string());
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn tags(text: &str) -> Vec<String> {
        scan(text).tags
    }

    fn links(text: &str) -> Vec<String> {
        scan(text).links
    }

    #[test]
    fn primeiro_titulo_de_nivel_um() {
        assert_eq!(
            scan("texto\n# Primeiro\n# Segundo\n").title.as_deref(),
            Some("Primeiro")
        );
        assert_eq!(scan("## Só nível 2\n").title, None);
        assert_eq!(
            scan("# Aprender C#\n").title.as_deref(),
            Some("Aprender C#")
        );
        assert_eq!(scan("# Fechado #\n").title.as_deref(), Some("Fechado"));
        assert_eq!(scan("#semespaco\n").title, None);
    }

    #[test]
    fn links_simples_alias_secao_e_bloco() {
        let found = links("[[A]] [[B|apelido]] [[C#Seção]] [[D^bloco]] [[ E ]]");
        assert_eq!(found, vec!["A", "B", "C", "D", "E"]);
    }

    #[test]
    fn incorporacoes_e_links_so_de_secao_nao_contam() {
        assert!(links("![[imagem.png]] [[#Seção]] [[]]").is_empty());
    }

    #[test]
    fn links_repetidos_aparecem_uma_vez() {
        assert_eq!(
            links("[[Nota]] [[nota]] [[Outra]] [[Nota#x]]"),
            vec!["Nota", "Outra"]
        );
    }

    #[test]
    fn link_incompleto_e_ignorado() {
        assert!(links("[[sem fechar").is_empty());
        assert_eq!(links("[[a [[b]]"), vec!["b"]);
    }

    #[test]
    fn etiquetas_no_corpo() {
        assert_eq!(
            tags("ideia #voz e #projeto/app, #meu-tag_1."),
            vec!["voz", "projeto/app", "meu-tag_1"]
        );
    }

    #[test]
    fn nao_sao_etiquetas() {
        assert!(tags("C# e https://x.com/#ancora e a#b e #123 e # titulo").is_empty());
        assert!(tags("[[Nota#Seção]] e [[A|#falso]]").is_empty());
    }

    #[test]
    fn etiqueta_com_numero_e_letra_vale() {
        assert_eq!(tags("#2024-plano #1984"), vec!["2024-plano"]);
    }

    #[test]
    fn etiquetas_repetidas_sem_diferenciar_caixa() {
        assert_eq!(tags("#Voz #voz #VOZ"), vec!["Voz"]);
    }

    #[test]
    fn titulo_pode_ter_etiqueta() {
        assert_eq!(scan("# Plano #voz\n").tags, vec!["voz"]);
    }

    #[test]
    fn codigo_em_bloco_e_ignorado() {
        let text = "```\n# nao\n[[nao]] #nao\n```\n~~~\n#nao\n~~~\n[[sim]] #sim\n";
        let body = scan(text);
        assert_eq!(body.title, None);
        assert_eq!(body.links, vec!["sim"]);
        assert_eq!(body.tags, vec!["sim"]);
    }

    #[test]
    fn bloco_com_marcador_diferente_nao_fecha() {
        assert!(links("```\n~~~\n[[nao]]\n").is_empty());
    }

    #[test]
    fn codigo_inline_e_ignorado() {
        let body = scan("`[[nao]] #nao` e ``a ` [[nao]]`` e [[sim]] #sim");
        assert_eq!(body.links, vec!["sim"]);
        assert_eq!(body.tags, vec!["sim"]);
    }

    #[test]
    fn crase_sem_par_nao_apaga_o_resto() {
        assert_eq!(links("uma ` crase solta [[sim]]"), vec!["sim"]);
    }
}
