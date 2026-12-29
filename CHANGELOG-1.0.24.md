# Lonely Fit 1.0.24

## Títulos exibem somente os grupos musculares

- Removidos os sufixos A/B dos títulos das fichas personalizadas. As variações continuam diferentes na seleção de exercícios, mas a interface mostra apenas o foco: **Costas e bíceps**, **Peito, ombros e tríceps** ou **Pernas**.
- A ordem da sequência permanece a mesma, assim como a agenda semanal, a alternância circular e os códigos FIT das fichas independentes reconstruídas pelo gerador.

## Biblioteca pronta limitada a três grupos principais

- As antigas fichas genéricas **Corpo inteiro A/B** e **Superior A** foram substituídas por sessões específicas de **Costas e bíceps** e **Peito, ombros e tríceps**.
- A ficha **Inferior A** agora aparece simplesmente como **Pernas**.
- A ficha de força passou a focar peito, ombros e tríceps.
- A ficha em casa passou a focar pernas, peito e tríceps, mantendo cardio e abdômen como complementos.
- Foi adicionado teste de catálogo para garantir que todas as fichas prontas tenham no máximo três grupos musculares principais.

## Compatibilidade e migração

- Adicionada uma migração única para tirar os sufixos A/B das rotinas personalizadas não modificadas da versão 1.0.23.
- A migração preserva IDs e posição das fichas, bem como histórico e próxima sessão programada.
- Rotinas com qualquer alteração manual continuam intactas; nenhuma troca ou remoção feita pelo usuário é sobrescrita.
- Os códigos FIT continuam válidos para fichas independentes não modificadas. Edições continuam invalidando o compartilhamento independente, conforme a regra da 1.0.22.

## Verificações

- Divisão personalizada verificada em 120 combinações de objetivo, frequência, local e variação.
- Validado: no máximo três grupos principais por sessão, nenhum grupo principal em sessões consecutivas e no máximo duas exposições por semana.
- Conferidos os nomes de todas as divisões e a reconstrução por código FIT.
- Validada a migração de rotinas antigas, a preservação de IDs e a proteção de fichas alteradas manualmente.
- XML e integridade do pacote serão conferidos na entrega.

**Versão:** 1.0.24 (`versionCode` 25).
