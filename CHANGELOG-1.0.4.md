# Lonely Fit 1.0.4

## Ajustes de espaçamento, demonstrações e edição da ficha

- Padronizadas as margens da tela de detalhes do treino: 20 dp nas laterais, 16 dp de padding interno dos cards e espaçamento vertical consistente entre seções e exercícios.
- Reestruturados os cards de exercício para alinhar número, nome, grupo muscular, ações, informações, demonstração e instruções em uma única coluna, com a demonstração ocupando a largura do conteúdo e as mesmas margens laterais.
- Corrigido o destaque quadrado preto das demonstrações WebP: os pixels próximos do preto de estúdio são harmonizados com a cor do painel elevado do tema ativo, preservando o atleta e os equipamentos. O contêiner agora usa cantos arredondados e acompanha os temas claro e escuro do Lonely Wallet.
- Mantidos os GIFs realmente animados sem conversão para bitmap, para não congelar a animação.
- Adicionado o botão **Gerar outro treino** às fichas personalizadas. Ele cria uma combinação diferente mantendo objetivo, tempo máximo, frequência, local e restrições, substitui a ficha da semana e reinicia o ciclo de revisão de seis meses.
- Corrigida também a substituição de elevação pélvica por ponte de glúteos na geração de fichas em casa, sem deixar equipamentos de academia na rotina doméstica.
- Adicionada a ação **Trocar exercício** em cada cartão. O aplicativo sugere movimentos do mesmo grupo muscular, compatíveis com academia/casa e com as restrições selecionadas; séries, repetições e descanso são preservados na troca.
- Adicionada a ação **Remover exercício**, com confirmação e proteção para manter pelo menos um exercício na ficha.
- Alterações manuais são salvas no armazenamento local e continuam disponíveis ao reabrir o aplicativo. Fichas pré-definidas editadas passam a ser salvas como uma cópia personalizada, sem alterar o modelo original da biblioteca.
- Atualizada a versão Android para 1.0.4 (`versionCode 5`).

## Validação

- O vídeo enviado foi inspecionado em vários quadros. O problema observado era o fundo preto quadrado das imagens de demonstração, contrastando com o cartão grafite.
- Compilação independente dos modelos, catálogo de exercícios e gerador de treinos realizada com Kotlin/JVM.
- Cinco testes unitários adicionados para alternativas similares, restrições, compatibilidade com treino em casa e geração de combinações diferentes.
- Verificados estaticamente os callbacks de edição, persistência, geração alternativa, e conteúdo do pacote.
- A compilação Android completa não foi executada neste ambiente: o Gradle Wrapper precisa baixar Gradle 9.6.0 de `services.gradle.org`, endereço indisponível na sessão. Faça a compilação no Android Studio ou no PowerShell do computador com internet e SDK configurado.
