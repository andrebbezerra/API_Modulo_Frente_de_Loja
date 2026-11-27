-- Banco LOCAL de estudo. Versão REDUZIDA de public.crcli: só PK + colunas NOT NULL
-- (as mesmas que a API mapeia), com os mesmos DEFAULTs, FK e CHECKs do DDL real.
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
