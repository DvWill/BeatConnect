# Deploy no Render + Neon + Supabase Storage

## Banco

Use a connection string com pool da Neon e mantenha as credenciais separadas em `DATABASE_URL`, `DATABASE_USERNAME` e `DATABASE_PASSWORD`.

A URL JDBC deve incluir `sslmode=require`, `channelBinding=require` e `currentSchema=beatconnect`. Configure também `DATABASE_SCHEMA=beatconnect`.

## Storage

Crie dois buckets públicos:

- `beat-covers`: imagens de capa e perfil;
- `beat-audio`: MP3, WAV, M4A e FLAC.

Use credenciais S3 geradas especificamente no painel do Storage. Não use credenciais AWS pessoais nem exponha segredos no HTML.

## Render

1. Envie o repositório para GitHub.
2. No Render, selecione **New Blueprint** e indique o repositório com `render.yaml`.
3. Cadastre todas as variáveis marcadas `sync: false`.
4. Defina também `SUPABASE_COVERS_BUCKET` e `SUPABASE_AUDIO_BUCKET` se usar nomes diferentes.
5. Faça o primeiro deploy com `APP_SEED_ENABLED=true` e senhas demonstrativas fortes, se desejar dados de banca.
6. Depois do seed, volte `APP_SEED_ENABLED=false` e remova as variáveis de senha.

O health check usado pelo Render é `/actuator/health`. O container limita a heap a 75% da memória disponível.

## Checklist antes de apresentar

- testar cadastro e logout em HTTPS;
- confirmar que o cookie possui `Secure` e `HttpOnly`;
- publicar um MP3 e uma capa reais;
- testar as duas credenciais de perfil;
- verificar 403 ao acessar `/admin` como produtor;
- executar `./mvnw test` e salvar o relatório;
- trocar ou remover as senhas demonstrativas.
