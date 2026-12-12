// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

use crate::render::display_title;
use crate::time::{date_utc, time_utc};
use crate::Draft;

/// Preenche um template do Obsidian com os dados de um rascunho e acrescenta o texto do rascunho no fim.
///
/// `template` é o conteúdo bruto do arquivo de template (quem chama lê o arquivo; esta função é
/// **pura** e não toca no disco). `now` é o instante da captura, em segundos Unix (UTC).
///
/// # Variáveis
///
/// | Variável | Vira |
/// |---|---|
/// | `{{date}}` | a data em UTC, `AAAA-MM-DD` |
/// | `{{time}}` | a hora em UTC, `HH:MM` |
/// | `{{title}}` | o título do rascunho (sem quebras de linha; se vazio, `Sem título AAAA-MM-DD`) |
///
/// Os nomes são exatos (minúsculas, sem espaços). Qualquer outra coisa entre `{{ }}`, incluindo
/// variáveis com formato (`{{date:YYYY-MM-DD}}`), **fica como está**. A substituição é feita uma
/// vez só: o que vier dentro do título não é interpretado de novo.
///
/// # Corpo
///
/// O texto do rascunho entra **no fim**, depois de uma linha em branco. Se o rascunho não tem texto,
/// o resultado é só o template preenchido. As etiquetas do rascunho não são usadas aqui.
///
/// # Exemplos
///
/// ```
/// use vox_capture::{render_template, Draft};
///
/// let draft = Draft {
///     title: "Reunião".to_string(),
///     body: "Pauta: voz.".to_string(),
///     tags: vec![],
/// };
/// let template = "Criada em {{date}} às {{time}}\n\n\x23 {{title}}";
/// let nota = render_template(template, &draft, 1_797_032_520);
///
/// assert_eq!(
///     nota,
///     "Criada em 2026-12-11 às 23:42\n\n\x23 Reunião\n\nPauta: voz.\n"
/// );
/// ```
pub fn render_template(template: &str, draft: &Draft, now: i64) -> String {
    let mut out = fill(template, &draft.title, now);
    let body = draft.body.replace("\r\n", "\n");
    let body = body.trim_end();
    if body.trim().is_empty() {
        return out;
    }
    let kept = out.trim_end().len();
    out.truncate(kept);
    if !out.is_empty() {
        out.push_str("\n\n");
    }
    out.push_str(body.trim_start_matches('\n'));
    out.push('\n');
    out
}

/// Troca `{{date}}`, `{{time}}` e `{{title}}` em uma passada só.
fn fill(template: &str, title: &str, now: i64) -> String {
    let mut out = String::with_capacity(template.len());
    let mut rest = template;
    while let Some(start) = rest.find("{{") {
        let after = &rest[start + 2..];
        let Some(len) = after.find("}}") else { break };
        out.push_str(&rest[..start]);
        match value(&after[..len], title, now) {
            Some(text) => out.push_str(&text),
            None => out.push_str(&rest[start..start + len + 4]),
        }
        rest = &after[len + 2..];
    }
    out.push_str(rest);
    out
}

fn value(name: &str, title: &str, now: i64) -> Option<String> {
    match name {
        "date" => Some(date_utc(now)),
        "time" => Some(time_utc(now)),
        "title" => Some(display_title(title, now)),
        _ => None,
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    const NOW: i64 = 1_797_032_520; // 2026-12-11T23:42:00Z

    fn draft(title: &str, body: &str) -> Draft {
        Draft {
            title: title.to_string(),
            body: body.to_string(),
            tags: vec![],
        }
    }

    fn render(template: &str, title: &str, body: &str) -> String {
        render_template(template, &draft(title, body), NOW)
    }

    #[test]
    fn substitui_data_hora_e_titulo() {
        let out = render("{{date}} {{time}} {{title}}", "Ideia", "");
        assert_eq!(out, "2026-12-11 23:42 Ideia");
    }

    #[test]
    fn substitui_todas_as_ocorrencias() {
        assert_eq!(
            render("{{date}} e {{date}}", "A", ""),
            "2026-12-11 e 2026-12-11"
        );
    }

    #[test]
    fn template_sem_variaveis_so_ganha_o_corpo() {
        assert_eq!(
            render("Texto fixo.", "A", "Corpo."),
            "Texto fixo.\n\nCorpo.\n"
        );
    }

    #[test]
    fn template_sem_variaveis_e_sem_corpo_fica_igual() {
        assert_eq!(render("Texto fixo.\n", "A", ""), "Texto fixo.\n");
        assert_eq!(render("Texto fixo.", "A", "  \n"), "Texto fixo.");
    }

    #[test]
    fn corpo_entra_no_fim_com_linha_em_branco() {
        let out = render(
            "---\ncriada: {{date}}\n---\n\n\x23 {{title}}\n\n\n",
            "T",
            "linha 1\r\nlinha 2\n\n",
        );
        assert_eq!(
            out,
            "---\ncriada: 2026-12-11\n---\n\n# T\n\nlinha 1\nlinha 2\n"
        );
    }

    #[test]
    fn template_vazio_devolve_so_o_corpo() {
        assert_eq!(render("", "A", "Corpo."), "Corpo.\n");
        assert_eq!(render("", "A", ""), "");
    }

    #[test]
    fn titulo_vazio_usa_o_titulo_padrao() {
        assert_eq!(render("{{title}}", "  ", ""), "Sem título 2026-12-11");
    }

    #[test]
    fn variaveis_desconhecidas_ou_com_formato_ficam_como_estao() {
        let template = "{{date:YYYY}} {{Date}} {{ date }} {{autor}} {{}}";
        assert_eq!(render(template, "A", ""), template);
    }

    #[test]
    fn chaves_sem_fechamento_ficam_como_estao() {
        assert_eq!(render("a {{date b", "A", ""), "a {{date b");
        assert_eq!(render("{{date}} {{title", "A", ""), "2026-12-11 {{title");
    }

    #[test]
    fn titulo_com_chaves_nao_e_interpretado_de_novo() {
        assert_eq!(render("{{title}}", "{{date}}", ""), "{{date}}");
    }

    #[test]
    fn mesma_entrada_mesma_saida() {
        let d = draft("A", "b");
        assert_eq!(
            render_template("{{title}}", &d, NOW),
            render_template("{{title}}", &d, NOW)
        );
    }
}
