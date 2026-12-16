CREATE TABLE enderecos (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    rua    VARCHAR(150),
    cidade VARCHAR(100),
    cep    VARCHAR(10)
);

CREATE TABLE departamentos (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    CONSTRAINT uk_departamentos_nome UNIQUE (nome)
);