## 1.0.60 · Pacote de demonstrações offline

- Adicionado instalador de mídia local: copia o pacote empacotado para o armazenamento privado do aplicativo.
- O player prioriza GIFs, pares WebP, MP4 e SVG locais e desativa a busca de rede quando o manifesto de 75 exercícios está completo.
- Adicionado `tools/prepare-offline-media.ps1` para baixar, validar e empacotar as demonstrações disponíveis das fontes autorizadas antes da compilação.
- O preparador exige correspondência exata ou sinônimo previamente permitido pelo catálogo; itens sem mídia são listados e impedem a validação do pacote.
- Incluídos quatro GIFs de demonstração gerados: agachamento livre, abdução de quadril com miniband, remada unilateral e tríceps coice.
- VersionCode 61.

**Limitação da distribuição do código-fonte:** o ambiente de geração não teve acesso de saída para baixar os arquivos binários externos. Portanto, o ZIP inclui o preparador e quatro GIFs locais; é necessário executar o preparador uma vez em um Windows com internet para preencher os 75 exercícios e então compilar o APK realmente offline. O script não inventa nem substitui movimentos quando não encontra uma correspondência permitida.

### Correção do preparador offline (PowerShell 5.1)
- Corrigida a interpolação do rótulo do catálogo na mensagem de progresso (`${Label}:`), que impedia o script de ser analisado no Windows PowerShell 5.1.
- Mantidos os quatro GIFs locais incluídos no projeto e o fluxo de validação dos 75 exercícios.

### Correção adicional do preparador no Windows PowerShell 5.1
- Corrigida a leitura da lista JSON de 75 exercícios. O PowerShell 5.1 pode preservar o array JSON como um único objeto no pipeline; o script agora lê o JSON diretamente e mantém a coleção sem envolvê-la em uma segunda matriz.
- Incluída mensagem de diagnóstico com a quantidade e o tipo efetivamente lidos antes de iniciar os downloads.
