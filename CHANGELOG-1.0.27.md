# Lonely Fit 1.0.27

## Dias de descanso proporcionais à frequência

- Agora o usuário seleciona os dias fixos de descanso, não apenas um único dia.
- A quantidade é calculada como `7 - dias de treino por semana`: 6 dias de treino deixam 1 descanso; 4 dias de treino deixam 3 descansos.
- O questionário exige exatamente a quantidade correspondente antes de avançar.
- A seleção é salva no perfil e reaproveitada ao revisar as preferências.
- Ao mudar a frequência, os dias escolhidos são preservados sempre que possível e a lista é ajustada ao novo total.
- Perfis anteriores com um único `preferredRestDay` são compatíveis e recebem dias adicionais por uma distribuição equilibrada.

## Biblioteca com rolagem única

- Removido o layout com painel de distribuição fixo e lista inferior em rolagem independente.
- Cabeçalho, grade semanal, busca, importação, filtros e cartões passam a integrar uma única `LazyColumn`.
- O cartão semanal ficou mais compacto e mostra todos os descansos como `DESCANSO`, sem a categoria intermediária `RECUPERAÇÃO`.
- Dias sem descanso fixo passam a receber as sessões previstas na frequência semanal.

## Perfil e versão

- A tela Meu perfil exibe a frequência semanal e a lista de descansos fixos.
- Versão Android: `1.0.27` (`versionCode` 28).

## Validação deste pacote

- `WorkoutSequence.kt` compilado isoladamente com `kotlinc`; 10 testes direcionados da sequência executados e aprovados fora do Gradle.
- Exercitados os cálculos para 2, 3, 4, 5 e 6 dias de treino: a agenda retornou exatamente 7 dias e os totais de descanso esperados.
- Testes unitários de regressão foram adicionados para seleção múltipla, 6/1, 4/3, compatibilidade com perfil antigo e mudança de frequência.
- A execução completa do Gradle não foi possível neste ambiente porque o wrapper 9.6.0 não conseguiu alcançar `services.gradle.org`; a compilação Android completa continua pendente.
