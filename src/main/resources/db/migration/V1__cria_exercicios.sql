CREATE TABLE exercicios (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome           VARCHAR(100) NOT NULL,
    grupo_muscular VARCHAR(30)  NOT NULL,
    equipamento    VARCHAR(30)  NOT NULL,
    tipo           VARCHAR(30)  NOT NULL,
    criado_em      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE exercicio_grupos_secundarios (
    exercicio_id   BIGINT      NOT NULL REFERENCES exercicios (id) ON DELETE CASCADE,
    grupo_muscular VARCHAR(30) NOT NULL,
    PRIMARY KEY (exercicio_id, grupo_muscular)
);
