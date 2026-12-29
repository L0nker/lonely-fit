# Lonely Fit 1.0.58

## Demonstrações animadas sem encerramento prematuro

- Ao iniciar o aplicativo, a fila continua pré-baixando GIFs próprios e quadros WebP da fonte CC0 principal para a biblioteca de exercícios e os treinos personalizados salvos.
- A fila agora identifica quais exercícios tiveram falhas em qualquer quadro/origem e baixa, ainda durante a pré-carga, uma animação alternativa exata quando disponível.
- Adicionada a fonte Flow Exercise Dataset, com animações vetoriais de três quadros, sequenciadas em loop. Só são aceitos registros com `animation.license = CC0-1.0` e nome contido na allowlist de sinônimos exatos do exercício.
- Catálogo e quadros SVG são armazenados em `filesDir/exercise_media_assets/flow-svg`, com validação de caminho, limite de tamanho, espelho CDN e escrita atômica.
- Se não houver SVG exato, permanece o fallback MP4 exato já integrado, com cache local em `exercise_media_assets/fallback-videos`.
- A tela tenta novamente em caso de indisponibilidade temporária; não exibe mais o estado terminal “Demonstração não carregada”. Quando estiver sem rede, informa que aguarda a conexão; quando a rede estiver ativa mas ainda não existir correspondência exata, informa que continua procurando outra fonte e tenta novamente.
- Exercícios antes vinculados a um único quadro `hold` agora também solicitam os quadros `start` e `end`. Se a fonte principal só tiver uma imagem estática, o app procura uma alternativa animada exata.
- A pré-carga não fica bloqueada esperando a internet em um único arquivo: verifica os caches locais primeiro, avança pelos outros exercícios offline e, se o app abriu sem conexão, retoma a fila uma vez quando a conexão validada voltar.
- O cache local de vídeos MP4 também pode ser lido sem conexão; falhas de reprodução entram em intervalo de recuperação e podem tentar baixar novamente. Os MP4s existentes da versão anterior são migrados para fora da pasta gerenciada pelo Coil, para não serem removidos por uma limpeza de cache.
- Adicionado Coil SVG 3.3.0 e seu decoder ao ImageLoader compartilhado. Os desenhos SVG transparentes são tingidos com a cor de texto do tema atual, mantendo contraste no tema claro e no escuro.
- Incluídos testes unitários para correspondência exata de exercícios e rejeição de movimentos diferentes do mesmo grupo muscular. Em tempo de execução, o parser também rejeita registros sem licença CC0-1.0 e caminhos SVG fora do padrão permitido.

## Licenças e limitações

A fonte Flow declara os desenhos personalizados como CC0-1.0 na extensão dos direitos que possui, mas também informa que a proveniência não foi comprovada independentemente para toda a coleção. Consulte `NOTICE-MEDIA.md`. As animações são ilustrativas e não substituem demonstração profissional validada.

## Versão

- `versionName`: `1.0.58`
- `versionCode`: `59`
- Base: Lonely Fit 1.0.57.
- A compilação Android e a suíte Gradle completa precisam ser confirmadas em Windows com Android SDK configurado; este ambiente não conseguiu baixar Gradle 9.6.0 por falha DNS.
