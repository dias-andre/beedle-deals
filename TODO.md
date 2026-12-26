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

- [x] Criar migration `V6__create_admin_user.sql` com a tabela `admin_user`
- [x] Criar entidade `AdminUser` + repositório, seguindo o padrão hexagonal (port + adapter) já usado no projeto
- [x] Configurar Spring Security: `SecurityFilterChain` com sessão por cookie `HttpOnly`/`Secure`/`SameSite=Strict`, CSRF habilitado para as rotas do painel
- [x] Endpoint `POST /api/v1/auth/setup` (exige `X-API-KEY`; recusa com 409 se `admin_user` já tiver registro)
- [x] Substituir o `ApiKeyInterceptor` pelas regras acima no `SecurityFilterChain`
- [x] Endpoint `POST /api/v1/auth/login`
- [x] Endpoint `POST /api/v1/auth/logout`
- [x] Endpoint `GET /api/v1/auth/me`
- [x] Testes unitários dos novos endpoints, no padrão de `NotificationControllerTest`

## Fase 2 — Backend: usuários e endpoints de apoio ao painel

Uma instância continua sendo um bot, com uma única `MASTER_API_KEY` no `.env`. O painel passa a ter vários usuários, todos com o mesmo acesso (sem papéis).

### 2.1 Múltiplos usuários

| Rotas | Como autenticar |
|---|---|
| `POST /api/v1/auth/setup` | `X-API-KEY`, só enquanto não houver usuários |
| `POST /api/v1/auth/login` | aberta |
| demais `/api/v1/auth/*` e `/api/v1/users/**` | somente sessão, em todos os ambientes |
| `/api/v1/notifications`, `/api/v1/groups` | sessão **ou** `X-API-KEY` |

- [x] Migration `V7`: adicionar `username` único (o admin existente vira `admin` e mantém a senha) e `session_version`; remover `singleton`. Refletir na entidade `AdminUser`
- [x] `username` sem diferenciar maiúsculas de minúsculas
- [x] `POST /api/v1/auth/setup` e `POST /api/v1/auth/login` passam a receber `username`; o login responde o mesmo erro para usuário inexistente e senha errada
- [x] `GET /api/v1/auth/me` devolve o usuário da sessão, em vez do `"admin"` fixo
- [x] `PUT /api/v1/auth/password`: troca a própria senha, exigindo a atual
- [x] `GET /api/v1/users`: lista os usuários, sem expor o hash da senha
- [x] `POST /api/v1/users`: cria usuário com senha inicial
- [x] `DELETE /api/v1/users/{id}`: remove usuário; recusa com 409 se for o último
- [x] Revogação: guardar o id do usuário e a `session_version` na sessão e conferir no banco a cada requisição. Trocar a senha derruba as outras sessões; remover o usuário derruba todas
- [x] Regra própria para `/api/v1/users/**` no `SecurityConfig` (a regra geral de `/api/**` aceitaria a API key)
- [x] Mapear no `WebExceptionHandler`: `NotFoundException` para 404 e parâmetro de tipo inválido (ex. `id` que não é UUID) para 400; hoje ambos viram 500
- [x] Testes dos endpoints, das regras de acesso e da revogação

### 2.2 Canais e histórico

- [x] `GET /api/v1/groups`: lista os canais registrados (tela `/channels` e seletor de `/send-deal`)
  - `GroupUseCases` e `GroupRepositoryPort` ainda não listam todos os canais: adicionar o método em ambos e no adapter
  - Criar `GroupController`
- [x] `DELETE /api/v1/groups/{externalId}`: remove um canal (o caso de uso já existe)
- [x] Migration `V8`: guardar em `notifications` o id e o nome do canal de destino, vazios nos registros antigos, sem depender de o canal continuar registrado
- [x] `GET /api/v1/notifications?page=0&size=20`: histórico de ofertas, mais recentes primeiro (tela `/history`)
  - `NotificationRepositoryPort` ainda não tem listagem: adicionar no port e no adapter, mais o caso de uso
- [x] Testes dos endpoints

Em aberto:

- [ ] Decidir se a mesma oferta pode ir para mais de um canal (hoje a duplicidade é global e responde 409)
- [x] Falhas do Discord: o envio espera a confirmação e, se o Discord recusar, nada é registrado no histórico

### 2.3 Arquivos estáticos

