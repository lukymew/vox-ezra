# ADR 0004: Gravação das notas no vault com o Storage Access Framework

## Status

Aceito

## Contexto

O motor devolve o caminho relativo (`_inbox/Título.md`) e o texto da nota, sem tocar no disco. O app precisa gravar isso na pasta do vault do Obsidian sem pedir acesso amplo ao armazenamento.

## Decisão

- **SAF (`ACTION_OPEN_DOCUMENT_TREE`)**: o usuário escolhe a **raiz do vault**. O app guarda a URI e a permissão persistente (`takePersistableUriPermission`, leitura e escrita). Nenhuma permissão no manifest.
- **`DocumentsContract` direto**, sem `DocumentFile` nem outra biblioteca. Estado em `SharedPreferences` (só a URI da pasta), sem DataStore. Nenhuma dependência nova.
- O motor **não recebe** o caminho do vault. O Kotlin divide o caminho relativo em pastas e arquivo, cria as pastas que faltarem (`_inbox`) e grava.
- **Nunca sobrescreve**: se o nome existe (sem diferenciar maiúsculas de minúsculas), grava `Nome 2.md`, `Nome 3.md` e assim por diante. A regra fica no Kotlin (`NoteNaming`); só iria para o Rust se um CLI do Termux precisasse dela.
- Caminhos vazios ou com `.` e `..` são recusados (`InvalidPath`).
- Se a escrita falhar, o arquivo criado é apagado (melhor esforço; o SAF não oferece gravação atômica).
- Alguns provedores acrescentam extensão ao nome. Depois de criar, o app lê o nome real e tenta renomear para o pedido.
- Falhas viram `SaveFailure` (`InvalidPath`, `PermissionLost`, `Io`) com mensagem em português; `SecurityException` indica perda de permissão.
- A interface mostra só o nome da pasta escolhida, sem exigir `.obsidian`.

**Testabilidade:** `NoteSaver` (a lógica) só conhece a interface `VaultDirectory`; os testes JVM usam uma pasta em memória. `SafVaultDirectory` é o único código que usa o SAF.

## Consequências

- **Bom:** acesso só à pasta escolhida; lógica de gravação testada no CI.
- **Limite:** o código com `DocumentsContract` real só pode ser provado em aparelho (permissão persistente após reiniciar, nome final do arquivo, desempenho de listar a `_inbox`).
- **Limite:** o Android 11+ não permite escolher a raiz do armazenamento nem `Android/data`.
- **Limite:** duas gravações simultâneas com o mesmo nome podem colidir; no MVP há um toque por vez.
