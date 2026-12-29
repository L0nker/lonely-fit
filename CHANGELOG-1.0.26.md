# Lonely Fit 1.0.26

## Correções de compilação

- O teste `PersonalizedMuscleSplitTest` agora utiliza `WorkoutShareCode.encodeShortIndependent(plan, profile)`, valida que o código independente foi gerado e verifica o retorno de `decode`. A chamada obsoleta a `WorkoutShareCode.encode` foi removida.
- O teste `WeightHistoryTest` agora desempacota explicitamente o resultado anulável de `WeightHistory.changeFromFirst` antes de usar a comparação de `Double` com tolerância.

## Limpeza de avisos de API

- `Divider` foi substituído por `HorizontalDivider` nas telas Material 3.
- O ícone de voltar usa a variante AutoMirrored em telas que podem ser espelhadas.
- As localidades pt-BR usam `Locale.forLanguageTag("pt-BR")`, evitando o construtor Java obsoleto.
- O número de versão apresentado na tela de perfil foi atualizado.

A versão 1.0.26 mantém as funcionalidades, as rotinas, a agenda e a compatibilidade de códigos da 1.0.25.

**Versão:** 1.0.26 (`versionCode` 27).
