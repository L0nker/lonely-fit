# Lonely Fit 1.0.35

## Distribuição semanal e montagem da rotina

- Adicionados, na parte inferior da **Distribuição semanal**, os botões **Gerar novo treino geral** e **Montar treino personalizado**.
- **Gerar novo treino geral** gera uma nova ficha para cada dia de treino com base no perfil salvo (objetivo, perfil de treino, idade, tempo máximo, frequência, local, experiência e restrições). Os dias fixos de descanso são mantidos. Antes de substituir a rotina, o app exibe uma confirmação avisando que as fichas personalizadas atuais, inclusive edições manuais, serão substituídas.
- **Montar treino personalizado** abre um editor da semana com os sete dias. Cada dia de treino abre o editor de exercícios daquele dia; os exercícios atuais vêm pré-selecionados e podem ser removidos ou complementados. Após salvar, o usuário volta ao editor semanal para continuar em outro dia.
- Os dias fixos de descanso aparecem como **Descanso fixo** e não oferecem edição de ficha.
- A edição mantém o ID estável da ficha, preservando a ligação com a posição daquele dia no calendário e a sequência de treinos.
- Removido do detalhe individual o botão **Gerar outro treino**. A ação de gerar novamente todas as fichas foi centralizada na distribuição semanal.

## Versão

- `versionName`: `1.0.35`.
- `versionCode`: `36`.
- O fonte foi inspecionado e a verificação sintática Kotlin não encontrou erros de parsing. A compilação Android completa precisa ser confirmada no Windows com Android SDK e Gradle 9.6.0 disponíveis.
