# Lonely Fit 1.0.15

## Cardio e abdômen integrados às fichas personalizadas

- As fichas geradas para os seis objetivos agora distribuem cardio de baixo impacto e fortalecimento abdominal ao longo da semana.
- Em rotinas de 2 ou 3 dias, os dois complementos aparecem em cada sessão; em rotinas de 4 a 6 dias, alternam em dias de treino para preservar recuperação.
- O cardio é escolhido pelo local: bicicleta ergométrica na academia e marcha estacionária em casa.
- A duração do cardio é ajustada ao tempo máximo informado e ao objetivo; o registro continua sendo em minutos, sem carga em kg.
- O trabalho abdominal usa exercícios do catálogo como crunch, prancha e bird dog, com séries e repetições/tempo ajustados ao nível.
- Restrições selecionadas continuam filtrando exercícios; quando não há opção compatível, o bloco é omitido em vez de sugerir um movimento potencialmente inadequado.

## Cache persistente das demonstrações

- Configurado um único `ImageLoader` compartilhado do Coil 3 para todo o app.
- GIFs remotos e quadros WebP das demonstrações usam explicitamente cache de memória, rede e disco.
- O cache em disco fica no armazenamento privado persistente do app (`filesDir/exercise_media_cache`), não no diretório temporário `cacheDir`.
- Limite do cache em disco: 200 MB, com descarte LRU quando ultrapassar o limite.
- Uma demonstração que já foi carregada pode ser exibida novamente sem conexão enquanto seu arquivo permanecer no cache local.

## Versão

- `versionName`: 1.0.15
- `versionCode`: 16
- `applicationId`: `com.lonelyfit.app`
