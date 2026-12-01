INSERT INTO tecnologia (nome) VALUES
                                  ('Java'), ('Spring Boot'), ('Next.js'), ('SQL')
    ON CONFLICT (nome) DO NOTHING;

INSERT INTO vaga_tecnologia (vaga_id, tecnologia_id)
SELECT v.id, t.id FROM vaga v JOIN tecnologia t ON
    (v.titulo = 'Desenvolvedor Backend Júnior' AND t.nome IN ('Java', 'Spring Boot', 'SQL'))
        OR (v.titulo = 'Estagiário Frontend' AND t.nome IN ('Next.js'))
WHERE NOT EXISTS (SELECT 1 FROM vaga_tecnologia);