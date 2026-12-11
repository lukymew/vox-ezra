# Vox Ezra

Captura de notas por voz e texto, pensada como complemento do Obsidian. O app Android (Kotlin) cuida da interface; um motor em Rust cuida da lógica de captura: formatar notas, ler Markdown e aplicar templates.

> **Estado:** estrutura inicial. O repositório tem só a casca do projeto e a documentação. Ainda não há lógica de negócio.

O projeto anterior está em [vox-ezra-archive](https://github.com/lukymew/vox-ezra-archive) (somente leitura). Este repositório recomeça do zero na parte de código.

## Diretrizes arquiteturais

### 1. Motor em Rust, interface em Kotlin
O motor e a interface são separados com rigor. O Rust não sabe nada de Android. O Kotlin não implementa regra de captura: chama o motor.

### 2. Workspace Rust com vários crates independentes
O motor não é um crate único. É um workspace em `core/`, com crates pequenos e isolados:

| Crate | Papel | Estado |
|---|---|---|
| `core/shared` | Traits comuns (por exemplo `FileSystem`) e tipos globais | MVP |
| `core/capture` | Parsing de Markdown, formatação de notas e templates | MVP |
| `core/voice` | Transcrição de voz | Futuro, isolado |
| `core/search` | Busca rápida | Futuro, isolado |
| `core/termux_bridge` | Integração com o ambiente Termux | Futuro |

**Regra de ouro:** se `core/capture` ficar grande demais, ele é dividido em sub-crates. Nenhum crate novo entra no workspace antes de existir.

### 3. Funções puras e sem estado
As funções do motor são puras e stateless: recebem entrada, devolvem saída, sem estado global nem acesso direto a arquivos (o acesso passa pelas traits de `core/shared`). Isso facilita testar e permite, no futuro, criar uma CLI em Rust sem reescrever nada.

### 4. Integração futura com o Termux
No futuro, o app enviará comandos ao Termux pelo Intent `RUN_COMMAND`. A arquitetura já prevê isso: com funções puras, a mesma lógica serve ao app (via ponte JNI/UniFFI) e a uma CLI chamada pelo Termux.

### 5. O que não aproveitar do projeto antigo
Não vêm do antigo: `redb`, `tantivy`, o sistema de plugins e a interface antiga. O novo motor é focado, só formatação e templates. O que mais for útil do antigo é trazido sob demanda, uma peça de cada vez.

## Estrutura de pastas

```
vox-ezra/
├── .github/workflows/   CI/CD
├── android/             App Android (Kotlin)
│   └── app/src/main/java/com/voxezra/
├── bindings/            Ponte JNI via UniFFI
├── core/                Workspace Rust
│   ├── Cargo.toml       Raiz do workspace
│   ├── shared/          Traits e tipos comuns
│   └── capture/         Motor de captura
├── docs/                Documentação e protótipo HTML
└── README.md
```

## Documentação

Tudo está indexado em [docs/README.md](docs/README.md): [arquitetura](docs/ARCHITECTURE.md), [decisões (ADR)](docs/ADR/) e [guias](docs/guides/).

## Licença

[Mozilla Public License 2.0](LICENSE) (MPL 2.0), a mesma do projeto anterior. Todo arquivo de código leva o cabeçalho padrão da MPL.
