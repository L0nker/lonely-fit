# Lonely Fit 1.0.5

## Correções de compilação

- Corrigida `ThemeBackdropTransformation` para estender `Transformation()` como classe abstrata do Coil 3.3.0.
- Importadas explicitamente as extensões de `ImageRequest.Builder`: `crossfade`, `allowHardware` e `transformations`.
- Mantida a transformação apenas para quadros WebP estáticos. GIFs reais continuam sem transformação de bitmap, preservando sua animação.

## Identificação

- Application ID: `com.lonelyfit.app`
- versionCode: `6`
- versionName: `1.0.5`
- Tipado explicitamente o estado Boolean do `Crossfade` para remover a falha de inferência do parâmetro da lambda no compilador Compose.
