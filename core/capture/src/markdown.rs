// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

use crate::body::{push_unique, scan};
use crate::frontmatter::{parse, split};
use crate::MarkdownMeta;

/// Lê o texto de uma nota Markdown e devolve o título, as etiquetas e os links.
///
/// A função é **pura**: só olha o texto recebido. Como não conhece o nome do arquivo, quando a nota
/// não tem título quem chamou usa o nome do arquivo.
///
/// # Regras
///
/// - **`title`**: o campo `title` do frontmatter; se não houver, o primeiro título de nível 1
///   (`# Título`) do corpo; senão, `None`.
/// - **`tags`**: as do frontmatter (`tags` ou `tag`, em lista de bloco, lista inline `[a, b]` ou
///   texto `a, b`) e as `#tag` do corpo. Sem o `#`, sem repetição (sem diferenciar maiúsculas) e com
///   a caixa da primeira ocorrência. Uma `#tag` só vale no começo do texto ou depois de espaço, e
///   precisa ter ao menos um caractere que não seja número (então `#123`, `C#` e `[[Nota#Seção]]`
///   não são etiquetas). Etiquetas aninhadas (`projeto/app`) ficam inteiras.
/// - **`links`**: o alvo de cada `[[...]]`, ou seja, o texto antes de `|`, `#` ou `^`. Incorporações
///   (`![[imagem.png]]`) e links só de seção (`[[#Seção]]`) não contam. Sem repetição.
/// - O frontmatter só existe se o texto **começar** com `---` e houver uma linha de fechamento.
///   Só `title` e `tags` são lidos, sem biblioteca de YAML; o resto é ignorado.
/// - Blocos de código (```` ``` ```` e `~~~`) e código inline são ignorados.
///
/// # Exemplos
///
/// ```
/// use vox_capture::parse_markdown;
///
/// let texto = "---\n\
///              tags: [voz]\n\
///              ---\n\
///              \x23 Ideia de app\n\
///              \n\
///              Veja [[Gravador|o gravador]] e #produto/mvp.\n";
/// let meta = parse_markdown(texto);
///
/// assert_eq!(meta.title.as_deref(), Some("Ideia de app"));
/// assert_eq!(meta.tags, vec!["voz", "produto/mvp"]);
/// assert_eq!(meta.links, vec!["Gravador"]);
/// ```
pub fn parse_markdown(content: &str) -> MarkdownMeta {
    let (lines, text) = split(content);
    let front = lines.map(|l| parse(&l)).unwrap_or_default();
    let body = scan(text);
    let mut tags = Vec::new();
    for tag in front.tags.iter().chain(&body.tags) {
        push_unique(&mut tags, tag);
    }
    MarkdownMeta {
        title: front.title.or(body.title),
        tags,
        links: body.links,
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn titulo_do_frontmatter_vence_o_do_corpo() {
        let meta = parse_markdown("---\ntitle: Do frontmatter\n---\n# Do corpo\n");
        assert_eq!(meta.title.as_deref(), Some("Do frontmatter"));
    }

    #[test]
    fn sem_titulo_algum_devolve_none() {
        assert_eq!(parse_markdown("só texto\n").title, None);
        assert_eq!(parse_markdown("").title, None);
    }

    #[test]
    fn titulo_vazio_no_frontmatter_cai_no_corpo() {
        let meta = parse_markdown("---\ntitle:\n---\n# Corpo\n");
        assert_eq!(meta.title.as_deref(), Some("Corpo"));
    }

    #[test]
    fn etiquetas_do_frontmatter_e_do_corpo_sem_repetir() {
        let meta = parse_markdown("---\ntags:\n  - voz\n  - Ideia\n---\ntexto #ideia #novo\n");
        assert_eq!(meta.tags, vec!["voz", "Ideia", "novo"]);
    }

    #[test]
    fn links_do_frontmatter_nao_contam() {
        let meta = parse_markdown("---\nrelacionada: \"[[Fora]]\"\n---\n[[Dentro]]\n");
        assert_eq!(meta.links, vec!["Dentro"]);
    }

    #[test]
    fn frontmatter_nao_fechado_vira_corpo() {
        let meta = parse_markdown("---\ntitle: A\n# Corpo\n[[x]]\n");
        assert_eq!(meta.title.as_deref(), Some("Corpo"));
        assert_eq!(meta.links, vec!["x"]);
    }

    #[test]
    fn linha_com_tres_hifens_no_meio_nao_e_frontmatter() {
        let meta = parse_markdown("# A\n---\ntitle: B\n---\n");
        assert_eq!(meta.title.as_deref(), Some("A"));
    }

    #[test]
    fn nota_do_obsidian_completa() {
        let texto = "\u{feff}---\r\ntitle: Reunião\r\ntags: [trabalho, reuniao]\r\n---\r\n\r\n# Outro título\r\n\r\nFalar com [[Ana]] sobre `#codigo` e #urgente.\r\n\r\n```rust\r\n// [[nao]]\r\n```\r\n";
        let meta = parse_markdown(texto);
        assert_eq!(meta.title.as_deref(), Some("Reunião"));
        assert_eq!(meta.tags, vec!["trabalho", "reuniao", "urgente"]);
        assert_eq!(meta.links, vec!["Ana"]);
    }

    #[test]
    fn mesma_entrada_mesma_saida() {
        let texto = "# A\n#b [[c]]\n";
        assert_eq!(parse_markdown(texto), parse_markdown(texto));
    }
}
