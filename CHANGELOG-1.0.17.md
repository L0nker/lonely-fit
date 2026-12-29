# Lonely Fit 1.0.17

## Compartilhar fichas por código

- Cada ficha agora apresenta um código Lonely Fit baseado no conteúdo do treino. Se a ficha for alterada, seu código acompanha a nova estrutura.
- O código é autossuficiente e funciona sem servidor: contém uma representação compactada da ficha, protegida por checksum para identificar códigos incompletos ou alterados.
- O usuário pode copiar o código ou compartilhá-lo pelo menu nativo do Android.
- Na Biblioteca de treinos, a ação **Importar treino por código** permite colar, validar e visualizar a ficha antes de importá-la.
- A ficha importada entra na biblioteca local como treino personalizado e pode ser editada, executada ou compartilhada novamente.

## Privacidade e integridade

- O código inclui nome e estrutura da ficha, objetivo geral, divisão, nível, duração, dias, exercícios, grupos musculares, equipamento, séries, repetições, descanso, dicas e instruções.
- Não inclui perfil do atleta, idade, restrições pessoais, peso corporal, histórico de treinos, cargas registradas, pesagens ou identidade do criador.
- URLs de GIFs e vídeos não são incluídas. Na importação, o app recupera demonstrações somente do catálogo local conhecido pelo nome do exercício.
- O decoder limita tamanho do código, tamanho descompactado, quantidade de exercícios, séries e instruções para rejeitar conteúdo inválido ou excessivo.
- A função não depende de login, nuvem ou API externa. O código completo deve ser copiado/enviado ao outro usuário.

## Versão

- `versionName`: 1.0.17
- `versionCode`: 18
- `applicationId`: `com.lonelyfit.app`
