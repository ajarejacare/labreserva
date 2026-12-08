
-- LabReserva
-- Banco de dados: MySQL

CREATE DATABASE IF NOT EXISTS labreserva
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE labreserva;

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    perfil ENUM('ALUNO', 'PROFESSOR', 'ADMIN') NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS laboratorios (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nome VARCHAR(120) NOT NULL,
    capacidade INT NOT NULL,
    recursos TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_laboratorio_capacidade
        CHECK (capacidade > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reservas (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    laboratorio_id BIGINT UNSIGNED NOT NULL,
    usuario_id BIGINT UNSIGNED NOT NULL,
    data DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fim TIME NOT NULL,
    participantes INT NOT NULL,
    finalidade VARCHAR(200) NOT NULL,
    status ENUM(
        'PENDENTE',
        'CONFIRMADA',
        'RECUSADA',
        'CANCELADA'
    ) NOT NULL,
    criada_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    grupo_recorrencia CHAR(36) NULL,

    CONSTRAINT fk_reserva_laboratorio
        FOREIGN KEY (laboratorio_id)
        REFERENCES laboratorios(id),

    CONSTRAINT fk_reserva_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id),

    CONSTRAINT chk_reserva_participantes
        CHECK (participantes >= 1),

    CONSTRAINT chk_reserva_horario
        CHECK (hora_fim > hora_inicio),

    CONSTRAINT chk_reserva_finalidade
        CHECK (CHAR_LENGTH(finalidade) BETWEEN 5 AND 200)
) ENGINE=InnoDB;

SET @indice_existe = (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = 'labreserva'
      AND table_name = 'reservas'
      AND index_name = 'idx_reservas_conflito'
);
SET @criar_indice = IF(
    @indice_existe = 0,
    'CREATE INDEX idx_reservas_conflito
     ON reservas (laboratorio_id, data, hora_inicio, hora_fim, status)',
    'SELECT 1'
);
PREPARE stmt FROM @criar_indice;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT IGNORE INTO usuarios (nome, email, senha_hash, perfil) VALUES
    ('Administrador Teste', 'admin@ifsp.edu.br',
     '210000:0GXo010dz0/mIwkk2r+4Ww==:KZg/TI07EHRC4ITvU7QGT2cvl1pnafWJUnjJbE4QDh0=', 'ADMIN'),
    ('Professor Teste', 'professor@ifsp.edu.br',
     '210000:1VU5kiRZlCiT+Sdc51zkuA==:jBDHSNygmnddEZYwgAWioc+F58XzSH5bIjbH05bN5w8=', 'PROFESSOR'),
    ('Professora Teste', 'professora@ifsp.edu.br',
     '210000:1VU5kiRZlCiT+Sdc51zkuA==:jBDHSNygmnddEZYwgAWioc+F58XzSH5bIjbH05bN5w8=', 'PROFESSOR'),
    ('Aluno Teste', 'aluno@ifsp.edu.br',
     '210000:jCepJpqBuRjteJwNG4EA6g==:9VkG9Sdlzj2jwR2DU9RX1cYwMI3QJDwrVrPvOFOt6HM=', 'ALUNO'),
    ('Aluno Teste Dois', 'aluno2@ifsp.edu.br',
     '210000:jCepJpqBuRjteJwNG4EA6g==:9VkG9Sdlzj2jwR2DU9RX1cYwMI3QJDwrVrPvOFOt6HM=', 'ALUNO'),
    ('Aluna Teste Tres', 'aluna3@ifsp.edu.br',
     '210000:jCepJpqBuRjteJwNG4EA6g==:9VkG9Sdlzj2jwR2DU9RX1cYwMI3QJDwrVrPvOFOt6HM=', 'ALUNO');

INSERT IGNORE INTO laboratorios (codigo, nome, capacidade, recursos, ativo) VALUES
    ('LAB-01', 'Laboratorio de Informatica', 30,
     'Computadores, projetor e rede', TRUE),
    ('LAB-02', 'Laboratorio de Redes', 20,
     'Switches, roteadores e projetor', TRUE),
    ('LAB-03', 'Laboratorio de Eletronica', 24,
     'Osciloscopios, fontes e bancadas', TRUE),
    ('LAB-04', 'Laboratorio de Hardware', 18,
     'Equipamentos de manutencao', FALSE);

INSERT INTO reservas
    (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes,
     finalidade, status, criada_em, grupo_recorrencia)
SELECT l.id, u.id, CURDATE() - INTERVAL 10 DAY, '08:00:00', '10:00:00',
       12, 'Aula pratica passada confirmada', 'CONFIRMADA', NOW(), NULL
FROM laboratorios l CROSS JOIN usuarios u
WHERE l.codigo = 'LAB-01' AND u.email = 'professor@ifsp.edu.br'
  AND NOT EXISTS (
      SELECT 1 FROM reservas r
      WHERE r.laboratorio_id = l.id
        AND r.usuario_id = u.id
        AND r.data = CURDATE() - INTERVAL 10 DAY
        AND r.hora_inicio = '08:00:00'
        AND r.hora_fim = '10:00:00'
  );

INSERT INTO reservas
    (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes,
     finalidade, status, criada_em, grupo_recorrencia)
SELECT l.id, u.id, CURDATE() - INTERVAL 9 DAY, '10:00:00', '12:00:00',
       8, 'Solicitacao passada recusada', 'RECUSADA', NOW(), NULL
FROM laboratorios l CROSS JOIN usuarios u
WHERE l.codigo = 'LAB-02' AND u.email = 'aluno2@ifsp.edu.br'
  AND NOT EXISTS (
      SELECT 1 FROM reservas r
      WHERE r.laboratorio_id = l.id
        AND r.usuario_id = u.id
        AND r.data = CURDATE() - INTERVAL 9 DAY
        AND r.hora_inicio = '10:00:00'
        AND r.hora_fim = '12:00:00'
  );

INSERT INTO reservas
    (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes,
     finalidade, status, criada_em, grupo_recorrencia)
SELECT l.id, u.id, CURDATE() - INTERVAL 8 DAY, '14:00:00', '16:00:00',
       6, 'Reserva passada cancelada', 'CANCELADA', NOW(), NULL
FROM laboratorios l CROSS JOIN usuarios u
WHERE l.codigo = 'LAB-03' AND u.email = 'aluna3@ifsp.edu.br'
  AND NOT EXISTS (
      SELECT 1 FROM reservas r
      WHERE r.laboratorio_id = l.id
        AND r.usuario_id = u.id
        AND r.data = CURDATE() - INTERVAL 8 DAY
        AND r.hora_inicio = '14:00:00'
        AND r.hora_fim = '16:00:00'
  );

INSERT INTO reservas
    (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes,
     finalidade, status, criada_em, grupo_recorrencia)
SELECT l.id, u.id, CURDATE() + INTERVAL 1 DAY, '08:00:00', '10:00:00',
       10, 'Reserva futura aguardando aprovacao', 'PENDENTE', NOW(), NULL
FROM laboratorios l CROSS JOIN usuarios u
WHERE l.codigo = 'LAB-01' AND u.email = 'aluno@ifsp.edu.br'
  AND NOT EXISTS (
      SELECT 1 FROM reservas r
      WHERE r.laboratorio_id = l.id
        AND r.usuario_id = u.id
        AND r.data = CURDATE() + INTERVAL 1 DAY
        AND r.hora_inicio = '08:00:00'
        AND r.hora_fim = '10:00:00'
  );

INSERT INTO reservas
    (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes,
     finalidade, status, criada_em, grupo_recorrencia)
SELECT l.id, u.id, CURDATE() + INTERVAL 3 DAY, '14:00:00', '16:00:00',
       18, 'Aula futura confirmada', 'CONFIRMADA', NOW(), NULL
FROM laboratorios l CROSS JOIN usuarios u
WHERE l.codigo = 'LAB-01' AND u.email = 'professora@ifsp.edu.br'
  AND NOT EXISTS (
      SELECT 1 FROM reservas r
      WHERE r.laboratorio_id = l.id
        AND r.usuario_id = u.id
        AND r.data = CURDATE() + INTERVAL 3 DAY
        AND r.hora_inicio = '14:00:00'
        AND r.hora_fim = '16:00:00'
  );

INSERT INTO reservas
    (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes,
     finalidade, status, criada_em, grupo_recorrencia)
SELECT l.id, u.id, CURDATE() + INTERVAL 4 DAY, '09:00:00', '11:00:00',
       14, 'Pratica futura de redes', 'CONFIRMADA', NOW(), NULL
FROM laboratorios l CROSS JOIN usuarios u
WHERE l.codigo = 'LAB-02' AND u.email = 'professor@ifsp.edu.br'
  AND NOT EXISTS (
      SELECT 1 FROM reservas r
      WHERE r.laboratorio_id = l.id
        AND r.usuario_id = u.id
        AND r.data = CURDATE() + INTERVAL 4 DAY
        AND r.hora_inicio = '09:00:00'
        AND r.hora_fim = '11:00:00'
  );

-- Reservas extras para existir exemplo de cada status tanto no passado quanto no futuro (J01).
INSERT INTO reservas
    (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes,
     finalidade, status, criada_em, grupo_recorrencia)
SELECT l.id, u.id, CURDATE() - INTERVAL 7 DAY, '08:00:00', '10:00:00',
       5, 'Solicitacao passada sem resposta', 'PENDENTE', NOW(), NULL
FROM laboratorios l CROSS JOIN usuarios u
WHERE l.codigo = 'LAB-03' AND u.email = 'aluno2@ifsp.edu.br'
  AND NOT EXISTS (
      SELECT 1 FROM reservas r
      WHERE r.laboratorio_id = l.id
        AND r.usuario_id = u.id
        AND r.data = CURDATE() - INTERVAL 7 DAY
        AND r.hora_inicio = '08:00:00'
        AND r.hora_fim = '10:00:00'
  );

INSERT INTO reservas
    (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes,
     finalidade, status, criada_em, grupo_recorrencia)
SELECT l.id, u.id, CURDATE() + INTERVAL 6 DAY, '14:00:00', '16:00:00',
       7, 'Solicitacao futura recusada', 'RECUSADA', NOW(), NULL
FROM laboratorios l CROSS JOIN usuarios u
WHERE l.codigo = 'LAB-02' AND u.email = 'aluno@ifsp.edu.br'
  AND NOT EXISTS (
      SELECT 1 FROM reservas r
      WHERE r.laboratorio_id = l.id
        AND r.usuario_id = u.id
        AND r.data = CURDATE() + INTERVAL 6 DAY
        AND r.hora_inicio = '14:00:00'
        AND r.hora_fim = '16:00:00'
  );

INSERT INTO reservas
    (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes,
     finalidade, status, criada_em, grupo_recorrencia)
SELECT l.id, u.id, CURDATE() + INTERVAL 7 DAY, '10:00:00', '12:00:00',
       4, 'Reserva futura cancelada', 'CANCELADA', NOW(), NULL
FROM laboratorios l CROSS JOIN usuarios u
WHERE l.codigo = 'LAB-03' AND u.email = 'aluna3@ifsp.edu.br'
  AND NOT EXISTS (
      SELECT 1 FROM reservas r
      WHERE r.laboratorio_id = l.id
        AND r.usuario_id = u.id
        AND r.data = CURDATE() + INTERVAL 7 DAY
        AND r.hora_inicio = '10:00:00'
        AND r.hora_fim = '12:00:00'
  );

-- Consultas de conferência do requisito J01
SELECT perfil, COUNT(*) AS quantidade FROM usuarios GROUP BY perfil;
SELECT ativo, COUNT(*) AS quantidade FROM laboratorios GROUP BY ativo;
SELECT
    SUM(data < CURDATE()) AS reservas_passadas,
    SUM(data >= CURDATE()) AS reservas_futuras
FROM reservas;
SELECT status, COUNT(*) AS quantidade FROM reservas GROUP BY status;

-- Nenhuma linha deve ser retornada: reservas ativas não podem se sobrepor no mesmo laboratório.
SELECT r1.id AS reserva_1, r2.id AS reserva_2
FROM reservas r1
JOIN reservas r2
  ON r1.id < r2.id
 AND r1.laboratorio_id = r2.laboratorio_id
 AND r1.data = r2.data
 AND r1.status IN ('PENDENTE', 'CONFIRMADA')
 AND r2.status IN ('PENDENTE', 'CONFIRMADA')
 AND r1.hora_inicio < r2.hora_fim
 AND r1.hora_fim > r2.hora_inicio;


SELECT VERSION();