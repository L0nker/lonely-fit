# Demonstrações animadas — Lonely Fit

Fonte: [MarvinNazari/exercise-images](https://github.com/MarvinNazari/exercise-images).

- Conteúdo: ilustrações de exercícios nas posições inicial e final em WebP.
- Licença declarada pelo repositório: CC0 1.0 Universal.
- Apresentação no Lonely Fit: alternância suave entre os quadros inicial e final, com o fundo integrado à cor do card.
- Na abertura do app, as mídias da biblioteca são pré-carregadas uma por vez em uma fila de segundo plano.
- O cache fica no armazenamento privado persistente do app (`filesDir/exercise_media_cache`), com limite de 200 MB. Depois de baixados, os quadros e GIFs podem ser exibidos sem internet e sem depender da disponibilidade do servidor original.
- Se a URL principal falhar, o app tenta a mesma mídia pelo CDN jsDelivr. Se a mídia exata também não estiver disponível, consulta a base secundária por nome exato ou sinônimo cadastrado e reproduz o vídeo MP4 correspondente em loop. O app não escolhe outro exercício apenas por trabalhar o mesmo músculo.
- A pré-carga exige conexão na primeira obtenção do arquivo; quando o app é encerrado pelo Android, a fila é retomada na próxima abertura e reutiliza os itens já armazenados.

**Limitação importante:** o próprio repositório informa que as ilustrações são geradas por IA e não foram revisadas por treinador ou profissional médico. Podem conter imprecisões em pegada, trajetos de cabos ou geometria de máquinas. Elas servem como referência visual, não como validação de técnica nem substituem orientação profissional.


## Fonte secundária de vídeos

Projeto: [luisaraujoc/free-exercise-db-api](https://github.com/luisaraujoc/free-exercise-db-api). A documentação do projeto informa catálogo de exercícios, nomes alternativos, vídeos MP4 masculino/feminino e código sob licença MIT. O serviço público hospedado é apresentado pelo próprio mantenedor como instância de avaliação; para produção, recomenda-se auto-hospedar. O app só aceita resultados que correspondam ao nome/sinônimo permitido para o exercício solicitado.

Observação de licenciamento importante: a licença MIT cobre o código e os metadados declarados pelo projeto, não automaticamente os vídeos. O README da variante consultada reconhece que o mantenedor não confirmou a origem/titular original do conjunto de vídeos e recomenda cautela. Portanto, não considere esses MP4s liberados para uso comercial ou distribuição pública até obter confirmação/autorizações dos titulares. A integração é uma fonte técnica secundária e pode ser substituída por mídia própria/licenciada.
