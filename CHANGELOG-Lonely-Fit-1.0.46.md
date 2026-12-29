# Lonely Fit 1.0.46

## Equilíbrio semanal por perfil
- A contagem de exposições semanais de Peito, Costas, Ombros e Pernas passa a ser feita pelos rótulos reais de `WorkoutMuscleGroups.labels` nos exercícios selecionados.
- Perfil Masculino: com 3 ou mais dias, todos os grupos principais aparecem ao menos uma vez. Pernas não pode superar Peito ou Costas; em 4 e 5 dias, Pernas fica limitada a uma exposição. Em 6 dias, Pernas pode aparecer duas vezes somente quando Peito e Costas também aparecem duas vezes. Nenhum grupo principal ultrapassa duas exposições.
- Perfil Feminino: preservada a ênfase em pernas e glúteos, com pelo menos duas exposições de Pernas nas rotinas de 4 a 6 dias e máximo de duas.
- Os blueprints de 5 dias mantêm a base de quatro focos e giram a quinta sessão por `rotationWeek` entre Costas/bíceps, Peito/tríceps e Ombros, nunca Pernas. A ordem é encontrada por busca determinística com backtracking, verificando também o par entre a última e a primeira sessão. As exposições resultantes são: rotação 0 (Peito 1, Costas 2, Ombros 1, Pernas 1); rotação 1 (Peito 2, Costas 1, Ombros 1, Pernas 1); rotação 2 (Peito 1, Costas 1, Ombros 2, Pernas 1).
- O ciclo masculino de 6 dias usa Costas e bíceps / Pernas / Peito e tríceps / Costas e bíceps / Pernas / Ombros.

## Recuperação muscular e composição dos blueprints
- A validação de recuperação usa os exercícios reais e inclui músculos sinergistas, com verificação cíclica entre sessões consecutivas.
- Desenvolvimento é contado como Ombros e Tríceps. Na rotação de cinco dias com sessão extra de Peito/tríceps, o dia-base de Ombros é executado como deltoide posterior isolado, sem Desenvolvimento, para preservar a sessão de Ombros sem sobrepor Tríceps com os dois dias de Peito/tríceps.
- A rotação de cinco dias com foco extra de Ombros separa o deltoide posterior da sessão de ombros com Desenvolvimento.
- A classificação de crucifixo inverso/deltoide posterior foi separada da classificação de crucifixo de peito, corrigindo a contagem de exposição e fadiga.

## Catálogo e determinismo
- Catálogo local ampliado para 75 exercícios, incluindo novas variações de puxada, remada e deltoide posterior para academia e treino em casa.
- O SmartWorkoutGenerator utiliza somente o catálogo local para seleção, sem depender do cache externo antigo do aparelho. As sugestões de exercício similar são resolvidas pelo catálogo local.
- As estatísticas de histórico usam a data mais recente presente nos próprios registros como referência, mantendo a geração determinística para entradas iguais.

## Testes e validação
- 18/18 testes isolados do SmartWorkoutGenerator passaram.
- 60 combinações de perfil, local, frequência e rotação (2 perfis × 2 locais × 5 frequências × 3 rotações) passaram no validador de exposição e de recuperação cíclica.
- A suíte Gradle completa (`testDebugUnitTest`) e o APK (`assembleDebug`) não foram executados neste ambiente, porque o Gradle 9.6.0 não pôde ser baixado devido a falha de DNS em `services.gradle.org`.
- Os testes isolados compilaram os módulos Kotlin do gerador, catálogo, grupos musculares e testes com um stub local da camada remota legada. Portanto, não substituem a compilação Android completa nem testes reais de integração/rede.

**versionName:** `1.0.46`  
**versionCode:** `47`  
**Base:** Lonely Fit `1.0.45`.
