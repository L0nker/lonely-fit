# Lonely Fit 1.0.28

## Início como página padrão

- Ao concluir a configuração inicial ou salvar uma edição do perfil, o aplicativo retorna à página **Início**.
- Cada nova inicialização do processo começa em **Início**, sem restaurar a última aba aberta.

## Pré-carga serial e cache local das demonstrações

- Na abertura do app, os GIFs cadastrados e os quadros WebP dos exercícios do catálogo e das fichas salvas entram em uma fila serial, processada um item por vez em segundo plano.
- A pré-carga não bloqueia a tela inicial. Ela aguarda uma conexão validada se o aparelho estiver offline e retoma quando a conexão voltar.
- O cache Coil 3 utiliza armazenamento interno persistente (`filesDir/exercise_media_cache`), com limite de 200 MB. Foram mantidas chaves de cache compatíveis com as requisições da interface, para que o que foi pré-carregado possa ser exibido offline.
- O cache inclui as versões processadas para os temas escuro e claro. Se o processo for encerrado, a próxima abertura repete a fila e aproveita os arquivos já armazenados.
- O pré-carregamento tenta a origem raw do GitHub primeiro e usa jsDelivr somente quando a primeira origem falha, evitando armazenar cópias duplicadas quando o arquivo principal está disponível.
- Na exibição, a ordem é: cache local, origem primária, CDN alternativo e movimentos visualmente compatíveis do mesmo catálogo CC0. Isso mantém a identidade visual do Lonely Fit e evita imagens de terceiros sem licença clara.

## Validação

- Adicionados seis testes de unidade para ordem dos provedores, quadros inicial/final, tema claro/escuro, exercício estático, deduplicação da fila, fallback por grupo muscular e URLs GIF.
- A compilação Android completa depende do Gradle 9.6.0 e do Android SDK configurado no Windows do usuário. Não foi gerado APK nesta etapa.
