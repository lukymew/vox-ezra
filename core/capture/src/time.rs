// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

/// Converte segundos Unix (UTC) em `AAAA-MM-DDTHH:MM:SSZ` (ISO 8601). Aceita datas anteriores a 1970.
pub(crate) fn iso_utc(unix_seconds: i64) -> String {
    let days = unix_seconds.div_euclid(86_400);
    let secs = unix_seconds.rem_euclid(86_400);
    let (year, month, day) = civil_from_days(days);
    format!(
        "{year:04}-{month:02}-{day:02}T{:02}:{:02}:{:02}Z",
        secs / 3600,
        secs % 3600 / 60,
        secs % 60
    )
}

/// Só a parte da data (`AAAA-MM-DD`) de [`iso_utc`].
pub(crate) fn date_utc(unix_seconds: i64) -> String {
    iso_utc(unix_seconds)[..10].to_string()
}

/// Só a hora e o minuto (`HH:MM`) de [`iso_utc`].
pub(crate) fn time_utc(unix_seconds: i64) -> String {
    iso_utc(unix_seconds)[11..16].to_string()
}

/// Dias desde 1970-01-01 para (ano, mês, dia) no calendário gregoriano (algoritmo de Howard Hinnant).
fn civil_from_days(days: i64) -> (i64, i64, i64) {
    let z = days + 719_468;
    let era = z.div_euclid(146_097);
    let doe = z.rem_euclid(146_097);
    let yoe = (doe - doe / 1460 + doe / 36_524 - doe / 146_096) / 365;
    let doy = doe - (365 * yoe + yoe / 4 - yoe / 100);
    let mp = (5 * doy + 2) / 153;
    let day = doy - (153 * mp + 2) / 5 + 1;
    let month = if mp < 10 { mp + 3 } else { mp - 9 };
    let year = yoe + era * 400 + i64::from(month <= 2);
    (year, month, day)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn epoch_e_data_conhecida() {
        assert_eq!(iso_utc(0), "1970-01-01T00:00:00Z");
        assert_eq!(iso_utc(1_797_032_520), "2026-12-11T23:42:00Z");
    }

    #[test]
    fn ano_bissexto_e_fim_de_ano() {
        assert_eq!(iso_utc(951_782_400), "2000-02-29T00:00:00Z");
        assert_eq!(iso_utc(1_767_225_599), "2025-12-31T23:59:59Z");
    }

    #[test]
    fn antes_de_1970() {
        assert_eq!(iso_utc(-1), "1969-12-31T23:59:59Z");
    }

    #[test]
    fn so_a_hora() {
        assert_eq!(time_utc(1_797_032_520), "23:42");
        assert_eq!(time_utc(0), "00:00");
    }

    #[test]
    fn so_a_data() {
        assert_eq!(date_utc(1_797_032_520), "2026-12-11");
    }
}
