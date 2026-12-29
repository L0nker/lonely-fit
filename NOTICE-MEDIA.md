# Avisos e licenças das demonstrações

## GIFs originais incluídos no pacote

A distribuição 1.0.61 inclui 22 GIFs originais gerados especificamente para o Lonely Fit: os quatro GIFs da versão 1.0.60 (Agachamento livre, Abdução de quadril com miniband, Remada unilateral e Tríceps coice) e mais 18 animações de exercícios adicionadas nesta versão. Eles foram produzidos para este projeto e armazenados em `app/src/main/assets/exercise_media/offline/gifs/`.

## Ilustrações primárias (WebP)

Fonte: https://github.com/MarvinNazari/exercise-images

O repositório declara as ilustrações como CC0 1.0 Universal e informa que contém 415 exercícios com 796 imagens WebP. O Lonely Fit usa somente os quadros `start` e `end` associados ao exercício mapeado. A aplicação alterna os dois quadros em loop; os arquivos são baixados pelo preparador e empacotados dentro do APK. O README da fonte alerta que as ilustrações foram geradas por IA e não foram revisadas por treinadores ou profissionais médicos; detalhes de pegada, cabos e máquinas podem conter imperfeições. Preserve os créditos e o aviso da fonte ao redistribuir cópias do aplicativo.

## Fonte secundária de vídeo (MP4)

Catálogo estático: https://github.com/harshvishu/free-exercise-db-with-videos/blob/main/data/exercises.json

O preparador baixa o JSON estático diretamente do repositório e escolhe vídeos somente por nome exato ou sinônimo explicitamente permitido no perfil de cada exercício. O vídeo local é reproduzido em loop. Não há dependência do servidor de demonstração hospedado nem de API comunitária.

O repositório declara o código e os metadados sob licença MIT. Para os vídeos, o mantenedor informa na seção de créditos que foram redistribuídos com os direitos do próprio mantenedor; essa declaração não equivale a uma licença independente publicada para cada arquivo. Antes de redistribuir comercialmente o APK ou os vídeos, confira os créditos e as condições atuais da fonte. O preparador preserva a origem e a correspondência usada no manifesto.

## Animações SVG de último recurso

Fonte: https://github.com/ozansozuozgit/flow-exercise-dataset

O preparador aceita somente registros `custom-svg` cujo campo `animation.license` declare individualmente `CC0-1.0`, e somente quando o nome da animação corresponde ao nome/sinônimo exato permitido no catálogo Lonely Fit. Os quadros são empacotados no APK e copiados para o armazenamento privado do app. O repositório também documenta limitações de proveniência em parte do conjunto; preserve a atribuição e revise a licença antes de distribuição comercial.

## GIFs e vídeos adicionados pelo usuário

URLs de demonstrações informadas pelo usuário permanecem associadas às respectivas fichas locais. O usuário é responsável por ter autorização para utilizar o conteúdo apontado por essas URLs. Um pacote offline padrão cobre os 75 exercícios do catálogo incluído; exercícios personalizados adicionados posteriormente precisam ter sua mídia importada/localizada separadamente para também funcionar sem internet.

## Funcionamento offline

Antes de compilar a distribuição 1.0.61, execute `tools/prepare-offline-media.ps1` em um computador Windows com internet. O script baixa os pares WebP existentes, busca MP4 ou SVG autorizado para os exercícios sem par WebP e cria `offline-manifest.json`. Se qualquer exercício ficar sem mídia correspondente, o script retorna erro e lista os nomes; não substitui o movimento por outro exercício.

Quando o manifesto estiver completo, o app copia o pacote do APK para o armazenamento privado e não inicia o prefetch remoto. Os exercícios padrão passam a usar somente arquivos locais durante o treino. A primeira preparação do APK exige internet no computador; a reprodução no celular, depois da instalação do APK preparado, não exige internet. Na versão 1.0.61, quando o manifesto de 75 exercícios está completo, o app também desativa a pré-carga e as consultas remotas de mídia durante a execução.
