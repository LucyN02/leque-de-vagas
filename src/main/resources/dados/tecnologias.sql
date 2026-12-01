INSERT INTO tecnologia (nome) VALUES
                                  ('Java'), ('Spring Boot'), ('Next.js'), ('SQL'),
                                  ('React'), ('TypeScript'), ('Python'), ('React Native'),
                                  ('Kotlin'), ('HTML e CSS')
    ON CONFLICT (nome) DO NOTHING;

INSERT INTO vaga_tecnologia (vaga_id, tecnologia_id)
SELECT v.id, t.id FROM vaga v JOIN tecnologia t ON
    (v.titulo = 'Desenvolvedor Backend Júnior' AND t.nome IN ('Java', 'Spring Boot', 'SQL'))
        OR (v.titulo = 'Estagiário Frontend' AND t.nome IN ('Next.js'))
        OR (v.titulo = 'Desenvolvedor Front-end Pleno'   AND t.nome IN ('React', 'TypeScript'))
        OR (v.titulo = 'Desenvolvedor React Júnior'      AND t.nome IN ('React', 'HTML e CSS'))
        OR (v.titulo = 'Desenvolvedor Java Júnior'       AND t.nome IN ('Java', 'Spring Boot', 'SQL'))
        OR (v.titulo = 'Desenvolvedor Back-end Pleno'    AND t.nome IN ('Java', 'Spring Boot'))
        OR (v.titulo = 'Desenvolvedor Node Pleno'        AND t.nome IN ('TypeScript', 'SQL'))
        OR (v.titulo = 'Analista de Dados Júnior'                AND t.nome IN ('SQL'))
        OR (v.titulo = 'Estágio em Dados'                        AND t.nome IN ('SQL', 'Python'))
        OR (v.titulo = 'Engenheiro de Dados Pleno'        AND t.nome IN ('Python', 'SQL'))
        OR (v.titulo = 'Desenvolvedor Mobile Júnior'     AND t.nome IN ('React Native', 'TypeScript'))
        OR (v.titulo = 'Desenvolvedor Android Júnior'    AND t.nome IN ('Kotlin'))
WHERE NOT EXISTS (SELECT 1 FROM vaga_tecnologia);