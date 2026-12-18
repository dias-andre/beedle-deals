# TODO — Painel Admin do Beedle Deals

## Fase 1 — Backend: autenticação

Regras de acesso (em produção, o painel nunca recebe o `MASTER_API_KEY` no código):

| Rotas | Como autenticar |
|---|---|
| `POST /api/v1/auth/setup` | `X-API-KEY`, digitado uma vez no primeiro acesso |
| `POST /api/v1/auth/login` | aberta |
| `POST /api/v1/auth/logout`, `GET /api/v1/auth/me` | sessão |
| `/api/v1/notifications`, `/api/v1/groups` | sessão **ou** `X-API-KEY` |

CSRF vale para requisições de sessão e para `setup`/`login`; não vale para as autenticadas por `X-API-KEY` (exceto `setup`).

- [ ] Criar migration `V6__create_admin_user.sql` com a tabela `admin_user`
- [ ] Criar entidade `AdminUser` + repositório, seguindo o padrão hexagonal (port + adapter) já usado no projeto
- [ ] Configurar Spring Security: `SecurityFilterChain` com sessão por cookie `HttpOnly`/`Secure`/`SameSite=Strict`, CSRF habilitado para as rotas do painel
- [ ] Endpoint `POST /api/v1/auth/setup` (exige `X-API-KEY`; recusa com 409 se `admin_user` já tiver registro)
- [ ] Substituir o `ApiKeyInterceptor` pelas regras acima no `SecurityFilterChain`
- [ ] Endpoint `POST /api/v1/auth/login`
- [ ] Endpoint `POST /api/v1/auth/logout`
- [ ] Endpoint `GET /api/v1/auth/me`
- [ ] Testes unitários dos novos endpoints, no padrão de `NotificationControllerTest`

## Fase 2 — Backend: endpoints de apoio ao painel
- [ ] Expor `GET /api/v1/groups` a partir do `GroupUseCases` já existente
- [ ] Criar `GET /api/v1/notifications` (histórico), estendendo `NotificationRepositoryPort`/adapter se necessário
- [ ] Configurar o Spring Boot para servir os arquivos estáticos do frontend (`WebConfig`)

## Fase 3 — Frontend: estrutura base
- [ ] Criar projeto Vite + React (TypeScript) em `frontend/`
- [ ] Configurar React Router com as rotas do painel
- [ ] Criar um client de API (`fetch` com `credentials: 'include'`)
- [ ] Implementar `RequireAuth`, que checa `GET /api/v1/auth/me` antes de liberar rotas protegidas

## Fase 4 — Frontend: telas
- [ ] Tela `/setup` (criar senha de admin, informando o `X-API-KEY`)
- [ ] Tela `/login`
- [ ] Tela `/enviar-deal` (formulário que chama `POST /api/v1/notifications`)
- [ ] Tela `/canais` (lista `GET /api/v1/groups`)
- [ ] Tela `/historico` (lista `GET /api/v1/notifications`)

## Fase 5 — Integração e empacotamento
- [ ] Build do frontend (`vite build`) gerando `dist/`
- [ ] Ajustar `Dockerfile` para multi-stage build: estágio Node roda `npm run build`, estágio Java copia o resultado para `src/main/resources/static`
- [ ] Testar o fluxo completo via `docker compose up`: setup → login → enviar deal → ver no histórico

## Fase 6 — Documentação
- [ ] Atualizar o `README` com instruções de primeiro acesso ao painel
- [ ] Atualizar a tabela de variáveis de ambiente, se novas forem adicionadas
