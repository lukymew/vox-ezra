# Design System

Tokens extraídos de `docs/prototypes/prototipo-base.html` (CSS inline do protótipo). No app, eles estão em `android/app/src/main/java/com/voxezra/app/ui/theme/VoxTheme.kt`. Se um valor mudar, mude nos dois lugares.

O protótipo tem tema claro e escuro; o app segue o tema do sistema (a opção "Sistema" do protótipo).

## Cores

| Token do protótipo | Claro | Escuro | Papel no Compose |
|---|---|---|---|
| `--bg` | `#FBFBFA` | `#121418` | `background` (fundo da tela, barras) |
| `--surface` | `#FFFFFF` | `#1A1D23` | `surface` (cartões, listas) |
| `--surface2` | `#F1F2F4` | `#222630` | `surfaceVariant` (botão desativado, pílulas) |
| `--text` | `#171A20` | `#ECEEF2` | `onBackground` e `onSurface` |
| `--muted` | `#5B6474` | `#9AA1AE` | `onSurfaceVariant` (texto secundário, dicas) |
| `--line` | `#E5E7EB` | `#2B303A` | `outline` (bordas e divisórias de 1 dp) |
| `--accent` | `#336FDC` | `#7AA8FF` | `primary` (botão principal, cursor) |
| `--accent-ink` | `#FFFFFF` | `#0B1220` | `onPrimary` |
| `--accent-soft` | `#E8F0FD` | `#1D2A44` | `primaryContainer` |
| `--accent-text` | `#2A62C6` | `#8DB4FF` | `VoxTheme.colors.accentText` |
| `--toast-bg` | `#22262E` | `#ECEEF2` | `VoxTheme.colors.toastBackground` |
| `--toast-ink` | `#FFFFFF` | `#14171C` | `VoxTheme.colors.toastContent` |

Fora do protótipo: o protótipo não tem cor de erro. O app usa a do Material 3 (`#B3261E` no claro, `#F2B8B5` no escuro). `--scrim` e `--shadow` (camadas e menus) ainda não são usados.

## Tipografia

Protótipo: `Inter, system-ui, -apple-system, "Segoe UI", Roboto, ...`. O app **não embute a Inter** (seria um arquivo de fonte novo no app) e usa a fonte padrão do sistema (Roboto no Android). Trocar é uma decisão futura.

| Uso | Tamanho / linha | Peso | Estilo no Compose |
|---|---|---|---|
| Título da barra de topo | 17 / 24 | 600 | `titleMedium` |
| Campo de texto grande (`.field`) | 17 / 1,6 (27) | 400 | `bodyLarge` |
| Botão | 15 | 600 | `labelLarge` |
| Texto de apoio, item de lista | 15 / 22 | 400 | `bodyMedium` |
| Meta, descrição curta | 13 / 18 | 400 | `bodySmall` |
| Chips, pílulas | 14 / 20 | 400 | `labelMedium` |
| Título de seção (`.st`) | 12, espaçamento 0,06 em, caixa alta | 600 | `labelSmall` |

## Formas e medidas (dp)

| Token | Valor |
|---|---|
| `--r` (raio de cartões, botões, listas) | 12 |
| Pílula (chips, toast, `.tmpl`) | totalmente arredondada |
| Barra de topo | altura 48 |
| Barra inferior | altura 56, linha de 1 no topo |
| Botão | altura 40, padding horizontal 16, largura mínima 104 |
| Botão de ícone | 44 |
| Padding do campo de texto | 20 (horizontal) × 16 (vertical) |
| Padding da tela e das listas | 16 |
| Espaço entre seções | 28 |
| Padding de cartão | 16 |
| Borda | 1 |
| Toast | 76 acima da base, padding 16 × 10 |

## Movimento

Transições de 180 ms (`--t`) com `cubic-bezier(.2,.8,.2,1)`; o protótipo respeita `prefers-reduced-motion`. No app, só o aviso "Nota salva" anima (aparece e some). O resto é para quando os gestos existirem.

## O que a tela de captura do app já usa

- Barra de topo com o título e, à direita, a pílula `Vault: <nome>` (toque para trocar a pasta).
- Título, texto e etiquetas como campos sem moldura, no estilo `.field`.
- Barra inferior com o botão primário "Gerar nota" à direita; desativado e cinza com o campo vazio; spinner enquanto grava.
- Aviso "Nota salva" em pílula; cartão tracejado quando falta escolher a pasta; cartão da última nota salva.

## O que o protótipo tem e o app ainda não

Gestos (deslizar), telas Hoje, Explorar, Editor e Configurações, gaveta de notas recentes, seletor de template, chips de comando, paleta de comandos, botão de IA, tema claro/escuro manual. A tela de captura do protótipo tem uma caixa de texto única; o app mantém título, texto e etiquetas separados porque é isso que o motor recebe.

Observação: o texto do protótipo está em português de Portugal ("Guardar", "Escreve aqui..."); o app usa português do Brasil ("Gerar nota", "Escreva aqui...").
