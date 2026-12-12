# Arquitetura do Vox Ezra

Este documento descreve como o Vox Ezra é organizado e por quê. Cada seção abaixo é um esqueleto a ser preenchido conforme o código existir. Decisões importantes ficam registradas em [ADR/](ADR/).

# Visão Geral

*(a preencher)*

# O Motor (Rust)

*(a preencher)*

# A UI (Kotlin)

*(a preencher)*

# A Ponte (JNI)

O motor é chamado pelo Kotlin por uma ponte UniFFI (que usa JNA por baixo), no crate `bindings/vox-ffi`, em um workspace separado do `core/`. Detalhes e motivos em [ADR 0002](ADR/0002-uniffi-bridge.md).

*(o restante a preencher)*

# Integração com Termux

*(a preencher)*
