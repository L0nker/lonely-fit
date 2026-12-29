# Lonely Fit 1.0.43

## Memória de carga por exercício e série
- Cada alteração digitada em **Carga (kg)** passa a ser salva imediatamente no armazenamento privado do aplicativo, mesmo antes de marcar a série como concluída ou finalizar o treino.
- A memória é individual por exercício, equipamento e posição da série. Exemplo: a carga da série 1 não sobrescreve a carga da série 2.
- Ao repetir o exercício em outra semana, os campos são preenchidos com os últimos valores digitados.
- Quando ainda não há uma memória local para aquele exercício/série, o app aproveita o histórico mais recente na mesma posição, inclusive valores registrados em séries que não foram marcadas como concluídas. Os registros históricos anteriores continuam preservados.
- A aplicação de uma sugestão de progressão também atualiza a memória de todas as séries afetadas.

## Marcação de séries
- Substituído o checkbox quadrado por um controle de conclusão maior, com contorno circular quando pendente e fundo de destaque com ícone de confirmação quando concluído.
- Cabeçalho atualizado de **OK** para **FEITA**, deixando a ação mais clara.
- A conclusão continua iniciando o descanso sugerido do exercício.

## Versão e validação
- `versionName`: `1.0.43`.
- `versionCode`: `44`.
- Base: `1.0.42` (`versionCode` 43).
- Compilação Android/Gradle completa não executada neste ambiente: o Gradle Wrapper 9.6.0 não pôde ser baixado por falha DNS (`services.gradle.org`).
- Compilados isoladamente os módulos Kotlin de modelos e progressão de carga; executado harness de verificação que confirmou a recuperação da carga correta por posição de série, inclusive série não concluída.
