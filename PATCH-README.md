# Patch Lonely Fit 1.0.61 · mídia offline

Este ZIP é um patch incremental para a pasta `LonelyFit-Android-v1.0.60-offline-media-preparacao-PS51-FIX2`, na qual você já executou o preparador e baixou 40 pares WebP e 13 animações SVG.

## Instalação do patch

1. Faça uma cópia de segurança da pasta atual do projeto.
2. Extraia o conteúdo deste ZIP **diretamente sobre a pasta raiz do projeto 1.0.60**, mantendo a estrutura de diretórios e aceitando sobrescrever os arquivos de código indicados.
3. Abra o PowerShell na raiz do projeto.
4. Execute `Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force` se a sessão ainda não estiver liberada.
5. Execute `./tools/prepare-offline-media.ps1` no terminal PowerShell, ou `\.\tools\prepare-offline-media.ps1` no formato nativo do Windows.

O resumo esperado, considerando as mídias baixadas anteriormente, é: **75/75 exercícios**, 22 GIFs, 40 pares WebP, 13 animações SVG, 0 sem mídia. Os vídeos MP4 permanecem em zero porque os exercícios sem WebP agora têm GIF local próprio.

6. Só depois de ver `Pacote validado`, configure `local.properties` e rode `./gradlew.bat testDebugUnitTest`.
7. Se os testes passarem, rode `./gradlew.bat assembleDebug` ou `./gradlew.bat installDebug` com o celular conectado.

## O que este patch muda

- Adiciona 18 GIFs locais para os exercícios pendentes do relatório 57/75.
- Mantém os 4 GIFs anteriores, 40 pares WebP e 13 SVGs que já estão na sua pasta local.
- Atualiza para `versionName 1.0.61` e `versionCode 62`.
- Desativa a pré-carga e as consultas remotas de demonstrações quando o manifesto offline confirma 75/75.
- Atualiza o identificador do pacote de mídia para forçar a cópia dos assets da nova versão ao armazenamento privado do app.

**Este patch não contém APK e não substitui os 57 arquivos binários já baixados em sua pasta.**