- [x] Configurar o Spring Boot para servir os arquivos estáticos do frontend (`WebConfig`), devolvendo o `index.html` nas rotas do painel (`/login`, `/send-deal` etc.) para que recarregar a página não dê 404

## Fase 3 — Frontend: estrutura base
- [x] Criar projeto Vite + React (TypeScript) em `frontend/`
- [x] Configurar React Router com as rotas do painel
- [x] Criar um client de API (`fetch` com `credentials: 'include'`)
- [x] Implementar `RequireAuth`, que checa `GET /api/v1/auth/me` antes de liberar rotas protegidas

## Fase 4 — Frontend: telas

Interface em inglês, estilizada só com Tailwind.

- [x] Tela `/setup` (criar senha de admin, informando o `X-API-KEY`)
- [x] Tela `/login`
- [x] Tela `/send-deal` (formulário que chama `POST /api/v1/notifications`)
- [x] Campo `username` em `/setup` e `/login`
- [x] Tela `/users` (listar, criar e remover usuários)
- [x] Tela `/settings` (trocar a própria senha e ver a configuração atual, por `GET /api/v1/status`)
- [x] Tela inicial (`/`) com estado do bot, últimas ofertas, canais e usuários
- [x] Mostrar o usuário logado no layout (`GET /api/v1/auth/me`)
- [x] Trocar o ID digitado em `/send-deal` por um seletor de canais
- [x] Tela `/channels` (lista `GET /api/v1/groups` e remove canais)
- [x] Tela `/history` (lista `GET /api/v1/notifications`)

## Fase 5 — Integração e empacotamento
- [x] Build do frontend pelo Maven (`frontend-maven-plugin`), direto em `target/classes/static`
- [x] Ajustar `Dockerfile` e criar `.dockerignore`: o estágio do Maven gera o painel junto com o `.jar`
- [x] `./run.sh dev`: API e painel juntos, com atualização instantânea
- [ ] Testar o fluxo completo via `docker compose up`: setup → login → enviar deal → ver no histórico

## Fase 6 — Infraestrutura: HTTPS com reverse proxy

- [ ] Adicionar serviço `caddy` ao `docker-compose.yaml` (imagem `caddy:2`, portas `80:80` e `443:443`, volumes `caddy_data`/`caddy_config`, `depends_on: api`)
- [ ] Escrever `Caddyfile` com dois cenários documentados:
  - sem `DOMAIN` definido → `reverse_proxy` simples em HTTP, sem certificado (uso atual, só IP)
  - com `DOMAIN` definido → Caddy emite certificado Let's Encrypt automaticamente para esse domínio
- [ ] Adicionar `DOMAIN` (opcional) ao `.env.example`, com comentário explicando que ativa o HTTPS automático quando preenchido
- [ ] Adicionar `COOKIE_SECURE` ao `.env.example` (`true` por padrão em `APP_MODE=prod`), controlando a flag `Secure` do cookie de sessão — precisa ficar `false` em ambientes sem HTTPS (ex. teste local só por IP)
- [ ] Configurar `server.forward-headers-strategy=framework` no `application.yaml`, para o Spring Boot reconhecer corretamente o `X-Forwarded-Proto` enviado pelo Caddy
- [ ] Restringir o mapeamento de porta do serviço `api` no `docker-compose.yaml` para `127.0.0.1:8080:8080` (em vez de `8080:8080`), impedindo acesso direto por fora do Caddy
- [ ] Documentar no README um caminho opcional de certificado autoassinado (ex. `mkcert`) para quem quiser testar HTTPS localmente antes de ter um domínio
- [ ] Adicionar um passo de teste manual: confirmar que o cookie de sessão só sai com a flag `Secure` quando a conexão é de fato HTTPS
- [ ] Documentar no README a migração "sem domínio → com domínio": o que muda é só preencher `DOMAIN` no `.env` e subir o compose de novo, nada mais
- [ ] Deixar explícito que `/api/v1/notifications` (autenticado por `MASTER_API_KEY`) não muda de comportamento com o TLS, mas passa a ficar acessível só através do Caddy, como ponto único de entrada
- [ ] Limitar tentativas de login por IP (depende do IP real repassado pelo Caddy); obrigatório antes de expor o painel na internet

## Fase 7 — Documentação
- [ ] Atualizar o `README` com instruções de primeiro acesso ao painel
- [ ] Atualizar a tabela de variáveis de ambiente, se novas forem adicionadas
- [x] Atualizar a seção de autenticação do `CLAUDE.md` para múltiplos usuários
