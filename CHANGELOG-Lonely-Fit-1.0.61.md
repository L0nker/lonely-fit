# Lonely Fit 1.0.61 · Demonstrações locais completas

## Novidades

- Adicionados 18 GIFs originais para os exercícios que apareciam como sem mídia no relatório 57/75 da versão 1.0.60.
- Mantidos os quatro GIFs locais que já existiam na versão anterior.
- Os 18 novos GIFs têm 9 quadros, 180 ms por quadro e loop contínuo.
- O estilo segue o manequim 3D cinza sem rosto, roupa preta, fundo grafite e iluminação azul suave.
- Os arquivos ficam em `app/src/main/assets/exercise_media/offline/gifs/` e são incorporados ao APK.

## Offline durante o treino

- `ExerciseMediaPrefetcher` agora encerra sem iniciar qualquer fila remota quando `offline-manifest.json` confirma 75/75 exercícios completos.
- `ExerciseDemo` passa `allowNetwork = false` para os fallbacks de MP4/SVG quando o pacote offline está completo.
- O carregamento de GIF/WebP também desativa o cache de rede no modo de pacote completo.
- O preparador foi atualizado para gerar um novo identificador de pacote `1.0.61`, para que o instalador recopie os assets após a atualização.

## Preparação e validação

O usuário já baixou 40 pares WebP e 13 animações SVG na preparação anterior, além dos quatro GIFs existentes. Sobreponha este patch à pasta 1.0.60-PS51-FIX2 e execute novamente `tools/prepare-offline-media.ps1`. O relatório esperado é 75/75, com 22 GIFs, 40 pares WebP, 13 animações SVG e 0 exercícios sem mídia.

A compilação Android completa ainda precisa ser executada no Windows. Este pacote não contém APK.

**VersionCode:** 62  
**VersionName:** 1.0.61
