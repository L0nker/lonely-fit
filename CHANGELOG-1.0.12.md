# Lonely Fit 1.0.12

## Abertura sem fundo branco atrás da logo

- O tema nativo principal deixou de herdar `Theme.Material.Light.NoActionBar`, que podia introduzir superfícies claras durante a criação da janela antes do Compose desenhar sua tela.
- `windowBackground` agora reutiliza a mesma cor de abertura `#151820` por recurso, evitando divergência entre valores duplicados.
- No Android 12+, o splash mantém `windowSplashScreenBackground` em `#151820` e usa exclusivamente o vetor foreground transparente da marca.
- Removido `windowSplashScreenIconBackgroundColor`, para não solicitar ao sistema que pinte uma camada adicional atrás da logo.
- Ícone adaptativo do launcher preserva sua própria camada de fundo azul-marinho e foreground transparente.
- `android:colorAccent` alinhado ao azul Lonely Wallet `#287FD0`.

## Compatibilidade

- Application ID: `com.lonelyfit.app` (preservado).
- `minSdk 26`, `targetSdk 36` e `compileSdk 37.1` preservados.
- `versionCode 13`, `versionName 1.0.12`.
- Nenhum dado local, perfil, histórico ou ficha é apagado por esta alteração.

## Validação

- Confirmado que os vetores do logo contêm apenas paths azuis e nenhum retângulo branco/opaco.
- Manifesto, tema base, tema Android 12+ e recurso de ícone adaptativo analisados como XML válido.
- ZIP verificado com teste de CRC.
- A compilação Android completa deve ser confirmada no Windows com JDK 21 e Android SDK Platform 37.1.
