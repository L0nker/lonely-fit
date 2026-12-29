# Lonely Fit 1.0.11

## Demonstrações com recorte inteligente e tela de abertura sem fundo branco

### Demonstrações dos exercícios

- Identificação automática dos limites do atleta e dos equipamentos nas imagens WebP da biblioteca de exercícios.
- Remoção das grandes margens escuras que existiam dentro do próprio arquivo, não apenas do espaço externo do card.
- Recorte conservador com margem de segurança em volta do movimento; quando não há um objeto confiável para detectar, a imagem original é mantida.
- O card acompanha a proporção do quadro já recortado e anima a mudança de tamanho entre as poses inicial e final.
- `ContentScale.Crop` preenche pequenas diferenças entre as proporções dos dois quadros, evitando faixas vazias.
- Fundo escuro da fonte mesclado à cor do painel elevado do tema Lonely Wallet.
- URLs de GIF cadastradas continuam usando o decodificador animado do Coil; quando o GIF remoto falha, o app tenta a demonstração pareada em WebP, quando disponível.

### Logo e abertura do aplicativo

- Removido o retângulo opaco da arte vetorial do logo. O símbolo azul agora tem fundo transparente.
- Criado ícone adaptativo para o launcher com fundo próprio azul-marinho `#151820`, sem fundo branco.
- Configurado o Android 12+ splash screen com fundo `#151820`, ícone transparente e cor de fundo do ícone igual à tela, eliminando o quadrado branco na abertura.
- Mantido o fundo escuro também nos dispositivos Android anteriores ao 12 por meio do `windowBackground`.

### Persistência e compatibilidade

- Application ID preservado: `com.lonelyfit.app`.
- `minSdk 26`, `targetSdk 36` e `compileSdk 37.1` preservados.
- `versionCode 12`, `versionName 1.0.11`.
- Perfil, fichas, sequência, histórico e progressão de carga preservados.

### Validação

- Teste Kotlin independente do algoritmo de recorte aprovado com sujeito sintético, margens escuras e fallback para imagem sem sujeito detectável.
- XML do Manifesto, tema base, tema de splash, vetor e ícone adaptativo analisados sem erros de sintaxe.
- Integridade do arquivo ZIP verificada.
- A compilação Android completa deve ser confirmada no Windows com JDK 21 e Android SDK Platform 37.1.
