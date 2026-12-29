# Lonely Fit 1.0.30

## Correção dos testes da divisão muscular rotativa

- Atualizadas as expectativas do teste de nomes para corresponder ao ciclo de quatro dias implementado na 1.0.29: semana 1 `Costas e bíceps → Pernas → Costas e bíceps → Peito, ombros e tríceps`.
- Corrigido o teste de migração para construir uma rotina legada verdadeira com `generateLegacyForShareCode`, que representa a ordem anterior da 1.0.24. O teste agora compara a migração com a rotina atual gerada e confirma que os IDs originais e fichas manuais são preservados.
- A correção não muda a lógica de geração do treino; elimina duas expectativas antigas que não representavam o comportamento rotativo de três semanas.
- Versão Android: `versionCode 31`, `versionName 1.0.30`.

## Validação nesta sessão

- O gerador Kotlin e a sequência foram compilados isoladamente com `kotlinc`.
- Foi executada uma verificação de migração: rotina legada 1.0.24 → ciclo atual 1.0.30, mantendo os IDs estáveis.
- A execução integral de `testDebugUnitTest` ainda precisa ser confirmada no Windows com o SDK/Gradle configurados.
