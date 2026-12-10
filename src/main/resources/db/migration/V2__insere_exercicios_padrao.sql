INSERT INTO exercicios (nome, grupo_muscular, equipamento, tipo) VALUES
    ('Supino inclinado com barra',    'PEITO',        'BARRA',         'PESO_REPS'),
    ('Supino inclinado com halteres', 'PEITO',        'HALTER',        'PESO_REPS'),
    ('Supino reto com barra',         'PEITO',        'BARRA',         'PESO_REPS'),
    ('Supino reto com halteres',      'PEITO',        'HALTER',        'PESO_REPS'),
    ('Crucifixo na máquina',          'PEITO',        'MAQUINA',       'PESO_REPS'),
    ('Crucifixo com halteres',        'PEITO',        'HALTER',        'PESO_REPS'),
    ('Paralela assistida',            'PEITO',        'MAQUINA',       'PESO_REPS'),

    ('Puxada pronada',                'COSTAS',       'CABO',          'PESO_REPS'),
    ('Puxada neutra (triângulo)',     'COSTAS',       'CABO',          'PESO_REPS'),
    ('Remada pronada',                'COSTAS',       'BARRA',         'PESO_REPS'),
    ('Remada unilateral',             'COSTAS',       'HALTER',        'PESO_REPS'),
    ('Pulldown',                      'COSTAS',       'CABO',          'PESO_REPS'),

    ('Desenvolvimento no Smith',      'OMBROS',       'MAQUINA',       'PESO_REPS'),
    ('Desenvolvimento com halteres',  'OMBROS',       'HALTER',        'PESO_REPS'),
    ('Elevação lateral com halteres', 'OMBROS',       'HALTER',        'PESO_REPS'),
    ('Elevação lateral na polia',     'OMBROS',       'CABO',          'PESO_REPS'),

    ('Rosca bayesiana',               'BICEPS',       'CABO',          'PESO_REPS'),
    ('Rosca alternada com halteres',  'BICEPS',       'HALTER',        'PESO_REPS'),
    ('Rosca direta com barra',        'BICEPS',       'BARRA',         'PESO_REPS'),
    ('Rosca Scott com barra',         'BICEPS',       'BARRA',         'PESO_REPS'),
    ('Rosca Scott com halteres',      'BICEPS',       'HALTER',        'PESO_REPS'),
    ('Rosca martelo',                 'BICEPS',       'HALTER',        'PESO_REPS'),

    ('Tríceps na polia com barra V',  'TRICEPS',      'CABO',          'PESO_REPS'),
    ('Tríceps na corda',              'TRICEPS',      'CABO',          'PESO_REPS'),
    ('Tríceps unilateral na polia',   'TRICEPS',      'CABO',          'PESO_REPS'),

    ('Hack squat',                    'QUADRICEPS',   'MAQUINA',       'PESO_REPS'),
    ('Leg press',                     'QUADRICEPS',   'MAQUINA',       'PESO_REPS'),
    ('Leg press unilateral',          'QUADRICEPS',   'MAQUINA',       'PESO_REPS'),
    ('Cadeira extensora',             'QUADRICEPS',   'MAQUINA',       'PESO_REPS'),
    ('Cadeira abdutora',              'GLUTEOS',      'MAQUINA',       'PESO_REPS'),
    ('Cadeira adutora',               'ADUTORES',     'MAQUINA',       'PESO_REPS'),
    ('Stiff',                         'POSTERIORES',  'BARRA',         'PESO_REPS'),
    ('Cadeira flexora',               'POSTERIORES',  'MAQUINA',       'PESO_REPS'),
    ('Mesa flexora',                  'POSTERIORES',  'MAQUINA',       'PESO_REPS'),
    ('Panturrilha no leg press',      'PANTURRILHAS', 'MAQUINA',       'PESO_REPS'),

    ('Abdominal na polia',            'ABDOMEN',      'CABO',          'PESO_REPS'),

    ('Remo ergométrico',              'CARDIO',       'MAQUINA',       'DISTANCIA_TEMPO'),
    ('Bicicleta ergométrica',         'CARDIO',       'MAQUINA',       'DISTANCIA_TEMPO'),
    ('Esteira',                       'CARDIO',       'MAQUINA',       'DISTANCIA_TEMPO');

INSERT INTO exercicio_grupos_secundarios (exercicio_id, grupo_muscular)
SELECT e.id, s.grupo_muscular
FROM (VALUES
    ('Supino inclinado com barra',    'OMBROS'),
    ('Supino inclinado com barra',    'TRICEPS'),
    ('Supino inclinado com halteres', 'OMBROS'),
    ('Supino inclinado com halteres', 'TRICEPS'),
    ('Supino reto com barra',         'TRICEPS'),
    ('Supino reto com barra',         'OMBROS'),
    ('Supino reto com halteres',      'TRICEPS'),
    ('Supino reto com halteres',      'OMBROS'),
    ('Crucifixo na máquina',          'OMBROS'),
    ('Crucifixo com halteres',        'OMBROS'),
    ('Paralela assistida',            'TRICEPS'),
    ('Paralela assistida',            'OMBROS'),

    ('Puxada pronada',                'BICEPS'),
    ('Puxada neutra (triângulo)',     'BICEPS'),
    ('Remada pronada',                'BICEPS'),
    ('Remada pronada',                'OMBROS'),
    ('Remada unilateral',             'BICEPS'),

    ('Desenvolvimento no Smith',      'TRICEPS'),
    ('Desenvolvimento com halteres',  'TRICEPS'),

    ('Rosca direta com barra',        'ANTEBRACO'),
    ('Rosca martelo',                 'ANTEBRACO'),

    ('Hack squat',                    'GLUTEOS'),
    ('Leg press',                     'GLUTEOS'),
    ('Leg press unilateral',          'GLUTEOS'),
    ('Stiff',                         'GLUTEOS')
) AS s (nome, grupo_muscular)
JOIN exercicios e ON e.nome = s.nome;
