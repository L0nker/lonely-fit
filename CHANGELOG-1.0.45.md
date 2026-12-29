# Lonely Fit 1.0.45

## Calendário mensal na página Treinos

- Mantida a visualização semanal existente e adicionada uma grade mensal logo abaixo dela, na página **Treinos**.
- O calendário mensal começa na segunda-feira e ajusta automaticamente 4, 5 ou 6 linhas conforme os dias do mês.
- Cada data reutiliza a distribuição semanal configurada: treinos aparecem com número da ficha e foco muscular resumido; dias fixos aparecem como **Folga**.
- Adicionados controles para mês anterior, próximo mês e retorno ao mês atual.
- O dia atual recebe destaque visual; tocar em uma data com treino abre a ficha correspondente.
- A contagem mensal informa quantos treinos e dias de descanso estão programados no mês selecionado.
- A visão semanal, os dias de descanso e os botões de gerar/editar a rotina foram preservados.

## Testes e versão

- Adicionados testes para grade mensal segunda-feira-primeiro, meses de cinco e seis semanas e fevereiro bissexto.
- `versionName`: `1.0.45`.
- `versionCode`: `46`.
- Base: `1.0.44` (`versionCode` 45).
- A compilação Android completa e `testDebugUnitTest` precisam ser executados no Windows com Android SDK e Gradle configurados; o ambiente de preparação não dispõe do cache Gradle/Android SDK para executar a suíte completa.
