# Lonely Fit 1.0.59

## Demonstrações animadas e pré-baixa offline
- Corrigido o ID do exercício **Crucifixo** para o quadro primário exato `dumbbell-fly`.
- Corrigido o ID de **Remada articulada com apoio** para `machine-row`, ilustração de remada em máquina com apoio no peito.
- Substituída a consulta secundária em endpoint hospedado por leitura direta do catálogo estático `data/exercises.json`, com espelho jsDelivr, cache local e renovação a cada sete dias.
- Os vídeos MP4 são associados somente por nome canônico ou sinônimo explicitamente permitido. O código rejeita links fora do CDN de vídeos esperado no catálogo e não seleciona animações por coincidência de músculo.
- Corrigidos os perfis de Crossover, Puxada neutra, Tríceps coice e Crucifixo inverso na polia para coincidir com os exercícios publicados na fonte.
- A tela tenta primeiro o MP4 exato em loop após falha dos quadros/GIFs primários; as animações SVG licenciadas como CC0 ficam como último recurso.
- A pré-carga começa cerca de 250 ms após o início do processo e grava os quadros/vídeos no armazenamento privado. Ao recuperar conexão, a fila é executada novamente; mídias já salvas não são baixadas outra vez.
- Removida a configuração da antiga API externa `LONELY_FIT_EXERCISE_MEDIA_API_URL` / `EXERCISE_MEDIA_API_BASE_URL`. Não foi adicionada API de compartilhamento ou servidor comunitário.
- Adicionados testes unitários para correspondência por catálogo estático, proteção contra troca de movimento e IDs dos dois exercícios corrigidos.

## Fontes
- Ilustrações WebP: MarvinNazari/exercise-images (CC0-1.0, 415 exercícios).
- Vídeos MP4: harshvishu/free-exercise-db-with-videos (metadados/código MIT; consulte `NOTICE-MEDIA.md` sobre a declaração de direitos dos arquivos de vídeo feita pelo mantenedor).
- SVG de último recurso: ozansozuozgit/flow-exercise-dataset (somente entradas individualmente marcadas `CC0-1.0`).

## Versão
- `versionName`: `1.0.59`.
- `versionCode`: `60`.
- Base: `1.0.58`.
- A compilação Android e a suíte Gradle ainda precisam ser confirmadas em ambiente com SDK e dependências disponíveis.
