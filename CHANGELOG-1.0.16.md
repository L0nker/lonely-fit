# Lonely Fit 1.0.16

## Cardio e abdômen nas fichas já existentes

- A geração de novas fichas continua incluindo cardio de baixo impacto e fortalecimento abdominal em 2 a 3 sessões semanais, conforme frequência, tempo, local e restrições do perfil.
- Ao atualizar de versões anteriores, uma migração única acrescenta os blocos que faltam às fichas personalizadas salvas.
- A migração preserva os exercícios, cargas padrão, repetições, dicas e demais edições manuais já existentes.
- Fichas criadas manualmente não são modificadas. Fichas já contendo cardio ou core não recebem duplicatas.
- Em rotinas de 2 ou 3 dias, os complementos são incluídos em cada sessão; em 4 a 6 dias, são distribuídos em dias alternados.

## Cache persistente das demonstrações

- GIFs e quadros WebP são armazenados em cache de disco no diretório privado persistente do aplicativo: `filesDir/exercise_media_cache`.
- O cache possui limite de 200 MB e utiliza descarte LRU para remover primeiro itens menos usados quando o limite é atingido.
- Conteúdos que já foram carregados podem ser reutilizados sem rede enquanto permanecerem no cache. O primeiro carregamento ainda requer internet.
- O cache não é apagado pelo mecanismo comum de limpeza dos arquivos temporários do Android. Desinstalar o aplicativo ou limpar seus dados remove o armazenamento privado.

## Versão

- `versionName`: 1.0.16
- `versionCode`: 17
- `applicationId`: `com.lonelyfit.app`
