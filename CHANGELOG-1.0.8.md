# Lonely Fit 1.0.8

## Correção de compilação do player de vídeo

- Removido o import inválido `androidx.compose.foundation.layout.matchParentSize` de `ExerciseDemo.kt`.
- `matchParentSize()` é uma extensão membro de `BoxScope`; permanece utilizado no conteúdo do `Box`, sem import individual.
- Mantido o player Media3 Compose, `TextureView`, `ContentScale.Crop`, proporção 16:9, reprodução sob demanda, silenciosa e em loop.
- Nenhuma alteração no comportamento de treino, sequência A → B → C → último → A ou recomendações de progressão.

## Identificação e validação

- Versão: `1.0.8`, `versionCode` 9.
- Application ID: `com.lonelyfit.app`.
- Mantidos `minSdk 26`, `targetSdk 36` e `compileSdk 37.1`.
- Correção verificada por inspeção da fonte e busca de imports; arquivos XML e integridade do ZIP serão verificados no empacotamento.
- A compilação Android completa ainda precisa ser confirmada no Windows com o SDK instalado.
