INSERT INTO pessoa (nome, email, area, senioridade) VALUES
    ('Ana Souza', 'ana@email.com', 'Back-end', 'Júnior'),
    ('Bruno Lima', 'bruno@email.com', 'Front-end', 'Estágio'),
    ('Carla Mendes', 'carla@email.com', 'Dados', 'Júnior')
ON CONFLICT (email) DO NOTHING;
