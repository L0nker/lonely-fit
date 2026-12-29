# Lonely Fit 1.0.40

## Catálogo catálogo público externo e uso offline
- Limitada a integração a consultas públicas sem conta, login, token ou chave de API.
- Sincroniza o catálogo expandido `exerciseinfo` em uma única consulta paginada e o catálogo de idiomas para reconhecer traduções PT-BR quando disponíveis.
- Armazena exercícios, nomes, descrições em português disponíveis, categorias, músculos principais e secundários, equipamentos e grupos de variação em um snapshot JSON no armazenamento privado do aparelho.
- Variações da catálogo público externo são usadas para priorizar alternativas equivalentes já existentes no banco local Lonely Fit.
- Músculos principais e secundários em cache são usados para ordenar os candidatos conforme o foco PULL, PUSH, LEGS ou PULL + LEGS, preservando a ordem original quando não há metadados suficientes.
- O cache é carregado imediatamente no início do app, fica disponível offline após a primeira sincronização bem-sucedida e é renovado a cada sete dias.
- Campos e URLs de imagens, miniaturas, GIFs e vídeos são ignorados; nenhuma mídia da catálogo público externo é baixada ou exibida.
- Dados que exigem autenticação, como rotinas pessoais e configurações de séries, repetições, descanso e carga, não são usados. As prescrições continuam no gerador local, sem alegar que são fornecidas anonimamente pela catálogo público externo.
- Mantido o fallback integral para o catálogo local se não existir cache ou se a API estiver indisponível.

## Versão
- `versionName`: 1.0.40
- `versionCode`: 41
- Base: Lonely Fit 1.0.36; integração pública iniciada em 1.0.37.
