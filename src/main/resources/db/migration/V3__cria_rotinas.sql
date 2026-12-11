CREATE TABLE rotinas (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    notas         TEXT,
    principal     BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE rotina_exercicios (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    rotina_id    BIGINT   NOT NULL REFERENCES rotinas (id) ON DELETE CASCADE,
    exercicio_id BIGINT   NOT NULL REFERENCES exercicios (id) ON DELETE CASCADE,
    ordem        SMALLINT NOT NULL,
    series_alvo  SMALLINT NOT NULL DEFAULT 2,
    reps_min     SMALLINT,
    reps_max     SMALLINT,
    descanso_seg SMALLINT NOT NULL DEFAULT 120,
    notas        TEXT,
    UNIQUE (rotina_id, exercicio_id)
);
