# Lonely Fit Android · 1.0.61

Aplicativo Android nativo em Kotlin + Jetpack Compose para montar, executar e acompanhar treinos. Interface em português (Brasil), armazenamento local e suporte a demonstrações de exercícios.

## Versão

- `versionName`: **1.0.61**
- `versionCode`: **62**
- `applicationId`: `com.lonelyfit.app`
- Base do projeto: 1.0.60 (`LonelyFit-Android-v1.0.60-offline-media-preparacao-PS51-FIX2`) com o patch de mídia 1.0.61 aplicado.

## Abrir no Android Studio

1. Extraia o projeto e abra esta pasta no Android Studio.
2. Configure o Android SDK (API/Build Tools exigidos pelo Gradle do projeto). No Windows, `./configure-sdk.ps1` tenta criar `local.properties` automaticamente.
3. Use JDK 17 ou superior.
4. Execute os testes e a compilação conforme abaixo.

### Testes e APK

No PowerShell/Windows:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

O APK de depuração, quando compilado, fica em `app/build/outputs/apk/debug/app-debug.apk`.

## Demonstrações offline

O pacote contém **22 GIFs locais** (4 existentes na base 1.0.60 + 18 adicionados na 1.0.61). O projeto também inclui o preparador `tools/prepare-offline-media.ps1`, que baixa e valida os pares WebP e animações SVG permitidos para completar o catálogo offline.

Em Windows com PowerShell e internet disponíveis, execute na raiz do projeto:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\prepare-offline-media.ps1
```

O manifesto gerado deve indicar 75/75 exercícios resolvidos, com 22 GIFs, 40 pares WebP e 13 animações SVG, sem exercícios sem mídia. O preparador consulta as fontes listadas no `tools/exercise-media-catalog.json`; a mídia é incorporada aos assets locais e o aplicativo pode utilizá-la sem rede após o empacotamento.

**Nota:** os 40 pares WebP e 13 SVG são baixados pelo preparador; eles não estão todos pré-empacotados neste ZIP. O APK também não está incluído.

## Publicar no GitHub

Este pacote inclui `PUBLISH-TO-MAIN.ps1`. Depois de extrair o projeto, execute-o na raiz. O script configura `L0nker/lonely-fit`, cria o commit inicial e publica em `main` usando a autenticação Git configurada na sua máquina. Ele não faz force-push e interrompe a operação se `origin/main` já tiver conteúdo.

```powershell
.\PUBLISH-TO-MAIN.ps1
```

## Estrutura e arquivos locais

- `app/`: código-fonte, testes, recursos e GIFs locais.
- `tools/`: catálogo e preparador de mídia offline.
- `CHANGELOG-Lonely-Fit-1.0.61.md`: alterações desta versão.
- `NOTICE-MEDIA.md`: fontes, atribuições e observações de licenciamento.

`local.properties`, `.gradle/` e pastas `build/` são locais e permanecem ignorados pelo Git.
