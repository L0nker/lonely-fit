# Lonely Fit Android

Aplicativo Android nativo para planejar, executar e acompanhar treinos. A interface é em português do Brasil, os dados do usuário são mantidos localmente no aparelho e as demonstrações de exercícios funcionam sem conexão com a internet.

## Versão distribuída

| Campo | Valor |
|---|---|
| Versão | **1.0.64** |
| `versionCode` | `63` |
| `applicationId` | `com.lonelyfit.app` |
| Linguagem | Kotlin |
| Interface | Jetpack Compose + Material 3 |
| Armazenamento | Preferências e arquivos privados do aplicativo |
| API mínima do Android | 26 (Android 8.0) |
| API alvo | 36 |
| API de compilação | Android 37.1, conforme configuração Gradle |

## O que o aplicativo oferece

- Onboarding para configurar objetivo, perfil de treino, idade, tempo de sessão, frequência semanal, experiência, local de treino e restrições informadas.
- Geração de rotinas personalizadas e biblioteca de fichas prontas, com opções para criar, editar, reorganizar e regenerar sessões.
- Biblioteca de exercícios com instruções passo a passo, equipamento, séries, repetições, descanso e demonstração visual.
- Execução de sessões com registro de séries, cargas, repetições, descanso e conclusão dos exercícios.
- Histórico de sessões, acompanhamento de evolução e registro de peso corporal.
- Perfil local, foto de perfil, nome e alternância entre tema claro e escuro.

