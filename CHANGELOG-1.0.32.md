# Lonely Fit 1.0.32

## Página Início
- O destaque principal agora é identificado como **Próximo treino da sua semana** e vem da sequência personalizada salva no perfil.
- A seção **Escolha seu próximo treino** foi substituída por **Na sequência da sua distribuição**, que exibe todas as fichas personalizadas previstas para a frequência semanal, em ordem circular.
- A tela usa a mesma sequência avançada ao concluir cada sessão; não sugere fichas genéricas da biblioteca quando existe uma distribuição personalizada.
- O botão **Ver semana** leva à biblioteca para consultar toda a distribuição semanal e os dias fixos de descanso.
- Caso o ID salvo para o próximo treino não exista mais, a tela retoma com segurança a primeira ficha personalizada.

## Perfil
- Removido o ícone de câmera sobreposto à foto.
- A própria foto ou avatar continua sendo a área de toque que abre as opções de adicionar/alterar e remover foto.

## Testes e versão
- Adicionados testes unitários para ordem a partir do ID atual, sequência circular, ID inválido/ausente e limite de resultados.
- `versionName`: `1.0.32`.
- `versionCode`: `33`.
- A compilação Android completa deve ser confirmada no Windows com Android SDK configurado.
