package br.com.ifba.curso.controller;

import br.com.ifba.curso.dto.CursoListagemDTO;
import br.com.ifba.curso.service.CursoIService;
import br.com.ifba.usuario.entity.Curso;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class CursoController implements CursoIController {

    private final CursoIService service;

    @Override
    public Curso save(Curso curso) {
        return service.save(curso);
    }

    @Override
    public Curso update(Curso curso) {
        return service.update(curso);
    }

    @Override
    public void delete(Curso curso) {
        service.delete(curso);
    }

    @Override
    public Curso findById(Long id) {
        return service.findById(id);
    }

    @Override
    public List<Curso> findAll() {
        return service.findAll();
    }

    @Override
    public List<CursoListagemDTO> listarParaTabela() {
        return service.listarParaTabela();
    }
}
