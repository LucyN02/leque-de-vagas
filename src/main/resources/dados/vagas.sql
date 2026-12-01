-- Colunas da frente 1 (empresa_id, publicada_em). As 12 vagas da aula 05
-- ficam para a medição da frente 4: quatro áreas, três senioridades, sete
-- aceitando iniciante.
--
-- Sem a coluna id: quem numera é o banco. Roda a cada subida; o WHERE NOT
-- EXISTS só insere com a tabela vazia.
INSERT INTO vaga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id, publicada_em)
SELECT * FROM (VALUES
    ('Pessoa Desenvolvedora Front-end Júnior', 'Telas do produto em React e Next.js, pareando com gente mais experiente.', 'Front-end', 'Júnior', 'Remoto', TRUE, 1, CURRENT_DATE),
    ('Estágio em Front-end', 'Primeiro contato com HTML, CSS e JavaScript num time de agência.', 'Front-end', 'Estágio', 'Presencial · Olinda', TRUE, 1, CURRENT_DATE),
    ('Pessoa Desenvolvedora Front-end Pleno', 'Dono de features inteiras, do desenho à publicação.', 'Front-end', 'Pleno', 'Remoto', FALSE, 1, CURRENT_DATE),
    ('Pessoa Desenvolvedora React Júnior', 'Interface da plataforma de cursos, com foco em acessibilidade.', 'Front-end', 'Júnior', 'Híbrido · Recife', TRUE, 1, CURRENT_DATE),
    ('Pessoa Desenvolvedora Java Júnior', 'APIs REST com Spring Boot, integrando transportadoras.', 'Back-end', 'Júnior', 'Remoto', TRUE, 1, CURRENT_DATE),
    ('Pessoa Desenvolvedora Back-end Pleno', 'Serviços de agendamento e faturamento, com fila e cache.', 'Back-end', 'Pleno', 'Remoto', FALSE, 1, CURRENT_DATE),
    ('Pessoa Desenvolvedora Node Pleno', 'Serviço de trilhas e progresso, em TypeScript.', 'Back-end', 'Pleno', 'Híbrido · Recife', FALSE, 1, CURRENT_DATE),
    ('Analista de Dados Júnior', 'SQL, planilhas e construção de painéis para clientes do varejo.', 'Dados', 'Júnior', 'Híbrido · Recife', TRUE, 1, CURRENT_DATE),
    ('Estágio em Dados', 'Limpeza de base e primeiros painéis, com acompanhamento semanal.', 'Dados', 'Estágio', 'Remoto', TRUE, 1, CURRENT_DATE),
    ('Pessoa Engenheira de Dados Pleno', 'Pipelines de rastreamento de carga, em Python e SQL.', 'Dados', 'Pleno', 'Remoto', FALSE, 1, CURRENT_DATE),
    ('Pessoa Desenvolvedora Mobile Júnior', 'Aplicativos em React Native para clientes da agência.', 'Mobile', 'Júnior', 'Remoto', TRUE, 1, CURRENT_DATE),
    ('Pessoa Desenvolvedora Android Júnior', 'Aplicativo de agenda para as clínicas parceiras.', 'Mobile', 'Júnior', 'Presencial · Recife', FALSE, 1, CURRENT_DATE)
) AS carga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id, publicada_em)
WHERE NOT EXISTS (SELECT 1 FROM vaga);
