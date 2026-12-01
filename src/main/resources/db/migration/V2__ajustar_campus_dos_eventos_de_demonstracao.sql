UPDATE evento e
SET local = replace(e.local, 'IFCE Campus Fortaleza', 'IFCE Campus Maracanaú')
FROM usuario u
WHERE u.id = e.organizador_id
  AND u.email = 'organizador@eventif.local'
  AND (e.titulo, e.local) IN (
      ('Semana de Computação', 'IFCE Campus Fortaleza · Auditório Central'),
      ('Jornada de Extensão', 'IFCE Campus Fortaleza · Bloco Didático')
  );
