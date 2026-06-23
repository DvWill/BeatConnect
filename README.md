# BeatConnect

Rede social MVC para produtores musicais publicarem beats, divulgarem serviços e criarem conexões profissionais. A aplicação é um monólito web completo em Java: as páginas Thymeleaf são renderizadas no servidor, os controllers recebem as requisições, os services aplicam as regras de negócio e os repositories acessam o PostgreSQL.

## Stack

- Java 25 LTS e Spring Boot 4.1
- Spring MVC + Thymeleaf
- Spring Security com sessão em cookie HttpOnly e CSRF
- Spring Data JPA/Hibernate
- PostgreSQL na Neon
- Flyway para versionamento do banco
- Supabase Storage pela interface S3
- JUnit, MockMvc, Mockito e H2 em modo PostgreSQL nos testes rápidos
- Docker e Render para deploy

## Funcionalidades

- cadastro, login, logout e senha BCrypt;
- perfis `PRODUTOR` e `ADMIN`;
- feed paginado com sete tipos de filtro;
- publicação de capa e áudio no Supabase Storage;
- curtidas únicas e comentários;
- perfis públicos e catálogo de serviços;
- painel do produtor com métricas e CRUD dos próprios conteúdos;
- painel administrativo com métricas e CRUD global;
- formulário de contato persistido no banco;
- layout responsivo, estados vazios e páginas 403, 404 e 500;
- validação, CSRF, CSP, limite de upload e rate limit nas rotas sensíveis.

## Pré-requisitos

- JDK 25;
- Docker Desktop, para o PostgreSQL local;
- Git.

O Maven não precisa ser instalado globalmente: o repositório inclui Maven Wrapper.

## Executar localmente

1. Inicie o PostgreSQL:

   ```powershell
   docker compose up -d
   ```

2. Deixe `STORAGE_ENABLED=false` enquanto o Supabase Storage não estiver configurado. A aplicação abre normalmente, mas uploads informarão que o armazenamento está desativado.

3. Execute:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

4. Acesse `http://localhost:8080`.

O Flyway cria as tabelas na primeira inicialização. Para carregar os dados fictícios, defina senhas exclusivamente demonstrativas e ative o seed:

```powershell
$env:APP_SEED_ENABLED='true'
$env:SEED_ADMIN_PASSWORD='uma-senha-demo-com-12-caracteres'
$env:SEED_PRODUCER_PASSWORD='outra-senha-demo-com-12-caracteres'
.\mvnw.cmd spring-boot:run
```

O seed é idempotente: ele não executa quando já existe algum usuário.

## Neon e Supabase Storage

1. Crie um projeto na Neon e separe a connection string em `DATABASE_URL` JDBC, `DATABASE_USERNAME` e `DATABASE_PASSWORD`. Use `DATABASE_SCHEMA=beatconnect` para isolar as tabelas da aplicação.
2. Crie buckets públicos chamados `beat-covers` e `beat-audio`.
3. Em Storage, habilite a conexão S3 e gere credenciais próprias.
4. Copie `.env.example` para `.env`. O arquivo local é carregado automaticamente pelo Spring e ignorado pelo Git.
5. Nunca use a chave `service_role` no navegador ou em arquivos versionados.

Os limites aplicados pela aplicação são 5 MB para imagens e 25 MB para áudio. Formatos aceitos: JPG, PNG, WebP, MP3, WAV, M4A e FLAC.

## Testes

```powershell
.\mvnw.cmd test
```

A suíte cobre cadastro, login, proteção de rota, bloqueio administrativo, criação/edição/exclusão de beat, pesquisa combinada, autorização por proprietário e curtida duplicada.

## Deploy

O projeto inclui `Dockerfile` e `render.yaml`. No Render, cadastre como **Blueprint** ou Web Service Docker e informe todas as variáveis do `.env.example`.

Vercel não é a escolha indicada: Spring Boot funciona como processo JVM persistente, enquanto o modelo principal da Vercel é serverless, com inicializações e ciclo de vida inadequados para este MVC com sessão JDBC e uploads. Render executa o container continuamente e se encaixa melhor na arquitetura.

## Estrutura

```text
src/main/java/br/com/beatconnect/
  config/       configuração, segurança, seed e erros
  controller/   controllers públicos, do produtor e do admin
  dto/          dados de formulários e projeções de tela
  model/        entidades JPA e enums
  repository/   acesso aos dados
  security/     principal autenticado e UserDetailsService
  service/      regras de negócio e Supabase Storage
  util/         normalização de textos
src/main/resources/
  db/migration/ migration Flyway
  templates/    views Thymeleaf
  static/       CSS, JavaScript e imagens
src/test/       testes de integração MVC
docs/           documentação técnica
```

Consulte [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) e [docs/DEPLOY.md](docs/DEPLOY.md) para detalhes.
