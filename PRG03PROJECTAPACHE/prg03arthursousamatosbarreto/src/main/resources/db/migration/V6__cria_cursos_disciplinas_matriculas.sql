CREATE TABLE cursos (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome            VARCHAR(150) NOT NULL,
    carga_horaria   INT NOT NULL,
    professor_id    BIGINT NULL,
    departamento_id BIGINT NULL,
    CONSTRAINT ck_cursos_carga_horaria CHECK (carga_horaria > 0),
    CONSTRAINT fk_cursos_professor     FOREIGN KEY (professor_id)    REFERENCES usuarios (id),
    CONSTRAINT fk_cursos_departamento  FOREIGN KEY (departamento_id) REFERENCES departamentos (id)
);

CREATE TABLE disciplinas (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome         VARCHAR(150) NOT NULL,
    curso_id     BIGINT NOT NULL,
    professor_id BIGINT NULL,
    CONSTRAINT fk_disciplinas_curso     FOREIGN KEY (curso_id)     REFERENCES cursos (id),
    CONSTRAINT fk_disciplinas_professor FOREIGN KEY (professor_id) REFERENCES usuarios (id)
);

CREATE TABLE matriculas (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    aluno_id       BIGINT NOT NULL,
    curso_id       BIGINT NOT NULL,
    data_matricula DATE   NOT NULL,
    nota           DECIMAL(4,2) NULL,
    CONSTRAINT uk_matriculas_aluno_curso UNIQUE (aluno_id, curso_id),
    CONSTRAINT fk_matriculas_aluno FOREIGN KEY (aluno_id) REFERENCES usuarios (id),
    CONSTRAINT fk_matriculas_curso FOREIGN KEY (curso_id) REFERENCES cursos (id)
);