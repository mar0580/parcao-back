-- Forma de pagamento que debita o saldo do cliente (antes era deduzido do nome na tela do app)
alter table taxa_venda add column usa_saldo boolean not null default false;
update taxa_venda set usa_saldo = true where nome_taxa ilike '%saldo%';

-- Nos itens, "id" sempre foi o produto
alter table abastecimento_itens rename column id to produto_id;
alter table pedido_itens rename column id to produto_id;
alter table fechamento_caixa_itens rename column id to produto_id;

-- Saldo de estoque da filial separado do historico de abastecimentos
create table estoque_filial (
    filial_id bigint not null references filial,
    produto_id bigint not null references produto,
    quantidade integer not null check (quantidade >= 0),
    primary key (filial_id, produto_id)
);
insert into estoque_filial (filial_id, produto_id, quantidade)
select a.filial_id, i.produto_id, greatest(sum(i.quantidade), 0)
from abastecimento a join abastecimento_itens i on i.abastecimento_id = a.id
group by a.filial_id, i.produto_id;

update produto set valor_unitario = 0 where valor_unitario is null;
update produto set valor_custo_unitario = 0 where valor_custo_unitario is null;
alter table produto alter column valor_unitario set not null, alter column valor_custo_unitario set not null;
update cliente set saldo_credito = 0 where saldo_credito is null;
alter table cliente alter column saldo_credito set not null;
alter table cliente add constraint uk_cliente_telefone unique (telefone);

-- O app enviava cliente 0 nas vendas sem cliente
update pedido set cliente_id = null where cliente_id = 0;

alter table abastecimento
    add constraint fk_abastecimento_filial foreign key (filial_id) references filial,
    add constraint fk_abastecimento_user foreign key (user_id) references users;
alter table pedido
    add constraint fk_pedido_filial foreign key (filial_id) references filial,
    add constraint fk_pedido_user foreign key (user_id) references users,
    add constraint fk_pedido_cliente foreign key (cliente_id) references cliente,
    add constraint fk_pedido_taxa foreign key (taxa_venda_id) references taxa_venda;
alter table fechamento_caixa
    add constraint fk_fechamento_filial foreign key (filial_id) references filial,
    add constraint fk_fechamento_user foreign key (user_id) references users;
alter table abastecimento_itens add constraint fk_abastecimento_item_produto foreign key (produto_id) references produto;
alter table pedido_itens add constraint fk_pedido_item_produto foreign key (produto_id) references produto;
alter table fechamento_caixa_itens add constraint fk_fechamento_item_produto foreign key (produto_id) references produto;

create index ix_pedido_filial_data on pedido (filial_id, date_pedido);
create index ix_fechamento_filial_data on fechamento_caixa (filial_id, date_fechamento_caixa);
create index ix_pedido_itens_pedido on pedido_itens (pedido_id);
create index ix_fechamento_itens_fechamento on fechamento_caixa_itens (fechamento_caixa_id);
