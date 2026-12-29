# Lonely Fit 1.0.33

## Pular treino do dia
- A página Início agora oferece **Pular hoje** no cartão do próximo treino, sempre com confirmação.
- O detalhe da ficha também oferece **Pular treino de hoje**, com confirmação.
- Pular uma sessão avança a referência da próxima ficha personalizada, sem criar uma sessão no histórico e sem apagar ou alterar o plano pulado.

## Editar a ficha de um dia da distribuição
- Ao abrir um dia da distribuição semanal, o detalhe mostra a ficha completa e agora oferece **Adicionar exercícios**.
- O seletor permite buscar por nome ou grupo muscular, selecionar mais de um exercício e incluí-los na ficha existente.
- A ação **Montar do zero** abre o criador de fichas com seleção vazia, preservando o identificador do dia programado. Salvar substitui a ficha daquele dia, sem criar um slot duplicado.
- Edições em fichas personalizadas preservam o ID estável, para a distribuição semanal continuar apontando para o dia correto.

## Pular exercício durante a sessão
- Cada exercício em execução tem a ação **Pular exercício**, com confirmação.
- O exercício sai apenas da sessão atual; a ficha programada não é alterada.
- Séries já concluídas do exercício pulado continuam no histórico. Séries não realizadas são excluídas do registro.
- O progresso passa a desconsiderar as séries não realizadas do exercício pulado, mantendo as séries já concluídas na contagem.
- Os grupos musculares em execução são atualizados após o pulo.

## Versão e validação
- `versionName`: `1.0.33`.
- `versionCode`: `34`.
- A fonte foi atualizada sobre a 1.0.32. A compilação Android completa não foi executada neste ambiente porque não há Android SDK/Gradle 9.6.0 disponível; confirmar `testDebugUnitTest` e `assembleDebug` no Windows.
