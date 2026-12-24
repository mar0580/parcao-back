-- Retrato do schema existente em 2026-12. No banco atual entra como baseline e nao e executado.
create table filial (
    id bigserial primary key,
    nome_local varchar(255) constraint uknxalw1p5suxmylngk3m44glh1 unique,
    descricao_local varchar(255),
    date_criacao timestamp,
    date_atualizacao timestamp
);
create table roles (
    id serial primary key,
    name varchar(20)
);
create table users (
    id bigserial primary key,
    user_name varchar(20) constraint ukmmns67o5v4bfippoqitu4v3t6 unique,
    nome_completo varchar(50),
    email varchar(50) constraint uk6dotkott2kjsp8vw4d0m25fb7 unique,
    password varchar(120),
    date_insert timestamp,
    date_atualizacao timestamp
);
create table user_roles (
    user_id bigint not null references users,
    role_id integer not null references roles,
    primary key (user_id, role_id)
);
create table user_filiais (
    user_id bigint not null references users,
    filial_id bigint not null references filial,
    primary key (user_id, filial_id)
);
create table produto (
    id bigserial primary key,
    descricao_produto varchar(255),
    quantidade integer not null,
    valor_unitario numeric(19,2),
    valor_custo_unitario numeric(19,2),
    date_criacao timestamp,
    date_atualizacao timestamp
);
create table taxa_venda (
    id bigserial primary key,
    nome_taxa varchar(255),
    valor_taxa numeric(19,2) not null,
    percentual_taxa numeric(19,2) not null,
    date_criacao timestamp,
    date_atualizacao timestamp
);
create table cliente (
    id bigserial primary key,
    nome_cliente varchar(255),
    telefone varchar(255),
    saldo_credito numeric(19,2),
    date_criacao timestamp,
    date_atualizacao timestamp
);
create table abastecimento (
    id bigserial primary key,
    filial_id bigint,
    user_id bigint,
    date_abastecimento timestamp,
    date_atualizacao timestamp
);
create table abastecimento_itens (
    abastecimento_id bigint not null references abastecimento,
    id bigint,
    nome_produto varchar(255),
    quantidade integer not null
);
create table pedido (
    id bigserial primary key,
    filial_id bigint,
    cliente_id bigint,
    user_id bigint,
    taxa_venda_id bigint,
    valor_total numeric(19,2),
    custo_total numeric(19,2),
    date_pedido timestamp,
    date_atualizacao timestamp
);
create table pedido_itens (
    pedido_id bigint not null references pedido,
    id bigint,
    nome_produto varchar(255),
    quantidade integer not null,
    valor_unitario numeric(19,2),
    valor_total numeric(19,2),
    custo_total numeric(19,2)
);
create table fechamento_caixa (
    id bigserial primary key,
    filial_id bigint,
    user_id bigint,
    observacao varchar(255),
    date_fechamento_caixa timestamp,
    date_atualizacao_fechamento_caixa timestamp
);
create table fechamento_caixa_itens (
    fechamento_caixa_id bigint not null references fechamento_caixa,
    id bigint,
    inicio integer not null,
    entrada integer not null,
    perda integer not null,
    quantidade_final integer not null
);
create table parametro_geral (
    id bigserial primary key,
    nome_parametro varchar(255),
    descricao_conteudo_parametro varchar(255),
    date_pedido timestamp,
    date_atualizacao timestamp
);
insert into roles (name) values ('ROLE_USER'), ('ROLE_MODERATOR'), ('ROLE_ADMIN');
