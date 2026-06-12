CREATE TABLE IF NOT EXISTS tipos_nota (
    id   BIGINT       AUTO_INCREMENT NOT NULL,
    nome VARCHAR(50)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tipos_nota_nome UNIQUE (nome)
);

CREATE TABLE IF NOT EXISTS notas (
    id            BIGINT       AUTO_INCREMENT NOT NULL,
    titulo        VARCHAR(200) NOT NULL,
    conteudo      TEXT,
    data_criacao  DATETIME(6)  NOT NULL,
    data_lembrete DATETIME(6),
    tipo_nota_id  BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_notas_tipo_nota FOREIGN KEY (tipo_nota_id) REFERENCES tipos_nota (id)
);
