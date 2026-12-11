CREATE TABLE medidas_corporais (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    data      DATE          NOT NULL,
    tipo      VARCHAR(30)   NOT NULL,
    valor     NUMERIC(6, 2) NOT NULL,
    criado_em TIMESTAMPTZ   NOT NULL DEFAULT now(),
    UNIQUE (data, tipo)
);
