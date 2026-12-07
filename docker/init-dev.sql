-- =====================================================================================
-- Banco LOCAL de estudo: CLIENTES (public.crcli) + PEDIDOS (public.espedven)
-- + ITENS DE PEDIDO (public.esiteven)
-- Versões REDUZIDAS do DDL real: PK + colunas NOT NULL (as mesmas que a API mapeia),
-- com os mesmos DEFAULTs, FKs e CHECKs. Uma coluna NÃO mapeada em crcli/espedven
-- (crcli.email, espedven.obs1) serve para provar que a API não a sobrescreve.
-- Idempotente: pode rodar mais de uma vez no mesmo banco.
--
-- Ordem das seções (a ordem importa por causa das FKs):
--   1. gecidade (FK do crcli)
--   2. crcli
--   3. esparam, estipped, escondic, nf.tbl_nfe (FKs do espedven)
--   4. espedven + esiteven + carga de teste
-- =====================================================================================


-- =====================================================================================
-- 1. CLIENTES
-- =====================================================================================

-- gecidade aqui é uma aproximação (só o campo "codigo" importa para a FK).
CREATE TABLE IF NOT EXISTS public.gecidade (
    codigo numeric(4,0) PRIMARY KEY,
    nome   varchar(60)
);

INSERT INTO public.gecidade (codigo, nome) VALUES
    (0, 'NAO INFORMADA'), (1, 'RECIFE'), (2, 'OLINDA'), (3, 'JABOATAO')
ON CONFLICT DO NOTHING;

CREATE SEQUENCE IF NOT EXISTS public.crcli_dfseq;

CREATE TABLE IF NOT EXISTS public.crcli (
    recnum         numeric(18,0)  NOT NULL DEFAULT nextval('public.crcli_dfseq'::regclass),
    cod_cliente    varchar(6)     NOT NULL DEFAULT ' ',
    nome_cliente   varchar(15)    NOT NULL DEFAULT ' ',
    raz_social     varchar(40)    NOT NULL DEFAULT ' ',
    cgc            varchar(18)    NOT NULL DEFAULT ' ',
    data_cadastro  date           NOT NULL DEFAULT now(),
    rua_end        varchar(60)    NOT NULL DEFAULT ' ',
    bairro_end     varchar(60)    NOT NULL DEFAULT ' ',
    cidade_end     numeric(4,0)   NOT NULL DEFAULT 0,
    cod_vendedor   numeric(4,0)   NOT NULL DEFAULT 0,
    valor_cont     numeric(12,2)  NOT NULL DEFAULT 0,
    ult_atual      date           NOT NULL DEFAULT now(),
    consumid_final varchar(1)     NOT NULL DEFAULT 'S',
    pes_jur        varchar(1)     NOT NULL,
    numero_end     varchar(10)    NOT NULL DEFAULT 0,
    contr_consumo  varchar(1)     NOT NULL DEFAULT 'S',
    cod_reg_trib   varchar(1)     NOT NULL DEFAULT '3',
    cep_ok         boolean        NOT NULL DEFAULT false,
    email          varchar(60),   -- exemplo de coluna NÃO mapeada: a API nunca a toca
    CONSTRAINT crcli_pkey PRIMARY KEY (cod_cliente),
    CONSTRAINT crcli_gecidade_pkey FOREIGN KEY (cidade_end) REFERENCES public.gecidade (codigo)
        MATCH FULL ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_crcli_cons_final CHECK (consumid_final IN ('S','N')),
    CONSTRAINT chk_crcli_crt CHECK (cod_reg_trib IN ('1','2','3')),
    CONSTRAINT chk_crcli_pes_jur CHECK (pes_jur IN ('F','J')),
    CONSTRAINT chk_crcli_tipo_contrib CHECK (contr_consumo IN ('S','N'))
);

INSERT INTO public.crcli (cod_cliente, nome_cliente, raz_social, cgc, pes_jur, rua_end, numero_end, bairro_end, cidade_end)
SELECT lpad(g::text, 6, '0'), 'CLIENTE ' || g, 'CLIENTE DE TESTE ' || g, '000.000.000-00', 'F',
       'RUA TESTE', g::text, 'CENTRO', 1
FROM generate_series(1, 120) g
ON CONFLICT DO NOTHING;   -- 120 clientes: dá 3 páginas de 50 para testar a paginação


-- =====================================================================================
-- 2. PEDIDOS DE VENDA (public.espedven)
-- =====================================================================================

-- --- 2.1 Tabelas referenciadas pelas FKs do espedven --------------------------------
-- Mínimas: só PK e uma coluna de descrição, o suficiente para o join ficar legível.

