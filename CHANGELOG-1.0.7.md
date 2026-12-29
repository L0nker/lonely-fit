# Lonely Fit 1.0.7

## Player de exercício nativo em Jetpack Compose

- Substituído o `PlayerView` hospedado em `AndroidView` pelo `Player` oficial de `media3-ui-compose-material3` 1.11.1.
- Player usa `SURFACE_TYPE_TEXTURE_VIEW` e `ContentScale.Crop`, preenchendo o card com vídeo 16:9 e respeitando o recorte arredondado do próprio card.
- Superfície de carregamento e erro usam as cores do tema Lonely Wallet; não há caixa preta separada ao redor da mídia.
- Mantida a reprodução sob demanda, silenciosa e em loop, com botão de fechar; a reprodução inicia ao tocar em “Assistir execução”.
- Mantida a mensagem de indisponibilidade quando não há um clipe compatível.

## Sequência de treino e progressão

- Preservada a sequência circular das fichas personalizadas: Treino A → B → C → … → último → A.
- Após concluir uma ficha, a tela de detalhes da próxima ficha é aberta e a próxima sessão é persistida localmente.
- Recomendações de carga permanecem conservadoras: dependem de duas sessões recentes qualificadas, com séries completas, mesma carga e desempenho acima do limite de repetições prescrito.
- A sugestão não é aplicada automaticamente; a pessoa confirma antes de atualizar a carga.

## Compatibilidade e validação

- Versão: `1.0.7`, `versionCode` 8.
- Mantidos `applicationId`, `minSdk 26`, `targetSdk 36` e `compileSdk 37.1`.
- A API oficial do Media3 Compose fornece `ContentFrame` com escala, superfície e recorte integrados, além de controles Material 3 personalizáveis.
- Testes puros de sequência, progressão e alternativas devem ser executados junto com o build no Android Studio/Windows.
- A compilação Android completa não foi executada neste ambiente, que não tem Android SDK instalado.
