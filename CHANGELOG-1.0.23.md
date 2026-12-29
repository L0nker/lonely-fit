# Lonely Fit 1.0.23

## Divisão muscular por sessão e recuperação entre dias

- A geração personalizada deixou de criar sessões genéricas de **Superior A/B** ou **Corpo inteiro**.
- Cada sessão agora trabalha no máximo três grupos musculares principais; **abdômen e cardio** são complementos e podem aparecer novamente conforme a frequência e o objetivo.
- A divisão padrão é organizada em **Costas e bíceps**, **Peito, ombros e tríceps** e **Pernas**.
- Frequência de 2 dias: **Costas, bíceps e pernas** + **Peito, ombros e tríceps**. Cada grupo principal aparece uma vez.
- Frequência de 3 dias: **Costas e bíceps A** → **Peito, ombros e tríceps A** → **Pernas A**.
- Frequência de 4 dias: PPL A + **Costas e bíceps B**.
- Frequência de 5 dias: PPL A + **Costas e bíceps B** + **Peito, ombros e tríceps B**.
- Frequência de 6 dias: PPL A/B. Nenhum grupo principal aparece em dias consecutivos e nenhum grupo principal passa de duas sessões na semana.
- Puxadas e remadas ficam agrupadas com bíceps; supinos/desenvolvimentos com ombros e tríceps; pernas permanecem em sessão própria.
- O cardio e o abdômen continuam distribuídos como complementos, respeitando objetivo, tempo, local e restrições.

## Atualização de fichas existentes

- Na primeira abertura, uma migração atualiza fichas personalizadas antigas somente quando todas estão marcadas como não modificadas pelo usuário.
- Fichas editadas manualmente não são sobrescritas; o conjunto inteiro é preservado para não misturar partes de divisões diferentes. Nesse caso, use **Gerar outro treino** para receber a nova organização.
- IDs das fichas são preservados durante a migração, mantendo a referência da próxima sessão e o histórico existente.

## Validação

- Teste Kotlin puro executado em **120 combinações** (6 objetivos × 5 frequências × 2 locais × 2 variações).
- Verificados: máximo de três grupos principais por sessão, ausência de repetição muscular em dias consecutivos e limite de duas exposições por grupo na semana.
- Reconstrução de códigos FIT, migração de fichas antigas e preservação de fichas editadas verificados no teste local.

**Versão:** 1.0.23 (`versionCode` 24).
