# Lonely Fit 1.0.25

## Divisão muscular e recuperação

- A ordem padrão agora alterna Costas/bíceps → Pernas → Peito/ombros/tríceps.
- As rotinas de 4, 5 e 6 dias variam os exercícios sem colocar novamente o mesmo bloco principal em sessões consecutivas.
- O gerador continua considerando idade, objetivo, tempo máximo, frequência semanal, nível, local e restrições informadas.
- A migração troca apenas rotinas personalizadas não editadas; fichas alteradas manualmente permanecem intactas.

## Descanso e agenda semanal

- O perfil passa a armazenar o dia fixo de descanso escolhido no questionário. Perfis antigos recebem domingo como padrão.
- A agenda seleciona os dias de treino restantes com espaçamento equilibrado e usa os dias livres adicionais para recuperação.
- A grade semanal fica em duas linhas compactas e não usa rolagem horizontal. A lista de treinos rola separadamente abaixo dela.

## Demonstrações

- Foram adicionados IDs visuais para Elevação de panturrilha, Flexão pike, Mobilidade torácica e Mobilidade de quadril.
- O treino em casa recebeu variações de remada unilateral com mochila, pullover com mochila e rosca alternada com garrafas para evitar a repetição de apenas um movimento ao substituir exercícios de academia.
- Falhas em GIFs ou quadros WebP acionam tentativas sequenciais de demonstrações alternativas do mesmo padrão muscular. Os 45 IDs de demonstração usados no catálogo foram conferidos na coleção de mídia.
- As demonstrações WebP continuam usando transição animada entre quadros e exigem conexão na primeira carga; mídias já cacheadas podem continuar disponíveis offline.

## Compatibilidade de compartilhamento

- Novas receitas personalizadas recebem códigos `FIT2-XXXXXX`.
- Códigos `FIT-XXXXXX` emitidos pela 1.0.24 mantêm a ordem anterior ao serem importados.
- Códigos FIT de treinos prontos mantêm o formato e o índice estável anterior.

## Verificação

- Os arquivos XML e configurações do projeto foram mantidos a partir da base 1.0.24.
- O código e os testes de unidade foram atualizados para cobrir a nova ordem, os dias de descanso selecionados, os IDs de demonstração e a compatibilidade de códigos FIT antigos.
- A compilação Gradle e os testes automatizados não puderam ser executados neste ambiente: o wrapper precisa baixar a distribuição Gradle e não há Android SDK configurado. A compilação final do APK permanece pendente no Windows/Android Studio.

**Versão:** 1.0.25 (`versionCode` 26).
