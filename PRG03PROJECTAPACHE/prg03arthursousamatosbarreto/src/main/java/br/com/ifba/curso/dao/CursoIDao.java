package br.com.ifba.curso.dao;

import br.com.ifba.usuario.entity.Curso;
import java.util.List;
import java.util.Optional;

public interface CursoIDao {

    Curso save(Curso curso);

    Curso update(Curso curso);

    void delete(Curso curso);

    Optional<Curso> findById(Long id);

    List<Curso> findAll();
}
