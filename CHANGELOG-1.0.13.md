# Lonely Fit 1.0.13

## Correção de compilação das demonstrações

- Corrigidas as quatro referências incompatíveis com Coil 3 em `ExerciseDemo.kt`.
- O Coil 3 expõe a imagem decodificada em `ImageResult.image`; as dimensões intrínsecas são lidas por `image.width` e `image.height`.
- Preservada a proteção para dimensões inválidas: `updateAspectRatio` só atualiza a proporção quando largura e altura são maiores que zero.
- Nenhuma alteração no layout, no recorte, na animação, nas URLs de demonstração ou na lógica de treinos.

## Versão

- `versionName`: 1.0.13
- `versionCode`: 14
- `applicationId`: `com.lonelyfit.app` (preservado)

## Validação

- Confirmadas as quatro chamadas Coil 3 usando `state.result.image.width/height`.
- Verificado que não restam referências `state.result.drawable` no código Kotlin.
- XMLs do projeto e integridade do pacote ZIP verificados.
- A compilação Android completa deve ser executada no Windows com JDK 21 e Android SDK Platform 37.1.