Os exercícios selecionáveis pelo catálogo do aplicativo são exatamente os 75 nomes listados na seção [Biblioteca oficial de exercícios](#biblioteca-oficial-de-exercícios). Não há catálogo externo para ampliar essa lista.

## Fonte única das demonstrações

O arquivo `Gifs.zip` fornecido para o projeto é a **única fonte autorizada de mídia de exercícios**. Os 75 exercícios foram associados individualmente às suas pastas originais. Não são utilizadas fontes alternativas.

Para cada exercício, o aplicativo inclui os três arquivos oficiais:

- `demo.gif`: demonstração animada principal.
- `start.webp`: quadro inicial oficial, utilizado somente como contingência local.
- `end.webp`: quadro final oficial, utilizado somente como contingência local.

Isso totaliza **75 GIFs, 75 imagens iniciais e 75 imagens finais**, ou 225 arquivos de mídia. Os arquivos mantêm a resolução original de **478 × 356 pixels** e foram copiados sem alteração do pacote enviado. O aplicativo não baixa demonstrações, não consulta APIs ou CDNs de exercícios, não usa vídeos de terceiros e não gera substitutos. Se um arquivo oficial estiver ausente ou inválido, a tela informa que a demonstração está indisponível, em vez de mostrar um movimento diferente.

A biblioteca está empacotada em:

```text
app/src/main/assets/exercise_media/
├── pack-version.txt
└── official/
    ├── <chave-do-exercicio>/
    │   ├── demo.gif
    │   ├── start.webp
    │   └── end.webp
    └── ...
```

O mapeamento entre nome do exercício e pasta de origem é centralizado em `OfficialExerciseMediaCatalog.kt`. Esse catálogo funciona como uma lista de permissão: nomes que não constam nele não recebem demonstração alternativa.

### Regra de catálogo fechado

- Somente os 75 exercícios com mídia correspondente no `Gifs.zip` são oferecidos.
- Não adicionar exercícios sem um conjunto oficial `demo.gif`, `start.webp` e `end.webp`.
- Não inserir endereços de mídia externos, fontes remotas, catálogos de terceiros, vídeos ou GIFs gerados separadamente.
- Para adicionar ou substituir demonstrações, é necessária autorização explícita e uma nova versão do pacote oficial fornecido.

O exercício antigo **Prancha** não existe no pacote de mídia aprovado e, por isso, não faz parte do catálogo desta versão. Exercícios já salvos que não correspondem a um dos 75 nomes oficiais são ignorados ao restaurar fichas antigas. Os registros históricos das sessões não são usados como fonte de demonstrações.

## Biblioteca oficial de exercícios

A lista abaixo corresponde ao catálogo fechado utilizado pelo aplicativo:

### Pernas, glúteos e panturrilhas

- Agachamento livre
- Leg press 45°
- Cadeira extensora
- Mesa flexora
- Stiff
- Elevação pélvica
- Abdução de quadril
- Abdução de quadril com miniband
- Panturrilha em pé
- Afundo
- Avanço alternado
- Good morning
- Agachamento com peso corporal
- Ponte de glúteos
- Stiff com mochila
- Elevação de panturrilha

### Peitoral, ombros e tríceps

- Supino reto
- Supino inclinado
- Crucifixo
- Crossover
- Desenvolvimento
- Elevação lateral
- Tríceps pulley
- Tríceps francês
- Tríceps francês em pé
- Flexão de braço
- Mergulho no banco
- Flexão inclinada
- Flexão pike
- Flexão fechada
- Tríceps testa com mochila
- Tríceps coice
- Tríceps coice com garrafas
- Desenvolvimento com garrafas
- Elevação lateral com garrafas
- Crucifixo com garrafas

### Costas, bíceps e deltoide posterior

- Face pull
- Puxada frontal
- Remada curvada
- Remada baixa
- Remada unilateral
- Rosca direta
- Rosca martelo
- Levantamento terra
- Barra fixa
- Rosca com mochila
- Remada com mochila
- Remada unilateral com mochila
- Pullover com mochila
- Rosca alternada com garrafas
- Rosca concentrada
- Rosca concentrada com mochila
- Crucifixo inverso com garrafas
- Puxada neutra
- Remada articulada com apoio
- Remada com mochila apoiada
- Pullover com garrafa
- Crucifixo inverso na polia
- Crucifixo inverso com halteres
- Elevação em Y na polia
- Elevação posterior no banco inclinado
- Retração escapular na polia
- Elevação posterior inclinada com garrafas
- Elevação em Y com miniband
- Abertura escapular com miniband
- Crucifixo inverso com miniband

### Core, cardio e mobilidade

- Abdominal crunch
- Bird dog
- Superman
- Burpee
- Polichinelo
- Mobilidade torácica
- Mobilidade de quadril
- Bicicleta ergométrica
- Marcha estacionária

## Arquitetura do projeto

```text
.
├── app/
│   └── src/
│       ├── main/
│       │   ├── assets/exercise_media/   # Mídia oficial incluída no APK
│       │   ├── java/com/lonelyfit/app/
│       │   │   ├── data/                # Modelos, repositório e geradores
│       │   │   ├── MainActivity.kt       # Navegação e telas principais
│       │   │   ├── OnboardingScreen.kt   # Configuração inicial
│       │   │   ├── ExerciseDemo.kt       # Reprodução local das demonstrações
│       │   │   └── ExerciseOfflineMedia.kt # Instalação/validação do pacote
│       │   └── AndroidManifest.xml
│       └── test/                        # Testes unitários
├── gradle/                              # Wrapper do Gradle
├── app/build.gradle.kts                 # Configuração Android e dependências
├── build.gradle.kts                     # Plugins Gradle
├── settings.gradle.kts
├── configure-sdk.ps1                    # Configura local.properties no Windows
├── PUBLISH-TO-MAIN.ps1                  # Publicação segura no GitHub main
└── NOTICE-MEDIA.md                      # Proveniência e condições da mídia
```

### Componentes principais

- `WorkoutCatalog.kt`: banco local e fichas base.
- `OfficialExerciseMediaCatalog.kt`: relação exata dos 75 exercícios com os diretórios de mídia autorizados.
- `ExerciseOfflineMedia.kt`: cópia, validação e consulta estrita dos arquivos locais.
- `ExerciseDemo.kt`: apresentação do GIF e, se necessário, alternância entre os dois quadros locais do mesmo exercício.
- `FitRepository.kt`: persistência local do perfil, fichas, histórico, cargas e peso.
- `PersonalizedWorkoutGenerator.kt` e `SmartWorkoutGenerator.kt`: criação e adaptação das rotinas.

## Ambiente de desenvolvimento

- Android Studio com suporte ao Android Gradle Plugin usado pelo projeto.
- JDK 17 ou superior.
- Android SDK com as plataformas e ferramentas solicitadas pela configuração Gradle (`compileSdk` 37.1 e `targetSdk` 36).
- Git, caso deseje publicar o projeto no repositório.

Na primeira compilação, o Gradle precisa acessar os repositórios de dependências configurados (`google()` e `mavenCentral()`). Essa etapa serve apenas para obter bibliotecas de desenvolvimento. As demonstrações de exercícios já estão nos assets e não dependem de internet durante o uso do app.

### Abrir no Android Studio

1. Extraia o pacote do projeto.
2. Abra a pasta raiz `LonelyFit-Android-v1.0.64` no Android Studio.
3. Configure o Android SDK pelo **SDK Manager**.
4. No Windows, execute `configure-sdk.ps1` na raiz para gravar o caminho do SDK em `local.properties`.
5. Aguarde a sincronização Gradle e execute os testes antes de gerar o APK.

### Testes e compilação

Windows / PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

Linux / macOS:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

O APK de depuração é gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

O APK não acompanha o pacote de código-fonte. Ele deve ser gerado no ambiente Android configurado.

## Armazenamento e privacidade

O aplicativo armazena localmente as preferências e os dados funcionais do usuário. O acesso às fotos de perfil utiliza o seletor de imagem do Android, copiando a imagem escolhida para o armazenamento privado do aplicativo. O projeto não declara permissão `INTERNET` nem `ACCESS_NETWORK_STATE` no `AndroidManifest.xml`.

O pacote de exercícios é copiado para o armazenamento privado do app em segundo plano na primeira execução da versão ou quando a versão do pacote muda. Enquanto a cópia e a validação acontecem, a interface informa que a biblioteca oficial está sendo preparada. A consulta das demonstrações é feita somente pela chave exata do catálogo oficial.

## Publicação no GitHub

O repositório configurado no script é `L0nker/lonely-fit`, branch `main`. O script `PUBLISH-TO-MAIN.ps1` clona a branch existente em uma pasta temporária, substitui os arquivos pela versão local, cria um commit e envia a atualização sem `force-push`. Ele exige Git instalado e autenticação já configurada para o GitHub.

Para publicar manualmente no Windows, execute na raiz:

```powershell
.\PUBLISH-TO-MAIN.ps1
```

O script não é executado automaticamente ao compilar o projeto.

## Avisos sobre a mídia

Consulte [`NOTICE-MEDIA.md`](NOTICE-MEDIA.md) para a proveniência do pacote recebido e observações sobre direitos de uso e redistribuição. O projeto não presume que o conteúdo enviado seja de domínio público ou tenha licença aberta: a autorização de uso e redistribuição deve ser confirmada pelo responsável pelos arquivos.

## Arquivos locais ignorados pelo Git

`local.properties`, `.gradle/`, `.idea/` e diretórios `build/` são específicos do ambiente de desenvolvimento e permanecem fora do controle de versão por meio do `.gitignore`.
