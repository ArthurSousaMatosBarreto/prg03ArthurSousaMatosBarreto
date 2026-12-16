ALTER TABLE usuarios
    ADD COLUMN endereco_id     BIGINT NULL,
    ADD COLUMN departamento_id BIGINT NULL,
    ADD CONSTRAINT fk_usuarios_endereco     FOREIGN KEY (endereco_id)     REFERENCES enderecos (id),
    ADD CONSTRAINT fk_usuarios_departamento FOREIGN KEY (departamento_id) REFERENCES departamentos (id);