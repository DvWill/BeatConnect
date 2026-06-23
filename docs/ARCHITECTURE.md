# Arquitetura

## Fluxo MVC

```text
Navegador → Security/Filters → Controller → Service → Repository → PostgreSQL
                                      ↓
                              Model + Thymeleaf View

Upload → Controller → Service → FileStorageService → Supabase Storage S3
```

- **Model:** entidades JPA em `model` representam usuários, beats, serviços, curtidas, comentários e mensagens.
- **View:** templates Thymeleaf não executam consultas e recebem apenas dados preparados pelos controllers.
- **Controller:** valida a entrada, escolhe a resposta e redireciona; não contém consultas JPA.
- **Service:** concentra autorização por propriedade, normalização, upload e regras reutilizáveis.
- **Repository:** encapsula acesso e pesquisas no PostgreSQL.

## Relacionamentos

- `User 1:N Beat`
- `User 1:N ServiceOffer`
- `User N:N Beat` por `BeatLike`, com `UNIQUE(user_id, beat_id)`
- `User 1:N Comment` e `Beat 1:N Comment`
- `ContactMessage` é independente e gerenciado por administradores.

As exclusões de usuário e beat usam `ON DELETE CASCADE`. Arquivos de áudio e imagem ficam fora do banco; somente URLs públicas são persistidas.

## Autorização

| Recurso | Público | Produtor | Admin |
|---|---:|---:|---:|
| Feed, beat, perfil e serviços | leitura | leitura | leitura |
| Curtir e comentar | não | sim | sim |
| Próprio perfil/beat/serviço | não | CRUD próprio | CRUD global |
| `/admin` | não | bloqueado | permitido |
| Mensagens de contato | criação | criação | CRUD |

A autorização é aplicada pela cadeia do Spring Security e novamente nos services que alteram recursos. Assim, conhecer uma URL ou UUID não permite editar conteúdo alheio.

## Segurança

- BCrypt com custo 12;
- cookies HttpOnly, SameSite=Lax e `Secure` em produção;
- proteção CSRF nativa do Spring Security;
- consultas parametrizadas por JPA;
- saída escapada pelo Thymeleaf;
- normalização NFKC e remoção de caracteres de controle;
- Content Security Policy e demais headers;
- tipos e tamanhos de upload validados antes do S3;
- rate limit de 20 requisições a cada 15 minutos por IP em login, cadastro e contato;
- erros centralizados com identificador, sem registrar senhas ou tokens.

## Decisões de desempenho

- pool HikariCP limitado para respeitar o plano do Supabase;
- paginação no banco;
- índices nos filtros principais;
- contagem de curtidas e comentários em lote, evitando duas consultas por card;
- `open-in-view=false` para impedir consultas acidentais nas views;
- cache de templates ativado em produção;
- arquivos enviados diretamente ao Storage e nunca carregados do PostgreSQL.
