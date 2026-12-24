# Parcão Back

API REST para gerenciar vendas de água de coco: catálogo, estoque por filial, vendas, fechamento de caixa e relatórios.

## Tecnologias

Java 21, Spring Boot 4.2, Spring Security com JWT, JPA e JDBC, Flyway, PostgreSQL 15.

## Como executar

1. Copie `.env.example` para `.env` e preencha banco e segredo JWT (o `.env` não vai para o Git).
2. `mvn spring-boot:run`

## Ambientes

| Perfil | Quando vale | De onde vêm os valores |
|---|---|---|
| `dev` | padrão, na máquina local | `.env` |
| `prd` | imagem Docker | variáveis de ambiente, sem `.env` |

O `render.yaml` publica a API e um PostgreSQL no Render, com os segredos gerados lá. Em um banco sem usuários, a API cria o
administrador `PARCAO_ADMIN_LOGIN` com a senha `PARCAO_ADMIN_SENHA` (painel do Render, em *Environment*). Troque a senha no
primeiro acesso. No plano gratuito a API dorme após 15 minutos sem uso, o banco **expira em 30 dias** e não há saída para
SMTP, então os e-mails ficam desligados.

As migrações em `src/main/resources/db/migration` são aplicadas na subida. Um banco que já tinha as tabelas é tratado como V1.

## Testes

`mvn verify` executa testes unitários, regras de arquitetura e testes de integração. Os de integração usam o banco do `.env`,
mas só nos schemas `parcao_test` e `parcao_test_migracao`, que são **apagados e recriados** a cada execução.

## Estrutura

Cada contexto (`catalogo`, `identidade`, `estoque`, `vendas`, `caixa`, `relatorios`) tem as mesmas camadas:

| Pacote | Conteúdo |
|---|---|
| `domain` | regras e portas, sem Spring nem JPA |
| `application` | casos de uso e transações |
| `infrastructure` | banco, JWT |
| `web` | rotas, entrada e saída |

`shared` guarda dinheiro, período e erros; `notificacoes` envia e-mails (desligado; `MAIL_ENABLED=true` liga).
`ArquiteturaTest` falha se uma camada depender de outra na direção errada ou se dois contextos dependerem um do outro.

## Rotas

Base `/api/v1`. Só o login é público. Erros seguem `application/problem+json`, com a mensagem em `detail`.

| Rota | Quem pode |
|---|---|
| `POST /sessoes` | público |
| `PUT /usuarios/me/senha` | autenticado |
| `/usuarios` | ADMIN |
| `/produtos`, `/filiais`, `/formas-pagamento` | leitura: autenticado; escrita: ADMIN |
| `POST /produtos/{id}/entradas` | ADMIN, MODERATOR |
| `/clientes` | leitura: autenticado; criar e alterar: ADMIN, MODERATOR; excluir: ADMIN |
| `POST /filiais/{id}/abastecimentos` | ADMIN, MODERATOR da filial |
| `GET /filiais/{id}/estoque`, `POST /filiais/{id}/vendas`, `POST /filiais/{id}/fechamentos` | usuários da filial |
| `GET /filiais/{id}/controle-diario`, `GET /filiais/{id}/relatorios/{pagamentos,vendas,perdas}` | usuários da filial |
