EXPLAIN (ANALYZE, BUFFERS)
SELECT e.id, e.titulo, e.data_inicio, c.nome
FROM evento e
JOIN categoria c ON c.id = e.categoria_id
WHERE e.status = 'PUBLICADO'
ORDER BY e.data_inicio, e.id
LIMIT 9;

EXPLAIN (ANALYZE, BUFFERS)
SELECT e.id, e.titulo, e.data_inicio, c.nome
FROM evento e
JOIN categoria c ON c.id = e.categoria_id
WHERE e.status = 'PUBLICADO' AND e.categoria_id = :categoria_id
ORDER BY e.data_inicio, e.id
LIMIT 9;

EXPLAIN (ANALYZE, BUFFERS)
SELECT a.id, a.titulo, a.tipo, a.ministrante, a.inicio, a.fim,
       a.carga_horaria AS "cargaHoraria",
       a.vagas - COUNT(i.id) AS "vagasRestantes"
FROM atividade a
LEFT JOIN inscricao i ON i.atividade_id = a.id AND i.status = 'CONFIRMADA'
WHERE a.evento_id = :evento_id
GROUP BY a.id
ORDER BY a.inicio, a.id;

SELECT inicio, fim FROM atividade WHERE id = :atividade_id \gset

EXPLAIN (ANALYZE, BUFFERS)
SELECT i.id
FROM inscricao i
JOIN atividade a ON a.id = i.atividade_id
WHERE i.usuario_id = :usuario_id
  AND a.inicio < :'fim'::timestamp
  AND a.fim > :'inicio'::timestamp
FETCH FIRST 1 ROW ONLY;

EXPLAIN (ANALYZE, BUFFERS)
SELECT id
FROM inscricao
WHERE atividade_id = :atividade_id AND status = 'LISTA_ESPERA'
ORDER BY data_hora, id
LIMIT 1;

EXPLAIN (ANALYZE, BUFFERS)
SELECT 1
FROM inscricao alvo
JOIN inscricao outra ON outra.usuario_id = alvo.usuario_id
    AND outra.atividade_id <> alvo.atividade_id
JOIN atividade a ON a.id = outra.atividade_id
WHERE alvo.atividade_id = :atividade_id
  AND a.inicio < :'fim'::timestamp
  AND a.fim > :'inicio'::timestamp
FETCH FIRST 1 ROW ONLY;
