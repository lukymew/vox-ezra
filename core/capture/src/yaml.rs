// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

/// Palavras que o YAML lê como booleano ou nulo.
const RESERVED: [&str; 9] = ["true", "false", "yes", "no", "on", "off", "null", "~", ""];

/// Devolve `value` pronto para ser um valor YAML de uma linha: entre aspas duplas se for preciso.
///
/// Ganham aspas os textos com caracteres que o YAML interpreta (`:`, `#`, `"`, `[`…), os que começam
/// com `-`, os que parecem número ou booleano e os que têm quebra de linha.
pub(crate) fn scalar(value: &str) -> String {
    if needs_quotes(value) {
        quoted(value)
    } else {
        value.to_string()
    }
}

fn needs_quotes(value: &str) -> bool {
    let lower = value.to_lowercase();
    RESERVED.contains(&lower.as_str())
        || value.parse::<f64>().is_ok()
        || value.starts_with('-')
        || value != value.trim()
        || !value.chars().all(is_plain)
}

fn is_plain(c: char) -> bool {
    c.is_alphanumeric() || matches!(c, ' ' | '_' | '.' | '(' | ')' | '-' | '/')
}

fn quoted(value: &str) -> String {
    let mut out = String::with_capacity(value.len() + 2);
    out.push('"');
    for c in value.chars() {
        match c {
            '"' => out.push_str("\\\""),
            '\\' => out.push_str("\\\\"),
            '\n' => out.push_str("\\n"),
            '\r' => out.push_str("\\r"),
            '\t' => out.push_str("\\t"),
            other => out.push(other),
        }
    }
    out.push('"');
    out
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn texto_simples_fica_sem_aspas() {
        assert_eq!(scalar("Ideia de projeto"), "Ideia de projeto");
        assert_eq!(scalar("Reunião (rápida)"), "Reunião (rápida)");
    }

    #[test]
    fn caracteres_especiais_ganham_aspas() {
        assert_eq!(scalar("Plano: fase 1"), "\"Plano: fase 1\"");
        assert_eq!(scalar("Aprender C#"), "\"Aprender C#\"");
        assert_eq!(scalar("Diz \"oi\""), "\"Diz \\\"oi\\\"\"");
    }

    #[test]
    fn parecidos_com_numero_ou_booleano_ganham_aspas() {
        assert_eq!(scalar("2026"), "\"2026\"");
        assert_eq!(scalar("true"), "\"true\"");
        assert_eq!(scalar("Null"), "\"Null\"");
        assert_eq!(scalar(""), "\"\"");
    }

    #[test]
    fn comeco_com_hifen_e_quebra_de_linha() {
        assert_eq!(scalar("- item"), "\"- item\"");
        assert_eq!(scalar("a\nb"), "\"a\\nb\"");
    }
}
