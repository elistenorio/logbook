CREATE TABLE treinos (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    rotina_id     BIGINT REFERENCES rotinas (id) ON DELETE SET NULL,
    nome          VARCHAR(100) NOT NULL,
    iniciado_em   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    finalizado_em TIMESTAMPTZ,
    notas         TEXT
);

CREATE TABLE treino_exercicios (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    treino_id    BIGINT       NOT NULL REFERENCES treinos (id) ON DELETE CASCADE,
    exercicio_id BIGINT       REFERENCES exercicios (id) ON DELETE SET NULL,
    nome         VARCHAR(100) NOT NULL,
    tipo         VARCHAR(30)  NOT NULL,
    ordem        SMALLINT     NOT NULL,
    reps_min     SMALLINT,
    reps_max     SMALLINT,
    descanso_seg SMALLINT,
    notas        TEXT,
    UNIQUE (treino_id, exercicio_id)
);

CREATE TABLE series (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    treino_exercicio_id BIGINT   NOT NULL REFERENCES treino_exercicios (id) ON DELETE CASCADE,
    ordem               SMALLINT NOT NULL,
    peso                NUMERIC(6, 2),
    reps                SMALLINT,
    duracao_seg         INTEGER,
    distancia_m         INTEGER,
    concluida           BOOLEAN  NOT NULL DEFAULT FALSE,
    concluida_em        TIMESTAMPTZ
);
