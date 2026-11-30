-- NIGHT CITY: CHROME OVERLOAD
-- Projeto Avaliativo Integrador
-- Responsavel: Felipe de Almeida
-- Dados iniciais para demonstracao


USE night_city_chrome_overload;


-- Cadastro de um jogador de teste


INSERT INTO jogador (
    nome,
    vida,
    dinheiro,
    maxdocs,
    capitulo,
    capri_sincronizada,
    status
)
VALUES (
    'Edgerunner Teste',
    100,
    150,
    2,
    1,
    FALSE,
    'EM_ANDAMENTO'
);


-- Armazena o ID do jogador cadastrado


SET @jogador_teste_id = LAST_INSERT_ID();


-- Cadastra implantes de demonstracao


INSERT INTO jogador_implante (
    jogador_id,
    codigo_implante,
    equipado
)
VALUES
    (@jogador_teste_id, 'GORILLA', TRUE),
    (@jogador_teste_id, 'SANDEVISTAN', FALSE);


-- Exibe os jogadores cadastrados


SELECT * FROM jogador;


-- Exibe os implantes cadastrados


SELECT * FROM jogador_implante;