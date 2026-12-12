# Arquitetura do Vox Ezra

Este documento descreve como o Vox Ezra é organizado e por quê. Cada seção abaixo é um esqueleto a ser preenchido conforme o código existir. Decisões importantes ficam registradas em [ADR/](ADR/).

# Visão Geral

*(a preencher)*

# O Motor (Rust)

*(a preencher)*

# A UI (Kotlin)

App Android em Jetpack Compose, no diretório `android/`. A UI só conhece a interface `CaptureEngine`; a biblioteca nativa é carregada fora da thread principal e uma falha vira uma tela de erro, não um travamento. Detalhes em [ADR 0003](ADR/0003-android-app-stack.md).

A gravação no vault fica toda no Kotlin (pacote `vault`): o motor devolve o caminho relativo e o texto, e o app escolhe um nome livre e grava via SAF. Detalhes em [ADR 0004](ADR/0004-gravacao-no-vault-com-saf.md).

*(o restante a preencher)*

# A Ponte (JNI)

O motor é chamado pelo Kotlin por uma ponte UniFFI (que usa JNA por baixo), no crate `bindings/vox-ffi`, em um workspace separado do `core/`. Detalhes e motivos em [ADR 0002](ADR/0002-uniffi-bridge.md).

A gravação no vault fica toda no Kotlin (pacote `vault`): o motor devolve o caminho relativo e o texto, e o app escolhe um nome livre e grava via SAF. Detalhes em [ADR 0004](ADR/0004-gravacao-no-vault-com-saf.md).

*(o restante a preencher)*

# Integração com Termux

*(a preencher)*
