# Lonely Fit 1.0.48

## Gerador com prescrição por objetivo
- Prescrição determinística para Emagrecimento, Hipertrofia, Definição, Força, Condicionamento e Bem-estar.
- O objetivo altera faixa de repetições, descanso, séries, proporção composto/isolado, cardio/core e quantidade de exercícios pelo orçamento de tempo.
- Seleção de exercícios e ordem de blueprint usam preferências do objetivo, mantendo restrições, recuperação cíclica e equilíbrio muscular.
- Força limita exercícios e usa descansos longos; Condicionamento usa maior densidade e cardio/core; Bem-estar inclui mobilidade e orientação para encerrar antes da falha.
- A revisão semestral apresenta critérios alinhados ao objetivo.

## Visão semanal por ponteiro
- Removido o calendário mensal, seus composables, estados e testes. A visão semanal permanece.
- Nova função pura `WorkoutSequence.projectWeek` calcula a semana com o ponteiro circular, dias fixos de folga, histórico e data local da última resolução.
- O ponteiro avança somente ao finalizar uma sessão ou pular o treino. Iniciar/abandonar não altera a sequência.
- Faltas deslocam os treinos pendentes sem mover as folgas fixas. Treinos em dias de folga avançam a sequência.
- `WorkoutLog` agora persiste `planId` e `endedAt`; a data resolvida usa o término local da sessão, inclusive após meia-noite.
- IDs das fichas, códigos de compartilhamento e migrações anteriores foram preservados.

## Remoção integral da integração Wger
- Removidos cliente HTTP, sincronização, endpoints, parser, catálogo remoto, matcher e testes específicos da integração.
- O catálogo local assume pesquisa, mapeamento de músculos, filtros por equipamento/local/restrições, priorização e exercícios similares.
- A atualização limpa os arquivos e preferências da antiga integração em dispositivos que já a utilizaram.
- A permissão de internet permanece apenas para recursos independentes de mídia/demonstração do aplicativo, não para dados de exercícios.

## Testes e validação
- 44 testes direcionados executados em harness Kotlin isolado: sequência/projeção semanal, gerador, catálogo local e prescrições.
- 360 combinações de perfil foram geradas com validação de equilíbrio muscular e recuperação cíclica.
- `./gradlew testDebugUnitTest` e `assembleDebug` não puderam ser executados neste ambiente porque o wrapper não conseguiu resolver `services.gradle.org` (DNS). Executar ambos no Windows com Android SDK e Gradle disponíveis.

**versionName:** 1.0.48  
**versionCode:** 49  
**Base:** 1.0.47.
