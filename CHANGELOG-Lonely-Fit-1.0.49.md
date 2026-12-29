# Lonely Fit 1.0.49

## Correção de compilação Android
- Corrigido o erro `Smart cast to 'FitnessProfile' is impossible, because 'fitnessProfile' is a delegated property` em `MainActivity.kt`, no diálogo de revisão semestral.
- O perfil delegado do Compose é capturado na variável local estável `reviewProfile`; a condição de nulidade e a leitura de `goal` usam a mesma referência.
- Preservadas as regras de treino, a projeção semanal, o catálogo local e os dados persistidos da versão 1.0.48.

## Versão
- `versionName`: 1.0.49.
- `versionCode`: 50.
- Base: Lonely Fit 1.0.48.

## Validação
- O trecho corrigido foi inspecionado no código-fonte e o pacote foi verificado quanto à integridade ZIP.
- A suíte Gradle não pôde ser executada neste ambiente: o wrapper tentou baixar Gradle 9.6.0 de `services.gradle.org`, mas a resolução DNS falhou (`UnknownHostException`). Portanto, esta entrega corrige o erro mostrado, mas a compilação Android completa ainda precisa ser confirmada no Windows.
