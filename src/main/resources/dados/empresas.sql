INSERT INTO empresa (nome, slug, site, descricao) VALUES
    (
     'TechInclusiva', 'tech-inclusiva',
     'https://techinclusiva.org',
     'Empresa focada em formação e recrutamento de juniores.'
    )
    ON CONFLICT (slug) DO NOTHING;