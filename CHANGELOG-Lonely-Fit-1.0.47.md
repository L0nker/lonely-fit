# Lonely Fit 1.0.47

## Correção dos testes de equipamento doméstico

- Corrigido `WorkoutAlternativesTest.homeAlternativesOnlyUseHomeEquipment`: o teste agora reconhece garrafas e miniband como equipamentos válidos para treino em casa, conforme a regra já implementada em `WorkoutCatalog.isAvailableAtPlace`.
- Atualizado também o teste de regressão das fichas domésticas para usar a mesma lista de equipamentos permitidos.
- A lógica de produção não foi relaxada: exercícios de academia continuam excluídos do modo **Em casa**.

## Identificação

- `versionName`: `1.0.47`.
- `versionCode`: `48`.
- Base: `1.0.46` (`versionCode` 47).

## Validação

- Inspecionada a falha reportada: `homeAlternativesOnlyUseHomeEquipment`, linha 27. A asserção estava desatualizada porque não listava garrafas e miniband, embora ambos já fossem aceitos pelo filtro de equipamentos domésticos.
- Os dois testes com lista duplicada foram alinhados ao catálogo.
- A suíte Gradle completa e `assembleDebug` não foram executados neste ambiente, pois o Gradle 9.6.0 não está instalado/cacheado e não há disponibilidade de rede para baixá-lo.
