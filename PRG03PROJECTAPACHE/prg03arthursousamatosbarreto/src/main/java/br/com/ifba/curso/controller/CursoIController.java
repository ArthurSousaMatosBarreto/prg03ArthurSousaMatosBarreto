package br.com.ifba.curso.controller;

import br.com.ifba.curso.dto.CursoListagemDTO;
import br.com.ifba.usuario.entity.Curso;
import java.util.List;

public interface CursoIController {

    Curso save(Curso curso);

    Curso update(Curso curso);

    void delete(Curso curso);

    Curso findById(Long id);

    List<Curso> findAll();

    List<CursoListagemDTO> listarParaTabela();
}
