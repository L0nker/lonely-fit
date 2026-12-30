# Avisos sobre a mídia de exercícios

## Pacote de origem

A mídia incorporada nesta versão foi fornecida pelo responsável pelo projeto no arquivo `Gifs.zip`. Esse arquivo é a fonte única autorizada para as demonstrações de exercícios do Lonely Fit.

O pacote utilizado contém 75 pastas de exercícios. Para cada exercício foram incorporados, sem edição ou recompressão, os seguintes arquivos:

- `demo.gif`: animação principal;
- `start.webp`: quadro inicial;
- `end.webp`: quadro final.

São 225 arquivos no total, todos com resolução original de 478 × 356 pixels. A correspondência entre cada exercício exibido no aplicativo e sua pasta de origem está definida em `OfficialExerciseMediaCatalog.kt`. Os arquivos dentro de `app/src/main/assets/exercise_media/official/` foram comparados por hash SHA-256 com os arquivos de origem correspondentes.

Na versão 1.0.67, os três arquivos de `supino-inclinado` foram substituídos pelos do arquivo `supino-inclinado-halteres.zip`, também fornecido pelo responsável pelo projeto.

## Fontes não utilizadas

O aplicativo não consulta nem incorpora catálogos públicos ou privados de exercícios, repositórios externos de GIFs, serviços de vídeo, APIs, CDNs, mirrors ou bibliotecas de mídia alternativas. Também não gera animações substitutas. Não há processo de preparação que faça download de imagens ou vídeos.

Quando um arquivo oficial estiver ausente ou inválido, a demonstração daquele exercício é apresentada como indisponível. O aplicativo não reutiliza a demonstração de outro exercício.

## Direitos de uso e redistribuição

A inclusão dos arquivos neste projeto registra a origem fornecida pelo responsável pelo projeto, mas não representa uma declaração de licença pública, domínio público, autorização comercial ou cessão de direitos. Antes de redistribuir o aplicativo ou os arquivos de mídia, confirme que o responsável pelo conteúdo possui e concede os direitos necessários para esse uso.

## Integridade

O pacote de mídia é validado pelo aplicativo na instalação. A validação exige 75 nomes únicos, 75 chaves únicas e a presença dos três arquivos de mídia para cada exercício. O código de reprodução consulta exclusivamente essa lista de permissão local.
