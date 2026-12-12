# Roadmap do Vox Ezra

Visão por versões. Ela guia as decisões de arquitetura, mas só o MVP está em construção.

**Decisões de produto vigentes no MVP:**
- O app **não exibe Markdown renderizado**. Ele captura e grava notas.
- A integração com o vault é só **leitura de metadados** e **escrita na pasta de entrada** (`_inbox/`).

## MVP (atual)

- Captura rápida de notas.
- O motor monta o arquivo da nota (caminho, frontmatter e corpo) a partir de um rascunho. O app não renderiza Markdown visualmente.
- Comandos.
- Integração UniFFI entre o motor Rust e o app Kotlin.

## v1 (futuro)

- Tela de Estudo: flashcards com repetição espaçada (SM-2) e Active Recall com voz.
- Journal (diário) com IA: prompts de reflexão.
- Leitura de templates e de etiquetas do vault.

## v2 (longo prazo)

- Integração com o Termux e uma CLI.
- RAG no notebook (servidor local).
- Automações.
