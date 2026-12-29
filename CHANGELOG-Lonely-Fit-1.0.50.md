# Lonely Fit 1.0.50

## Correções após a validação no Windows

- Unificou a programação semanal de cardio e core para todos os objetivos, respeitando a frequência de acessórios definida pela rotina e pelo perfil de treino.
- Incluiu uma dose curta de cardio de baixa intensidade também nas fichas de força, com duração proporcional ao tempo máximo da sessão.
- Reforçou a seleção da ficha feminina de membros inferiores para preservar um exercício direto de glúteos e a abdução de quadril, inclusive na versão para casa com miniband.
- Corrigiu as substituições de exercícios para treino em casa: desenvolvimento com garrafas e elevação lateral com garrafas agora preservam a identificação do grupo de ombros.
- Ajustou a revisão de ficha para selecionar variantes realmente diferentes, em vez de apenas permutar exercícios que já estavam no mesmo conjunto.
- Mapeou as novas variantes de puxada/remada e bíceps para alternativas compatíveis com treino em casa.

## Validação executada

- 138 verificações direcionadas passaram em harness Kotlin isolado, incluindo os cenários que falharam no relatório da versão 1.0.49, todos os seis objetivos e rotinas de 2 a 6 dias.
- A verificação incluiu a separação dos grupos musculares, recuperação entre sessões, foco inferior feminino, pareamento PPL em casa, revisão da combinação de exercícios e frequência de cardio/core.
- O teste completo do Gradle/Android e a geração do APK ainda precisam ser executados no ambiente Windows com o Android SDK configurado.
