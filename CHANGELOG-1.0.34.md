# Lonely Fit 1.0.34

## Pular um exercício específico, sem pular o treino inteiro
- Na tela de detalhes de uma ficha aberta pela distribuição semanal, cada exercício agora tem a ação **Pular este exercício hoje**. Exemplo: retirar o supino da sessão atual sem apagar o supino da ficha recorrente.
- O exercício marcado continua visível com indicação **Pulado hoje** e a ação muda para **Incluir novamente hoje**, permitindo desfazer antes de iniciar.
- Ao iniciar a sessão, os exercícios marcados são omitidos apenas daquela execução. A ficha programada, as semanas futuras e os exercícios não selecionados permanecem inalterados.
- A seleção temporária persiste ao navegar entre o detalhe e a execução e é limpa ao salvar a sessão.
- O botão **Pular esta sessão** foi removido do rodapé do detalhe ligado à distribuição semanal. A ação **Pular hoje** da página Início permanece disponível para quem deseja avançar sem registrar uma sessão.
- O controle de remoção permanente foi renomeado para **Remover da ficha**, separando-o claramente do pulo temporário.

## Testes e versão
- Adicionados testes para resolver os nomes de exercícios selecionados aos índices corretos da sessão e ignorar nomes inexistentes.
- `versionName`: `1.0.34`.
- `versionCode`: `35`.
- Confirmar `testDebugUnitTest` e instalação em aparelho Android no Windows.
