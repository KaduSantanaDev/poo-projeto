CREATE TABLE IF NOT EXISTS leitor (
    id              SERIAL PRIMARY KEY,
    nome            VARCHAR(120) NOT NULL,
    cpf             VARCHAR(14)  NOT NULL UNIQUE,
    email           VARCHAR(120),
    telefone        VARCHAR(20),
    matricula       VARCHAR(20)  NOT NULL UNIQUE,
    data_inscricao  DATE         NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE IF NOT EXISTS funcionario (
    id              SERIAL PRIMARY KEY,
    nome            VARCHAR(120) NOT NULL,
    cpf             VARCHAR(14)  NOT NULL UNIQUE,
    email           VARCHAR(120),
    telefone        VARCHAR(20),
    cargo           VARCHAR(60)  NOT NULL,
    salario         NUMERIC(10,2) NOT NULL DEFAULT 0,
    data_admissao   DATE         NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE IF NOT EXISTS obra (
    id               SERIAL PRIMARY KEY,
    titulo           VARCHAR(200) NOT NULL,
    autor            VARCHAR(120) NOT NULL,
    editora          VARCHAR(120),
    ano_publicacao   INTEGER,
    isbn             VARCHAR(20)  UNIQUE
);

CREATE TABLE IF NOT EXISTS copia (
    id              SERIAL PRIMARY KEY,
    obra_id         INTEGER      NOT NULL REFERENCES obra(id) ON DELETE CASCADE,
    codigo_tombo    VARCHAR(30)  NOT NULL UNIQUE,
    status          VARCHAR(20)  NOT NULL DEFAULT 'DISPONIVEL'
);

CREATE TABLE IF NOT EXISTS emprestimo (
    id                       SERIAL PRIMARY KEY,
    leitor_id                INTEGER NOT NULL REFERENCES leitor(id),
    copia_id                 INTEGER NOT NULL REFERENCES copia(id),
    funcionario_id           INTEGER NOT NULL REFERENCES funcionario(id),
    data_emprestimo          DATE    NOT NULL DEFAULT CURRENT_DATE,
    data_devolucao_prevista  DATE    NOT NULL,
    data_devolucao_real      DATE
);

CREATE TABLE IF NOT EXISTS reserva (
    id            SERIAL PRIMARY KEY,
    leitor_id     INTEGER     NOT NULL REFERENCES leitor(id),
    obra_id       INTEGER     NOT NULL REFERENCES obra(id),
    data_reserva  DATE        NOT NULL DEFAULT CURRENT_DATE,
    status        VARCHAR(20) NOT NULL DEFAULT 'ATIVA'
);

INSERT INTO funcionario (nome, cpf, email, telefone, cargo, salario, data_admissao)
VALUES ('Maria Bibliotecária', '111.222.333-44', 'maria@biblioteca.local', '11999990000',
        'Bibliotecária Chefe', 4500.00, '2023-01-10')
ON CONFLICT DO NOTHING;

INSERT INTO leitor (nome, cpf, email, telefone, matricula, data_inscricao)
VALUES ('João Silva', '555.666.777-88', 'joao@example.com', '11988887777',
        'L0001', '2024-02-15')
ON CONFLICT DO NOTHING;

INSERT INTO obra (titulo, autor, editora, ano_publicacao, isbn)
VALUES ('Dom Casmurro', 'Machado de Assis', 'Companhia das Letras', 1899, '978-8535914849')
ON CONFLICT DO NOTHING;

INSERT INTO copia (obra_id, codigo_tombo, status)
SELECT id, 'T0001', 'DISPONIVEL' FROM obra WHERE isbn = '978-8535914849'
ON CONFLICT DO NOTHING;
