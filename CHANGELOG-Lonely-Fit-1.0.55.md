# Lonely Fit 1.0.55

## Biblioteca privada no aparelho

- Removido o compartilhamento de treinos personalizados por códigos e pelo catálogo comunitário.
- Removida a sincronização automática entre usuários, incluindo fila de publicação, consultas periódicas e atualização ao recuperar conexão.
- Removida a API comunitária, o endpoint `api.lonker.com.br`, a configuração Gradle associada e a pasta `community-server` com Docker/Caddy.
- A biblioteca passou a listar somente treinos prontos e fichas armazenadas localmente. Criação, edição, execução e consulta offline permanecem disponíveis.
- Incluída migração única dos itens já armazenados no antigo catálogo/fila comunitária para a biblioteca privada local. Os itens migrados não entram na rotina semanal, fichas existentes são mantidas e duplicatas por conteúdo são evitadas.
- Removidos controles de importação por código, geração de códigos curtos, cópia/compartilhamento de fichas e seus testes associados.

## Versão

- `versionName`: `1.0.55`
- `versionCode`: `56`
- Base: Lonely Fit `1.0.54`

## Validação

- Compilação isolada do modelo e da rotina de migração Kotlin concluída; teste de fumaça confirmou conversão para fichas privadas e preservação de fichas distintas.
- A suíte Gradle e a geração do APK não puderam ser executadas neste ambiente: o wrapper precisa baixar o Gradle 9.6.0, mas a resolução DNS de `services.gradle.org` falhou.
