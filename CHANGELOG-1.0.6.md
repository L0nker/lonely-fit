# Lonely Fit 1.0.6

## Vídeos de execução integrados ao card

- Substituídas as demonstrações WebP/GIF por vídeos MP4 de execução nos exercícios com correspondência exata ou variação identificada.
- Player 16:9 com `TextureView`, corte de barras externas e clipe arredondado para que o vídeo acompanhe os limites do card sem uma moldura preta independente.
- Reprodução sob toque, sem áudio, em loop e com controles nativos.
- Vídeos são transmitidos de versão fixa da biblioteca pública CC0 `namnq/workout-free-videos` (v2.0.0). Acesso aos vídeos exige internet.
- A cobertura não é completa; exercícios sem correspondência adequada mantêm as instruções escritas e não recebem um vídeo de outro movimento.

## Sequência automática A → B → … → A

- Ao finalizar uma ficha personalizada, o app abre a tela de detalhes da próxima ficha da sequência.
- Após a última ficha, a próxima é a ficha A.
- A próxima ficha é salva localmente e destacada na tela inicial, inclusive após fechar e reabrir o aplicativo.
- Fichas livres e não personalizadas não alteram a sequência pessoal.

## Sugestão de progressão de carga

- Analisa as duas exposições mais recentes do exercício no histórico.
- Só recomenda aumento quando ambas as sessões têm todas as séries concluídas, mesma carga externa e a última série ultrapassou em pelo menos duas repetições o limite superior prescrito.
- Sugere aproximadamente 2,5% de aumento, arredondado ao incremento de 0,25 kg mais próximo para cima; descarta sugestões cujo salto prático exceda 10%.
- A carga atual continua pré-preenchida. A sugestão só é aplicada quando a pessoa toca no botão de confirmação.
- A recomendação não é exibida para cardio, exercícios sem carga externa ou sessões incompletas. A pessoa deve manter a carga se houver dor ou perda de técnica.

## Dependências e validação

- Adicionado AndroidX Media3 ExoPlayer e UI 1.11.1.
- Adicionado layout XML dedicado de `PlayerView` com `surface_type="texture_view"` e `resize_mode="zoom"`.
- Testes puros Kotlin de sequência e progressão aprovados por compilação Kotlin isolada.
- Compilação Android completa requer sincronização Gradle com internet e SDK Android 37.1.
