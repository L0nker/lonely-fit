# Lonely Fit 1.0.36

## Regeneração individual mantendo a divisão muscular
- O detalhe de cada dia personalizado agora oferece **Gerar novo treino para este dia**.
- A nova ficha usa o mesmo índice da distribuição semanal e preserva nome, foco muscular e ID estável do dia. As demais fichas não são alteradas.
- A ação solicita confirmação e informa que mudanças manuais na ficha daquele dia serão substituídas.

## Exercício similar e pular exercício
- **Exercício similar** fica ao lado de **Pular hoje** no cartão individual.
- As sugestões trabalham o mesmo grupo muscular, respeitam academia/treino em casa e as restrições do perfil, e não repetem exercícios já presentes na ficha.
- A substituição vale apenas para a sessão atual e pode ser desfeita com **Usar exercício original**.
- **Pular hoje** continua omitindo somente aquele exercício na sessão atual; **Remover da ficha** continua sendo a remoção permanente.

## Descrições e navegação
- Descrições de treino encurtadas para destacar o foco do dia sem blocos extensos de texto.
- Gestos horizontais na navegação principal: esquerda avança entre Início, Treinos, Evolução e Perfil; direita retorna.
- Cartões dos dias na distribuição semanal mais compactos.

## Duração mínima e escala de volume
- Duração de fichas completas normalizada para no mínimo 45 minutos.
- Quantidade de exercícios escala com o tempo escolhido: 5 para 45 min, 6 para 60 min e até 7 acima de 60 min.
- O gerador calcula os acessórios e o volume usando a duração normalizada.
- Onboarding e criação manual passam a usar mínimo de 45 minutos.
- Migração única ajusta perfis antigos e fichas não editadas. Fichas modificadas pelo usuário são preservadas; quando necessário, somente a duração mínima declarada é elevada.

## Identificação
- `versionName`: 1.0.36
- `versionCode`: 37
- Application ID: `com.lonelyfit.app`

## Validação
- Módulos Kotlin de dados/geração compilados isoladamente com `kotlinc`.
- Verificados em harness 120 combinações de regeneração por dia, distribuição muscular e perfil, além de 7 valores de duração e sugestões alternativas para supino.
- A compilação Android completa e a instalação no dispositivo ainda precisam ser confirmadas no Windows com Android SDK e Gradle configurados.
