# Lonely Fit 1.0.37

## Motor de exercícios catálogo público externo
- catálogo público externo passa a ser a fonte padrão de metadados de exercícios quando há conexão.
- O app sincroniza o catálogo público `exerciseinfo` em segundo plano, sem exigir chave de API.
- Os nomes recebidos em inglês são convertidos por um mapa PT-BR e associados a exercícios existentes no banco local Lonely Fit.
- Somente correspondências encontradas no catálogo local são aceitas. Exercícios não reconhecidos não são exibidos em inglês.
- A geração de treinos e as sugestões de substituição priorizam exercícios confirmados pela catálogo público externo, sem comprometer a quantidade mínima de movimentos de uma sessão.
- O catálogo associado é armazenado localmente e reutilizado offline. O cache é renovado periodicamente.
- Imagens, GIFs e vídeos da catálogo público externo não são utilizados, baixados nem armazenados. Demonstrações, instruções, equipamentos e nomes visíveis vêm do banco local Lonely Fit.
- Se a API estiver indisponível ou a correspondência for insuficiente, o gerador mantém o catálogo local completo como fallback.

## Versão
- `versionName`: 1.0.37
- `versionCode`: 38
- Base: Lonely Fit 1.0.36
