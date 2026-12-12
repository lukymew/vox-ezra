# ADR 0003: Pilha do app Android e carregamento da biblioteca nativa

## Status

Aceito

## Contexto

O app Android (Kotlin) precisa chamar o motor Rust pela ponte do [ADR 0002](0002-uniffi-bridge.md), sem derrubar o app se a biblioteca nativa não carregar. O MVP foca na captura e só roda em aparelhos modernos.

## Decisão

**Interface e plataforma**
- **Jetpack Compose** (Material 3) para a interface.
- **`minSdk` 26** (Android 8.0). **`compileSdk` e `targetSdk` 35**; o `targetSdk` precisa subir para a exigência vigente da Play Store antes de publicar.
- Pacotes: `com.voxezra.app` (app, e `applicationId`; o build debug usa o sufixo `.debug`) e `com.voxezra.ffi` (bindings gerados).
- O app **não pede nenhuma permissão** por enquanto (sem rede, sem armazenamento).

**ABIs:** só `arm64-v8a` (`abiFilters`). Em aparelhos de 32 bits ou x86 o app nem instala. Aparelhos antigos não são foco do MVP.

**JNA:** os bindings do UniFFI usam JNA, então o app depende de `net.java.dev.jna:jna` **5.18.1 como `.aar`** (traz o `libjnidispatch`). A versão é a mais nova que conhecemos com a correção do carregamento do `jnidispatch` em páginas de 16 KB (registrada no changelog do JNA, issue #1647, a partir da 5.17.0). Não confiamos só no changelog: o CI confere o alinhamento (`0x4000`) de **todos** os `.so` dentro do APK, inclusive o `libjnidispatch.so`.

**Versões de build conservadoras:** AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, Gradle 8.14.3 (as mesmas que já compilaram neste CI no projeto anterior). Não há versão mais nova verificada neste ambiente (o Maven não é acessível a partir do ambiente de desenvolvimento), e o AGP 9.x exige Gradle 9.x, enquanto fixamos o 8.14.3. A atualização das versões é um passo próprio, validado pelo CI.

**Build:** o `.so` e os bindings Kotlin **não ficam no Git**. `tools/prepare-android.sh` os gera (cargo-ndk, NDK 27.3.13750724, `arm64-v8a`, alinhamento de 16 KB) e o workflow `android-app.yml` roda o script e depois o Gradle. O `.so` do Android sai de release e "stripped"; os bindings saem de uma compilação sem strip do mesmo código (ver `android-lib.yml`).

**Carregamento da biblioteca sem derrubar o app** (`com.voxezra.app.engine`):
1. A UI só conhece a interface `CaptureEngine`.
2. **Carga preguiçosa e fora da thread principal**: nada carrega no `Application`; o `MainViewModel` carrega em segundo plano e publica `EngineStatus` (`Loading`, `Ready`, `Unavailable`).
3. **Pré-checagem de ABI** com `Build.SUPPORTED_ABIS`, antes de tocar na biblioteca.
4. **Teste de fumaça**: uma chamada real (`parseMarkdown("# ok")`) conferindo o resultado. O UniFFI também confere a versão do contrato entre os bindings e o `.so` na primeira chamada.
5. **`catch (Throwable)`**: `UnsatisfiedLinkError` é um `Error`, não uma `Exception`. Só `CancellationException` e `VirtualMachineError` são relançados.
6. **Fallback no MVP: apenas uma tela de erro** com o motivo. O "modo degradado" (guardar o texto como nota crua) fica para a v1, para não duplicar a lógica de gravação.

**Testes:** testes de contrato na JVM carregam o `libvox_ffi.so` do Linux e chamam os bindings gerados de verdade; a lógica de estado usa um motor falso. O carregamento no Android real só se testa em aparelho.

## Consequências

- **Bom:** o app não cai por falha na biblioteca; o CI prova o contrato Kotlin↔Rust e o alinhamento de 16 KB.
- **Custo:** versões do AGP, Kotlin e Compose ficam atrás das mais novas até a atualização.
- **Limite:** o carregamento do `.so` e do `libjnidispatch` em aparelho real, e as regras do R8 para release (`proguard-rules.pro`), **não foram testados**.
- **Limite:** sem `armeabi-v7a` e sem `x86_64`, o app não roda em emulador x86.
