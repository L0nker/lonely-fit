# Lonely Fit 1.0.54

## Domínio da biblioteca comunitária

- Configurado `https://api.lonker.com.br` como endpoint padrão da API comunitária no Android. A URL ainda pode ser substituída por propriedade Gradle ou variável de ambiente.
- Adicionado Caddy ao Docker Compose do servidor comunitário para terminar TLS e renovar certificados automaticamente.
- A API deixa de publicar a porta 8088 no host e fica acessível apenas pela rede interna do Docker; Caddy publica 80/443.
- Habilitado o tratamento de cabeçalhos de proxy do Uvicorn, preservando o IP do cliente para o limite de contribuições quando o acesso passa pelo Caddy.
- Documentados registro DNS `A`, portas públicas, teste de saúde e a limitação de conexões residenciais atrás de CGNAT.

## Implantação necessária

O domínio foi configurado no código, mas o DNS ainda precisa apontar para o servidor público onde `community-server` será executado. O serviço não foi publicado remotamente nesta etapa.
