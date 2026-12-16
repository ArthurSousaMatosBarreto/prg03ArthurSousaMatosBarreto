package br.com.ifba.curso.service;

import br.com.ifba.curso.dao.CursoIDao;
import br.com.ifba.curso.dto.CursoListagemDTO;
import br.com.ifba.curso.exception.CursoNaoEncontradoException;
import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.usuario.entity.Curso;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CursoService implements CursoIService {

    private final CursoIDao dao;

    @Override
    public Curso save(Curso curso) {
        validar(curso);
        log.info("Salvando curso: {}", curso.getNome());
        return dao.save(curso);
    }

    @Override
    public Curso update(Curso curso) {
        buscarOuFalhar(curso.getId()); // lança CursoNaoEncontradoException se não existir
        validar(curso);
        log.info("Atualizando curso id={}", curso.getId());
        return dao.update(curso);
    }

    @Override
    public void delete(Curso curso) {
        log.info("Removendo curso id={}", curso.getId());
        dao.delete(curso);
    }

    @Override
    public Curso findById(Long id) {
        return buscarOuFalhar(id);
    }

    @Override
    public List<Curso> findAll() {
        return dao.findAll();
    }

    @Override
    public List<CursoListagemDTO> listarParaTabela() {
        return dao.findAll().stream().map(CursoListagemDTO::de).toList();
    }

    // regras de negócio do curso ficam aqui, não na tela
    private void validar(Curso curso) {
        if (curso.getNome() == null || curso.getNome().isBlank()) {
            log.warn("Tentativa de salvar curso sem nome");
            throw new NegocioException("Nome do curso é obrigatório.");
        }
        if (curso.getCargaHoraria() <= 0) {
            log.warn("Carga horária inválida: {}", curso.getCargaHoraria());
            throw new NegocioException("Carga horária deve ser maior que zero.");
        }
    }

    private Curso buscarOuFalhar(Long id) {
        return dao.findById(id).orElseThrow(() -> new CursoNaoEncontradoException(id));
    }
}