CREATE TABLE IF NOT EXISTS public.esparam (
    empresa numeric(4,0) NOT NULL DEFAULT 0,
    filial  numeric(4,0) NOT NULL DEFAULT 0,
    CONSTRAINT esparam_pkey PRIMARY KEY (empresa, filial)
);

CREATE TABLE IF NOT EXISTS public.estipped (
    tipo      varchar(3)  NOT NULL,
    descricao varchar(40),
    CONSTRAINT estipped_pkey PRIMARY KEY (tipo)
);

-- PK composta na ordem (filial, codigo, empresa), como na FK espedven_escondic_fkey.
CREATE TABLE IF NOT EXISTS public.escondic (
    filial    numeric(4,0) NOT NULL DEFAULT 0,
    codigo    numeric(4,0) NOT NULL DEFAULT 0,
    empresa   numeric(4,0) NOT NULL DEFAULT 0,
    descricao varchar(40),
    CONSTRAINT escondic_pkey PRIMARY KEY (filial, codigo, empresa)
);

CREATE SCHEMA IF NOT EXISTS nf;

CREATE TABLE IF NOT EXISTS nf.tbl_nfe (
    id_nfe integer PRIMARY KEY,
    numero numeric(10,0),
    serie  varchar(3)
);

-- --- 2.2 A tabela do pedido ---------------------------------------------------------
-- Mesmas 39 colunas que a entidade mapeia, mais recnum (sequence, não mapeado),
-- condicao e id_tbl_nfe (FKs opcionais) e obs1 (não mapeada, para testar UPDATE).

CREATE SEQUENCE IF NOT EXISTS public.espedven_dfseq;

CREATE TABLE IF NOT EXISTS public.espedven (
    recnum         numeric(18,0) NOT NULL DEFAULT nextval('public.espedven_dfseq'::regclass),
    empresa        numeric(4,0)  NOT NULL DEFAULT 0,
    filial         numeric(4,0)  NOT NULL DEFAULT 0,
    tipo           varchar(3)    NOT NULL DEFAULT ' ',
    pedido         numeric(10,0) NOT NULL DEFAULT 0,
    data           date          NOT NULL DEFAULT now(),
    cliente        varchar(6)    NOT NULL DEFAULT ' ',
    local_saida    numeric(4,0)  NOT NULL DEFAULT 0,
    vendedor       numeric(4,0)  NOT NULL DEFAULT 0,
    entrada        numeric(14,4) NOT NULL DEFAULT 0,
    cfo            numeric(6,0)  NOT NULL DEFAULT 0,
    qtdit          numeric(4,0)  NOT NULL DEFAULT 0,
    flag           numeric(2,0)  NOT NULL DEFAULT 0,
    desct_ntf      numeric(14,4) NOT NULL DEFAULT 0,
    qtde_pend      numeric(12,4) NOT NULL DEFAULT 0,
    acess          numeric(14,4) NOT NULL DEFAULT 0,
    financ         numeric(14,4) NOT NULL DEFAULT 0,
    tot_merc       numeric(14,4) NOT NULL DEFAULT 0,
    tot_ipi        numeric(14,4) NOT NULL DEFAULT 0,
    desconto       numeric(14,4) NOT NULL DEFAULT 0,
    data_alt       timestamptz   NOT NULL DEFAULT now(),
    frete          numeric(14,4) NOT NULL DEFAULT 0,
    montagem       numeric(14,4) NOT NULL DEFAULT 0,
    bloqueado      varchar(1)    NOT NULL DEFAULT 'S',
    valor_garantia numeric(14,4) NOT NULL DEFAULT 0,
    frete_web      numeric(12,2) NOT NULL DEFAULT 0,
    fechado        varchar(1)    NOT NULL DEFAULT 'N',
    reposicao      varchar(1)    NOT NULL DEFAULT 'N',
    valor_ref      numeric(12,2) NOT NULL DEFAULT 0,
    indiedest      varchar(1)    NOT NULL DEFAULT '1',
    ind_final      varchar(1)    NOT NULL DEFAULT '0',
    dt_inclusao    timestamptz   NOT NULL DEFAULT now(),
    ordem_servico  numeric(6,0)  NOT NULL DEFAULT 0,
    emp_trf        numeric(4,0)  NOT NULL DEFAULT 0,
    tot_icms       numeric(16,2) NOT NULL DEFAULT 0,
    tot_icms_st    numeric(15,2) NOT NULL DEFAULT 0,
    vlr_diversos   numeric(14,4) NOT NULL DEFAULT 0,
    frete_nfe      boolean       NOT NULL DEFAULT false,
    gera_boleto    varchar(1)    NOT NULL DEFAULT 'N',
    gera_bordero   varchar(1)    NOT NULL DEFAULT 'N',
    -- FKs opcionais (NULLABLE no DDL real)
    condicao       numeric(4,0),
    id_tbl_nfe     integer,
    -- coluna NÃO mapeada pela API (mesmo papel do crcli.email)
    obs1           varchar(250),
    CONSTRAINT espedven_pkey PRIMARY KEY (empresa, filial, tipo, pedido),
    CONSTRAINT espedven_crcli_fkey FOREIGN KEY (cliente)
        REFERENCES public.crcli (cod_cliente) MATCH FULL
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT espedven_escondic_fkey FOREIGN KEY (filial, condicao, empresa)
        REFERENCES public.escondic (filial, codigo, empresa) MATCH SIMPLE
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT espedven_esparam_fkey FOREIGN KEY (empresa, filial)
        REFERENCES public.esparam (empresa, filial) MATCH FULL
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT espedven_estipped_fkey FOREIGN KEY (tipo)
        REFERENCES public.estipped (tipo) MATCH FULL
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT espedven_tbl_nfe_fkey FOREIGN KEY (id_tbl_nfe)
        REFERENCES nf.tbl_nfe (id_nfe) MATCH FULL
        ON UPDATE CASCADE ON DELETE SET NULL
);
-- Obs.: o DDL real do espedven não tem CHECK, então não inventei nenhum aqui.

