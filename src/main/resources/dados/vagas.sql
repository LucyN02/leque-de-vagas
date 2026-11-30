INSERT INTO vaga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id, publicada_em)
SELECT * FROM (VALUES
                   ('Desenvolvedor Backend Júnior', 'Vaga para atuar com Java e APIs REST', 'Back-end', 'Júnior', 'Remoto', TRUE, 1, CURRENT_DATE),
                   ('Estagiário Frontend', 'Auxiliar no Next.js do produto principal', 'Front-end', 'Estágio', 'São Paulo, SP', TRUE, 1, CURRENT_DATE)
              ) AS carga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id, publicada_em)
WHERE NOT EXISTS (SELECT 1 FROM vaga);