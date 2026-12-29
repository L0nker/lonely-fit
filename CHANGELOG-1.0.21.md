# Lonely Fit 1.0.21

## Distribuição semanal visível, símbolo restaurado e códigos FIT curtos

- Adicionada a seção **Distribuição semanal** no topo da biblioteca de treinos, com a ordem dos dias da ficha personalizada, grupos musculares efetivamente envolvidos e acesso direto a cada dia.
- Restaurado o símbolo horizontal original do halter. O vetor foi reduzido e centralizado no viewport adaptativo, ampliando o espaço transparente e mantendo margens uniformes.
- O compartilhamento de fichas independentes passou ao formato curto `FIT-XXXXXX`, por exemplo `FIT-8K29PX`.
- Fichas geradas pelo aplicativo usam um código compacto que recria a mesma sessão de forma determinística em outro Lonely Fit; treinos fixos da biblioteca usam códigos estáveis do catálogo.
- Fichas modificadas manualmente ou criadas pelo usuário não exibem código de compartilhamento. Ao trocar ou remover exercícios, a ficha passa a ser marcada como modificada e perde o código independente.
- Fichas independentes importadas preservam o código original e podem ser compartilhadas novamente enquanto não forem modificadas.
- O importador reconhece os novos códigos `FIT-XXXXXX` e mantém leitura dos códigos longos `LF1` antigos apenas para compatibilidade.
- Histórico, pesagens, cargas, registros de séries e nome do atleta não são incluídos nos códigos. A receita compacta de fichas personalizadas carrega somente os parâmetros estritamente necessários para reconstruir a sessão (objetivo, faixa de ajuste etário, duração disponível, frequência, nível, local, restrições selecionadas, revisão e dia da rotina).
- Persistência atualizada para salvar as fichas geradas e os metadados de independência/modificação, com migração conservadora dos dados antigos.

**Versão:** 1.0.21 (`versionCode` 22).
