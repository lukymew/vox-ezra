# ADR 0002: Ponte UniFFI (JNA) entre o motor Rust e o app Kotlin

## Status

Aceito

## Contexto

O motor (`core/`, Rust) precisa ser chamado pelo app Android (Kotlin). Requisitos: o motor continua puro e sem dependências de FFI (para servir também a uma CLI no Termux), os tipos são seguros em tempo de compilação no Kotlin, e erros chegam como exceções normais.

Alternativas consideradas:

- **JNI escrito à mão** (crate `jni`): controle total, mas muito código repetitivo e propenso a erro, a cada função nova.
- **JSON sobre strings**: simples, mas sem tipagem no Kotlin e com custo de serialização em cada chamada.
- **UniFFI**: gera os bindings Kotlin a partir de macros no Rust.

## Decisão

Usar o **UniFFI** (macros, sem arquivo UDL), no crate separado **`bindings/vox-ffi`**.

- **Os bindings Kotlin usam JNA**, não JNI escrito à mão. O app Android precisa da dependência `net.java.dev.jna:jna` (`.aar`). O JNA não chama `JNI_OnLoad`, o que só afeta crates que precisam do contexto Android (rede, DNS); o motor não usa nada disso.
- **Workspace separado** (`bindings/Cargo.toml`). O `core/` não conhece o UniFFI. O `vox-ffi` **espelha** os tipos (`Draft`, `RenderedNote`, `MarkdownMeta`, `VoxError`) e as funções, e converte nas bordas (`From`). Nenhuma regra de negócio mora na ponte.
- **Tipos nativos, não JSON:** os tipos viram `data class` no Kotlin.
- **Erros como exceção:** `VoxError` vira `VoxException` (com `flat_error`, a `message` é o texto em português do `Display`). As funções hoje implementadas não devolvem erro; as exceções aparecem quando entrar a `FileSystem`. Um `panic!` não cruza a ponte: o UniFFI o converte em exceção.
- **Pacote Kotlin gerado:** `com.voxezra.ffi` (`bindings/vox-ffi/uniffi.toml`). Gerador: crate `bindings/uniffi-bindgen`.
- **Build para Android com `cargo-ndk`**, só para **`arm64-v8a`** (`aarch64-linux-android`) por enquanto. `armeabi-v7a` e `x86_64` ficam para quando houver demanda.
- **Novas dependências:** `uniffi 0.33` (e `uniffi` com a feature `cli` só no gerador), `cargo-ndk` (ferramenta de build) e `jna` (no app Android).

## Consequências

- **Bom:** o motor segue puro e testável; o Kotlin tem tipos checados pelo compilador; adicionar uma função é escrever uma função e a conversão.
- **Custo:** os tipos ficam duplicados (motor e ponte), e uma mudança em um campo exige mexer nos dois. Os testes de conversão em `bindings/vox-ffi` pegam o esquecimento.
- **Custo:** dois `Cargo.lock` (um por workspace) e um job de CI para cada um.
- **Limite conhecido:** o `.so` para Android só compila com o NDK, que não existe no ambiente de desenvolvimento deste repositório. A compilação para Android é validada no CI do GitHub.
- **Fora do escopo agora:** `parse_command` (ainda é stub no motor) e a `FileSystem` não são expostas pela ponte.
