# Lonely Fit 1.0.19

## Correção de compilação do cache persistente de demonstrações

- Adicionado o import explícito `coil3.request.crossfade` em `LonelyFitApplication.kt`.
- A chamada `.crossfade(true)` do `ImageLoader.Builder` passa a resolver a extensão do Coil 3 já utilizada no componente `ExerciseDemo`.
- Mantidos o cache de memória e o cache persistente privado de demonstrações (200 MB), sem alteração de diretório, chaves ou política de expurgo.
- Nenhuma alteração na geração/execução de treinos, grupos musculares ou códigos de compartilhamento.

## Versão

- `versionName`: 1.0.19
- `versionCode`: 20
- `applicationId`: `com.lonelyfit.app`
