# Testar o app no celular

O APK de debug sai do CI (workflow "App Android", artefato `vox-ezra-debug-apk`). No Termux:

```
ID=$(gh run list --workflow "App Android" --branch main --limit 1 --json databaseId --jq '.[0].databaseId')
gh run watch $ID --exit-status
rm -rf ~/storage/downloads/vox-apk
gh run download $ID -n vox-ezra-debug-apk -D ~/storage/downloads/vox-apk
```

Abra o `.apk` em Downloads/vox-apk e instale. Ele aparece como "Vox Ezra" (id `com.voxezra.app.debug`).

## O que conferir

1. O app abre sem fechar sozinho.
2. Aparece "Carregando o motor de captura…" e logo o formulário. Se aparecer uma mensagem em vermelho, **copie o texto inteiro** dela: é o motivo da falha.
3. Digite um título, um texto e etiquetas separadas por vírgula, e toque em "Gerar nota". Deve aparecer o caminho `_inbox/<título>.md` e o texto da nota com o bloco `---` no começo.
4. Gire a tela: o texto digitado deve ficar.

## Se o motor não carregar

Anote a mensagem exata e o modelo do aparelho. Os motivos possíveis estão em `UnavailableReason`: arquitetura não suportada, falha ao carregar a biblioteca (com o tipo do erro) ou falha no teste inicial.
