# Lonely Fit 1.0.57

## Correção dos testes de pré-carga de mídia

- Corrigidos dois cenários de teste em `ExerciseMediaPrefetchQueueTest` que usavam nomes de exercícios oficiais com IDs/GIFs artificiais incompatíveis com a regra de mídia canônica.
- Exercícios oficiais nos testes agora confirmam que `WorkoutCatalog` prevalece sobre `demoId` obsoleto salvo em fichas antigas.
- O teste de URL GIF personalizada passou a usar um exercício de teste fora do catálogo, que é o cenário suportado para mídia personalizada.
- Não houve alteração no comportamento de produção da fila de mídia.

## Versão

- `versionName`: `1.0.57`
- `versionCode`: `58`
- Base: Lonely Fit `1.0.56`.

## Validação

- Revisão estática confirmou que os dois testes agora exercitam os contratos corretos de mídia canônica e mídia personalizada.
- A suíte Gradle completa e a compilação APK precisam ser executadas no Windows com Android SDK configurado.
