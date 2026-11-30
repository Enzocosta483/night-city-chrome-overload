-- NIGHT CITY: CHROME OVERLOAD
-- Projeto Avaliativo Integrador
-- Responsavel: Felipe de Almeida
-- Testes do banco de dados


USE night_city_chrome_overload;




-- TESTE 1: Verificar as tabelas existentes


SHOW TABLES;




-- TESTE 2: Verificar a estrutura das tabelas


DESCRIBE jogador;


DESCRIBE jogador_implante;




-- Inicia uma transacao para os testes


START TRANSACTION;




-- TESTE 3: Cadastrar um jogador temporario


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
    'Jogador Temporario',
    100,
    150,
    2,
    1,
    FALSE,
    'EM_ANDAMENTO'
);


SET @id_teste = LAST_INSERT_ID();


SELECT * FROM jogador
WHERE id = @id_teste;




-- TESTE 4: Atualizar os dados do jogador


UPDATE jogador
SET vida = 70,
    dinheiro = 250,
    maxdocs = 1,
    capitulo = 2
WHERE id = @id_teste;


SELECT * FROM jogador
WHERE id = @id_teste;




-- TESTE 5: Cadastrar implantes


INSERT INTO jogador_implante (
    jogador_id,
    codigo_implante,
    equipado
)
VALUES
    (@id_teste, 'GORILLA', TRUE),
    (@id_teste, 'SANDEVISTAN', TRUE),
    (@id_teste, 'MANTIS', FALSE);


SELECT * FROM jogador_implante
WHERE jogador_id = @id_teste;




-- TESTE 6: Alterar o estado de um implante


UPDATE jogador_implante
SET equipado = FALSE
WHERE jogador_id = @id_teste
AND codigo_implante = 'SANDEVISTAN';


SELECT * FROM jogador_implante
WHERE jogador_id = @id_teste;




-- TESTE 7: Consultar tabelas relacionadas


SELECT
    jogador.nome,
    jogador.vida,
    jogador.dinheiro,
    jogador_implante.codigo_implante,
    jogador_implante.equipado
FROM jogador
INNER JOIN jogador_implante
ON jogador.id = jogador_implante.jogador_id
WHERE jogador.id = @id_teste;




-- TESTE 8: Registrar a sincronizacao da Capri


INSERT INTO jogador_implante (
    jogador_id,
    codigo_implante,
    equipado
)
VALUES (
    @id_teste,
    'CAPRI',
    TRUE
);


UPDATE jogador
SET capri_sincronizada = TRUE
WHERE id = @id_teste;


SELECT * FROM jogador
WHERE id = @id_teste;




-- TESTE 9: Registrar o encerramento da partida


UPDATE jogador
SET status = 'VITORIA'
WHERE id = @id_teste;


SELECT * FROM jogador
WHERE id = @id_teste;




-- TESTE 10: Excluir registros temporarios


DELETE FROM jogador_implante
WHERE jogador_id = @id_teste;


DELETE FROM jogador
WHERE id = @id_teste;


-- Confirma que os registros foram removidos


SELECT * FROM jogador
WHERE id = @id_teste;


SELECT * FROM jogador_implante
WHERE jogador_id = @id_teste;




-- Desfaz as alteracoes realizadas na transacao


ROLLBACK;