-- --- 2.3 Itens de pedido ------------------------------------------------------------

CREATE TABLE IF NOT EXISTS public.esiteven (
    empresa        numeric(4,0)  NOT NULL DEFAULT 0,
    filial         numeric(4,0)  NOT NULL DEFAULT 0,
    tipo           varchar(3)    NOT NULL DEFAULT ' ',
    pedido         numeric(10,0) NOT NULL DEFAULT 0,
    item           numeric(4,0)  NOT NULL DEFAULT 0,
    produto        numeric(6,0)  NOT NULL DEFAULT 0,
    qtd            numeric(12,4) NOT NULL DEFAULT 0,
    desct          numeric(14,4) NOT NULL DEFAULT 0,
    vlrunit        numeric(14,4) NOT NULL DEFAULT 0,
    totven         numeric(14,4) NOT NULL DEFAULT 0,
    aliq_ipi       numeric(6,2)  NOT NULL DEFAULT 0,
    valor_ipi      numeric(14,4) NOT NULL DEFAULT 0,
    vendedor       numeric(4,0)  NOT NULL DEFAULT 0,
    valor_mont     numeric(12,2) NOT NULL DEFAULT 0,
    cfop           numeric(6,0)  NOT NULL DEFAULT 0,
    qtde_ref       numeric(12,2) NOT NULL DEFAULT 0,
    plano_ref      numeric(2,0)  NOT NULL DEFAULT 0,
    tipo_ref       numeric(2,0)  NOT NULL DEFAULT 0,
    vlr_ref        numeric(14,2) NOT NULL DEFAULT 0,
    qtde_garantia  numeric(12,4) NOT NULL DEFAULT 0,
    plano_gar      numeric(2,0)  NOT NULL DEFAULT 0,
    vlr_garantia   numeric(14,2) NOT NULL DEFAULT 0,
    tipo_entrega   varchar(1)    NOT NULL DEFAULT ' ',
    sku_kit        numeric(6,0)  NOT NULL DEFAULT 0,
    CONSTRAINT esiteven_pkey PRIMARY KEY (empresa, filial, tipo, pedido, item),
    CONSTRAINT esiteven_espedven_fkey FOREIGN KEY (empresa, filial, tipo, pedido)
        REFERENCES public.espedven (empresa, filial, tipo, pedido)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- --- 2.4 Carga de referência --------------------------------------------------------

INSERT INTO public.esparam (empresa, filial) VALUES
    (1, 1), (1, 2), (2, 1)
ON CONFLICT DO NOTHING;

INSERT INTO public.estipped (tipo, descricao) VALUES
    ('PED', 'PEDIDO DE VENDA'),
    ('ORC', 'ORCAMENTO'),
    ('CON', 'CONSIGNACAO')
ON CONFLICT DO NOTHING;

INSERT INTO public.escondic (filial, codigo, empresa, descricao) VALUES
    (1, 1, 1, 'A VISTA'),
    (1, 2, 1, '30 DIAS'),
    (1, 3, 1, '30/60/90'),
    (2, 1, 1, 'A VISTA'),
    (1, 1, 2, 'A VISTA')
ON CONFLICT DO NOTHING;

INSERT INTO nf.tbl_nfe (id_nfe, numero, serie) VALUES
    (1001, 1, '1'), (1002, 2, '1'), (1003, 3, '1')
ON CONFLICT DO NOTHING;

-- --- 2.5 Carga de pedidos -----------------------------------------------------------

-- 120 pedidos PED na filial 1: 3 páginas de 50 (mesma lógica da carga de clientes).
-- Variam vendedor, condição, bloqueado/fechado e data para os filtros e ordenações.
INSERT INTO public.espedven (empresa, filial, tipo, pedido, data, cliente, local_saida, vendedor,
                             entrada, condicao, tot_merc, tot_ipi, desconto, frete, montagem,
                             bloqueado, fechado, obs1)
SELECT 1, 1, 'PED', g,
       current_date - (g % 60),
       lpad(((g - 1) % 120 + 1)::text, 6, '0'),
       1,
       (g % 5) + 1,
       CASE WHEN g % 3 = 0 THEN 100 ELSE 0 END,
       (g % 3) + 1,
       (g * 10),
       (g * 1.5),
       0,
       0,
       0,
       CASE WHEN g % 2 = 0 THEN 'N' ELSE 'S' END,
       CASE WHEN g % 10 = 0 THEN 'S' ELSE 'N' END,
       'SEED ' || g
FROM generate_series(1, 120) g
ON CONFLICT DO NOTHING;

-- 5 pedidos na filial 2: testam a chave composta (mesmo "pedido", filial diferente).
INSERT INTO public.espedven (empresa, filial, tipo, pedido, data, cliente, vendedor, condicao, bloqueado, fechado)
SELECT 1, 2, 'PED', g, current_date, lpad(g::text, 6, '0'), 1, 1, 'S', 'N'
FROM generate_series(1, 5) g
ON CONFLICT DO NOTHING;

-- 3 orçamentos: testam a variação de "tipo" na chave.
INSERT INTO public.espedven (empresa, filial, tipo, pedido, data, cliente, vendedor, condicao)
SELECT 1, 1, 'ORC', g, current_date, lpad(g::text, 6, '0'), 1, 1
FROM generate_series(1, 3) g
ON CONFLICT DO NOTHING;

-- Um pedido com NF vinculada: testa a FK opcional id_tbl_nfe.
UPDATE public.espedven SET id_tbl_nfe = 1001
WHERE empresa = 1 AND filial = 1 AND tipo = 'PED' AND pedido = 1;

-- Um pedido "cheio", com valores em todas as colunas mapeadas: bom para GET manual
-- e para conferir no Swagger se o JSON traz os totais certos.
INSERT INTO public.espedven (empresa, filial, tipo, pedido, data, cliente, local_saida, vendedor,
                             condicao, entrada, cfo, qtdit, tot_merc, tot_ipi, desconto, frete,
                             montagem, tot_icms, tot_icms_st, vlr_diversos, valor_garantia,
                             frete_web, valor_ref, bloqueado, fechado, reposicao,
                             indiedest, ind_final, frete_nfe, gera_boleto, gera_bordero,
                             id_tbl_nfe, obs1)
VALUES (1, 1, 'PED', 999, current_date, '000001', 1, 1,
        2, 50.0000, 0, 3, 1000.0000, 100.0000, 10.0000, 25.0000,
        0, 180.00, 0.00, 5.0000, 0,
        0, 0, 'N', 'N', 'N',
        '1', '0', false, 'S', 'N',
        1002, 'PEDIDO COMPLETO PARA TESTE')
ON CONFLICT DO NOTHING;

-- Itens de exemplo para pedidos existentes (pedido 1 e pedido de demonstração 999).
INSERT INTO public.esiteven (empresa, filial, tipo, pedido, item, produto, qtd, vlrunit, totven,
                             aliq_ipi, valor_ipi, vendedor)
VALUES
    (1, 1, 'PED', 1,   1, 100001, 2.0000, 49.9000, 99.8000, 5.00, 4.9900, 1),
    (1, 1, 'PED', 1,   2, 100002, 1.0000, 25.0000, 25.0000, 0.00, 0.0000, 2),
    (1, 1, 'PED', 999, 1, 100003, 3.0000, 12.5000, 37.5000, 5.00, 1.8750, 1)
ON CONFLICT DO NOTHING;

-- --- 2.6 Conferência rápida ---------------------------------------------------------
-- SELECT tipo, filial, count(*) FROM public.espedven GROUP BY tipo, filial ORDER BY 1, 2;
--   PED 1 -> 121 | PED 2 -> 5 | ORC 1 -> 3
