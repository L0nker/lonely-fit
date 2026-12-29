# Lonely Fit 1.0.42

## Detalhe das fichas
- Removido o botão **Adicionar exercícios** da tela de detalhes da ficha.
- Removido o botão **Remover da ficha** dos cartões de exercícios.
- Mantidas as ações **Exercício similar**, **Pular** e **Usar exercício original**, além da regeneração individual das fichas da distribuição personalizada.
- A montagem e edição detalhada continuam concentradas no fluxo **Montar treino personalizado**, evitando controles duplicados no detalhe da ficha.
- Ajustada a mensagem exibida quando todos os exercícios foram marcados para pular, orientando a reativar um exercício em vez de sugerir adicionar um novo.

## Calendário semanal
- Substituído o antigo conjunto de cartões em linhas de quatro por um calendário de sete colunas, de segunda a domingo.
- Cada dia exibe a abreviação do dia da semana, a posição do treino na sequência e o foco muscular resumido.
- Dias de descanso recebem tratamento visual próprio e legenda separada.
- Mantido o toque nos dias de treino para abrir a ficha correspondente.
- Mantidos os botões **Gerar novo treino geral** e **Montar treino personalizado** abaixo do calendário.

## Versão
- `versionName`: `1.0.42`.
- `versionCode`: `43`.
- Base: `1.0.41` (`versionCode` 42).

## Validação
- Conferidas as referências aos controles removidos e a estrutura dos delimitadores Kotlin.
- A compilação Gradle/Android completa não foi executada neste ambiente, pois não há Android SDK nem distribuição Gradle 9.6.0 em cache.
