# Estratégia de rustdoc

O código Rust do projeto é documentado no próprio código, com comentários de documentação. É a mesma documentação para pessoas, para o `cargo doc` e para agentes de IA: quem lê a assinatura de uma função encontra ali o que ela faz, o formato que devolve e um exemplo que roda.

## Regras

1. **`///` em tudo o que é público.** Toda função, struct, enum e trait pública leva `///` no topo. Para o crate e os módulos, use `//!` no começo do arquivo.
2. **Primeira linha curta.** Uma frase que diz o que a função faz. O detalhe vem depois, em parágrafos.
3. **Seção `# Exemplos` com doc-test.** Funções públicas do motor têm um bloco de código dentro de `# Exemplos`. Ele é compilado e executado pelo `cargo test`, então o exemplo nunca fica desatualizado.
4. **Descreva o contrato, não a implementação.** Formato de entrada e saída, unidades (por exemplo, segundos Unix em UTC), o que acontece com entrada vazia ou inválida. Diga também que a função é pura, quando for.
5. **Documente os erros.** Funções que devolvem `Result` ganham uma seção `# Erros`.

## Comandos

```
cargo doc --workspace --no-deps --open   # gera e abre a documentação
cargo test --workspace --doc             # roda só os doc-tests
```

O `cargo test --workspace` do CI já roda os doc-tests.

## Cuidados

- **Linhas que começam com `#` somem do exemplo.** Dentro de um bloco de código, o rustdoc esconde as linhas iniciadas por `# ` (é como ele oculta código de preparação). Se o texto do exemplo tem um título Markdown (`# Título`), escreva o `#` como `\x23` dentro da string, ou o doc-test falha de um jeito confuso.
- **Exemplos pequenos.** Um exemplo mostra o uso típico. Os casos de borda ficam nos testes unitários.
