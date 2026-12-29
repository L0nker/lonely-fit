# Lonely Fit 1.0.31

## Perfil
- Ações de foto deixaram de ficar expostas permanentemente no cartão.
- Tocar no avatar/ícone de câmera abre um diálogo contextual com **Adicionar/Alterar foto** e **Remover foto** na mesma linha.
- Remover fica desabilitado quando ainda não existe foto; fechar o diálogo não altera a imagem.
- A foto continua sendo copiada para o armazenamento privado do aplicativo.

## Auditoria da divisão muscular
- Documentado o pareamento por sinergia: costas+bíceps (puxada), peito+ombros+tríceps (empurrada) e quadríceps+posteriores+glúteos+panturrilhas (pernas).
- Acrescentado teste de regressão para perfis Masculino e Feminino, frequências de 2 a 6 dias, três rotações e transições entre semanas.
- O teste exige que nenhum grupo muscular principal se repita em sessões consecutivas, inclusive na virada da semana.
- Mantida a rotação equilibrada de 3 semanas para rotinas de 4 e 5 dias.

## Compatibilidade
- Mantidas as fichas personalizadas, códigos FIT/FIT2, preferências e fotos já salvas.
- Versão Android: `versionName 1.0.31`, `versionCode 32`.

## Validação
- Adicionado teste de regressão de recuperação muscular e virada de semana.
- Compilação Android completa e execução do conjunto de testes devem ser confirmadas no Windows com Android SDK configurado.
