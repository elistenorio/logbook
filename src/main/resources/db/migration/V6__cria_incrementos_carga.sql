CREATE TABLE incrementos_carga (
    equipamento VARCHAR(30)   PRIMARY KEY,
    valor       NUMERIC(5, 2) NOT NULL
);

INSERT INTO incrementos_carga (equipamento, valor) VALUES
    ('BARRA', 2.5),
    ('HALTER', 2),
    ('MAQUINA', 5),
    ('CABO', 5),
    ('KETTLEBELL', 4);
