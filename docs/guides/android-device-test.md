# Testar o app no celular

O APK de debug sai do CI (workflow "App Android", artefato `vox-ezra-debug-apk`). No Termux:

```
ID=$(gh run list --workflow "App Android" --branch main --limit 1 --json databaseId --jq '.[0].databaseId')
gh run watch $ID --exit-status
rm -rf ~/storage/downloads/vox-apk
gh run download $ID -n vox-ezra-debug-apk -D ~/storage/downloads/vox-apk
```

Abra o `.apk` em Downloads/vox-apk e instale. Ele aparece como "Vox Ezra" (id `com.voxezra.app.debug`).

## Lista de conferência

1. O app abre sem fechar sozinho e mostra o formulário. Se aparecer uma mensagem em vermelho sobre o motor, **copie o texto inteiro**.
2. Aparece "Escolha a pasta do seu vault". Toque em "Escolher pasta" e selecione a raiz de um vault de teste. A tela mostra "Vault: <nome da pasta>".
3. Digite título, texto e etiquetas e toque em "Gerar nota". Deve aparecer "Salva em: _inbox/<título>.md" e o texto da nota. Os campos são limpos.
4. No Obsidian (ou no gerenciador de arquivos), confira que `_inbox/<título>.md` existe, com o nome exato (sem `.txt` no fim) e acentos corretos.
5. Gere outra nota com o **mesmo título**: deve virar `<título> 2.md`, e o primeiro arquivo continua intacto.
6. Feche o app pelos recentes e abra de novo: ele deve continuar mostrando o vault, sem pedir a pasta.
7. Reinicie o celular, abra o app e repita o passo 3: a permissão deve ter sido mantida.
8. Gire a tela depois de salvar e depois de digitar algo novo: o texto digitado não pode sumir.
9. "Trocar pasta": escolha outra pasta e gere uma nota nela.

## Conferência visual (tema do protótipo)

1. Tema claro: fundo quase branco, botão azul (`#336FDC`), nada de roxo. A barra de status tem ícones escuros e legíveis.
2. Tema escuro (mude no sistema): fundo `#121418`, botão azul-claro com texto escuro. Sem clarão branco ao abrir o app.
3. Com título e texto vazios, o botão "Gerar nota" fica cinza e desativado; ao digitar, fica azul.
4. Ao tocar em "Gerar nota", aparece um spinner no botão, depois um aviso "Nota salva" em pílula e os campos são limpos.
5. Com o teclado aberto, o botão continua visível acima dele.
6. A pílula "Vault: <nome>" no topo abre o seletor para trocar a pasta.

## Se algo falhar

Anote a mensagem exata em vermelho, o modelo do aparelho, a versão do Android e qual pasta foi escolhida. As falhas de gravação são: caminho inválido, acesso à pasta perdido ou erro de leitura/escrita (com o motivo).
