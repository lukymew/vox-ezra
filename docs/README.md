# Documentação do Vox Ezra

Índice de tudo o que está em `docs/`. Quando criar um documento novo, liste-o aqui.

| Documento | Descrição |
|---|---|
| [ARCHITECTURE.md](ARCHITECTURE.md) | Visão geral do sistema: motor Rust, UI Kotlin, ponte JNI e integração com o Termux. |
| [ROADMAP.md](ROADMAP.md) | Visão por versões: MVP, v1 e v2, e as decisões de produto do MVP. |
| [ADR/](ADR/) | Decisões arquiteturais (Architecture Decision Records), uma por arquivo, numeradas. |
| [ADR/0001-use-rust-workspace.md](ADR/0001-use-rust-workspace.md) | Por que o motor é um workspace Rust com vários crates. |
| [ADR/0002-uniffi-bridge.md](ADR/0002-uniffi-bridge.md) | Por que a ponte Rust-Kotlin usa UniFFI (JNA), em crate separado, só `arm64-v8a`. |
| [ADR/0003-android-app-stack.md](ADR/0003-android-app-stack.md) | Compose, minSdk 26, JNA, só `arm64-v8a` e como a biblioteca nativa é carregada sem derrubar o app. |
| [ADR/0004-gravacao-no-vault-com-saf.md](ADR/0004-gravacao-no-vault-com-saf.md) | Escolha da pasta do vault (SAF), gravação em `_inbox/` e regra de nome sem sobrescrever. |
| [guides/](guides/) | Guias para quem desenvolve o projeto. |
| [guides/getting-started.md](guides/getting-started.md) | Como preparar o ambiente e rodar o projeto pela primeira vez. |
| [guides/testing-strategy.md](guides/testing-strategy.md) | Como e o que testamos em cada camada. |
| [guides/troubleshooting.md](guides/troubleshooting.md) | Erros conhecidos, causa e solução. |
| [guides/rustdoc-strategy.md](guides/rustdoc-strategy.md) | Como documentar o código Rust com `///` e doc-tests. |
| [guides/android-device-test.md](guides/android-device-test.md) | Como instalar o APK de debug e o que conferir no celular. |
| [guides/design-system.md](guides/design-system.md) | Cores, tipografia, raios e medidas extraídos do protótipo visual. |
| [prototypes/prototipo-base.html](prototypes/prototipo-base.html) | Protótipo visual clicável (abra no navegador). Referência de design, não é código do app. |
