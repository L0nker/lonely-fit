# Lonely Fit 1.0.53

## Biblioteca comunitária de treinos personalizados

- Toda ficha personalizada gerada, regenerada ou salva é copiada imediatamente para a biblioteca local na categoria **Personalizados/Comunidade**.
- As contribuições são persistidas em uma fila offline, deduplicadas por hash e enviadas automaticamente quando a API comunitária estiver configurada e houver conexão. A chave das fichas pendentes usa o hash individual, nunca o marcador compartilhado `pending`, e entradas recebidas do servidor são conciliadas pelo conteúdo para impedir perda ou duplicação.
- Ao abrir o app e a Biblioteca, o cliente baixa as páginas do catálogo compartilhado e mescla os treinos na biblioteca offline do aparelho. Enquanto o app permanece aberto, uma atualização automática ocorre a cada 5 minutos; chamadas simultâneas são serializadas.
- A API FastAPI + SQLite acompanha o projeto em `community-server/`, com Docker Compose, health endpoint, paginação, validação de payload e limite básico de envios.
- O conteúdo compartilhado contém apenas a ficha e exercícios. Perfil, idade, restrições, histórico, cargas, conta e identificador do aparelho não são enviados.
- **Configuração necessária para compartilhamento global:** publicar `community-server` atrás de HTTPS e compilar todos os APKs com `-PlonelyFitCommunityApiUrl=https://seu-dominio`. Sem esse endpoint público comum, a ficha fica salva no dispositivo de origem e na fila local, mas não chega aos outros usuários.

## Demonstrações específicas por exercício

- Adicionada uma segunda fonte de mídia com pesquisa por nome/sinônimo exato e vídeo MP4 em loop, usada quando as imagens/quadros CC0 do exercício falham ou não existem.
- O vídeo baixado é verificado, armazenado no cache privado (`filesDir/exercise_media_cache/fallback-videos`) e reutilizado offline nas próximas aberturas.
- Os exercícios do catálogo ganharam perfis explícitos de busca para cobrir as variações de academia e treino em casa.
- Removidos IDs primários comprovadamente emprestados de outros movimentos, incluindo puxada neutra, remadas unilaterais/apoiadas, crucifixos inversos, variações de tríceps, roscas concentradas e pullover com mochila/garrafa.
- A aplicação não seleciona um GIF/vídeo apenas por pertencer ao mesmo grupo muscular. Correspondências precisam constar na lista de nomes/sinônimos autorizados para aquele exercício. Referências de mídia antigas salvas em fichas também são ignoradas quando existe um exercício canônico com o mesmo nome, evitando que um GIF incorreto reapareça após atualização ou sincronização comunitária.
- Variantes do mesmo movimento que compartilham sinônimos permitidos recebem modelos de demonstração diferentes (masculino/feminino), evitando repetir a mesma URL MP4 entre equipamentos alternativos.
- O endpoint secundário vem configurado para uma instância pública de avaliação. Para operação estável, hospede uma instância própria e use `-PlonelyFitExerciseMediaApiUrl=https://seu-servidor`.
- Registrada a ressalva de direitos: a licença MIT declarada cobre código/metadados, mas a origem original dos vídeos não foi confirmada no README consultado. A autorização dos titulares deve ser confirmada antes de uso comercial ou distribuição pública.

## Testes e limitações

- Incluídos testes para cobertura de todos os exercícios do catálogo, nome exato versus grupo muscular e proteção para a puxada neutra não herdar a animação da puxada frontal. O codec comunitário também publica somente IDs visuais confirmados pelo catálogo canônico.
- Testes da API comunitária: `python -m pytest -q` (2 aprovados).
- A compilação Android/Gradle completa não foi executada neste ambiente porque o wrapper Gradle precisa baixar sua distribuição e a rede do ambiente está indisponível. Validar `testDebugUnitTest` e `assembleDebug` no Windows com o SDK Android configurado.
- O compartilhamento entre aparelhos depende de publicar o servidor comunitário e apontar todas as instalações para o mesmo endpoint HTTPS. Nenhum servidor foi implantado publicamente nesta entrega.
- A segunda fonte declara licença MIT para o projeto/metadados e distribui vídeos MP4; confirme os direitos específicos dos arquivos de vídeo com o mantenedor antes de qualquer uso comercial.

**versionName:** `1.0.53`  
**versionCode:** `54`  
**Base:** `1.0.52`
