CREATE TABLE metas_series (
    grupo_muscular VARCHAR(30) PRIMARY KEY,
    series         INTEGER     NOT NULL
);

INSERT INTO metas_series (grupo_muscular, series) VALUES
    ('PEITO', 10),
    ('COSTAS', 10),
    ('OMBROS', 10),
    ('BICEPS', 10),
    ('TRICEPS', 10),
    ('ANTEBRACO', 10),
    ('QUADRICEPS', 10),
    ('POSTERIORES', 10),
    ('GLUTEOS', 10),
    ('ADUTORES', 10),
    ('PANTURRILHAS', 10),
    ('ABDOMEN', 10);
