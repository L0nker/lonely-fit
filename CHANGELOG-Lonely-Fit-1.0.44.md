# Lonely Fit 1.0.44

## Gerador adaptativo de treinos

- Introduzido `SmartWorkoutGenerator` como motor principal de criação e regeneração das fichas personalizadas.
- A divisão semanal agora possui mais famílias de combinação, escolhidas conforme a frequência de 2 a 6 dias e alternadas entre ciclos:
  - Membros superiores / pernas.
  - Costas e bíceps / pernas / peito, ombros e tríceps.
  - Peito e costas / pernas / bíceps e tríceps.
  - Peito e bíceps / pernas / costas e tríceps.
  - Rotações de 5 dias com sessões específicas de braços.
  - Rotações de 6 dias com PPL repetido ou combinações alternadas de superiores e pernas.
- A seleção individual de exercícios considera objetivo, idade, experiência, duração, local de treino, restrições, rotação e histórico recente de sessões.
- A análise do histórico considera frequência de uso, recência, séries concluídas, taxa de conclusão, repetições e cargas registradas. O gerador fornece orientação de execução e progressão conservadora; ele não aumenta cargas automaticamente.

## Recuperação entre sessões

- Adicionada uma matriz de fadiga por exercício que considera músculos principais e sinergistas relevantes (por exemplo, puxadas também recrutam bíceps; supinos também recrutam tríceps e deltoide anterior).
- O gerador valida todos os pares de sessões consecutivas e a transição entre o último treino de um ciclo e o primeiro do ciclo seguinte.
- Combinações com sobreposição muscular relevante são rejeitadas antes de serem salvas.
- Exercícios acessórios de core e cardio só são adicionados quando não comprometem a recuperação do próximo foco.
- Acrescentados exercícios locais alternativos para aumentar a variedade em academia e em casa, mantendo os IDs de demonstração do catálogo.

## Revisão semestral

- Mantida a recomendação para revisar o treino após seis meses da criação/renovação da ficha.
- Ao aceitar a revisão, o gerador cria outra combinação e preserva o histórico de sessões e as cargas locais salvas por exercício e série.
- A opção de manter a ficha atual continua disponível e adia a próxima recomendação.

## Testes e versão

- Testados 50 ciclos gerados em frequências de 2 a 6 dias, com rotações diferentes, sem sobreposição de fadiga entre sessões vizinhas ou na virada do ciclo.
- Testada seleção para academia e casa, restrições, variedade por histórico e mensagens de orientação por desempenho recente.
- Confirmados IDs de demonstração visual em todos os 58 exercícios do catálogo local.
- Compilação isolada dos módulos Kotlin do gerador concluída. A compilação Android/Gradle completa e os testes do projeto precisam ser confirmados no Windows com Android SDK configurado.

**versionName:** 1.0.44  
**versionCode:** 45  
**Base:** 1.0.43 (`versionCode` 44)
