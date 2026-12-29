# Lonely Fit 1.0.9

## Nomes objetivos para as fichas

- As rotinas personalizadas passam a exibir somente o conteúdo treinado: **Superior A**, **Inferior A**, **Empurrar A**, **Puxar A**, **Pernas A** e equivalentes.
- A biblioteca padrão também usa títulos mais diretos, como **Superior A**, **Inferior A**, **Empurrar**, **Puxar**, **Pernas**, **Força** e **Corpo inteiro em casa**.
- O aviso da sequência não acrescenta o prefixo genérico “Treino A”.
- Nomes salvos anteriormente como “Treino A · Superior A” são normalizados na leitura, inclusive nos registros históricos, sem alterar o conteúdo dos treinos.

## Demonstrações animadas restauradas

- Removido o player Media3 que apresentava “Vídeo ainda não disponível”.
- Restaurada a animação de execução com alternância suave entre as poses inicial e final WebP da biblioteca `MarvinNazari/exercise-images`.
- Os pixels próximos do preto são integrados ao painel do tema ativo, removendo a aparência de quadrado preto.
- O componente usa um único recorte arredondado, sem card interno, padding adicional ou legenda em uma linha separada.
- Mantida a proporção da ilustração com `ContentScale.Fit`, para não cortar cabeça, pés ou equipamento. A cor do fundo acompanha o card e evita barras contrastantes.
- GIFs animados verdadeiros continuam suportados pelo Coil 3 quando o modelo do exercício disponibiliza uma URL de GIF.

## Persistência e compatibilidade

- Application ID preservado: `com.lonelyfit.app`.
- `minSdk 26`, `targetSdk 36` e `compileSdk 37.1` preservados.
- `versionCode 10`, `versionName 1.0.9`.
- Dados do perfil, treinos personalizados, histórico, sequência e progressão permanecem armazenados como antes.

## Validação

- Testes de nomenclatura adicionados para divisões Upper/Lower e Empurrar/Puxar/Pernas.
- Verificação estrutural do projeto, imports e arquivo ZIP executadas.
- A compilação Android completa precisa ser confirmada no Windows com Android SDK/Gradle configurados.
