package br.com.ifba.curso.dto;

import br.com.ifba.usuario.entity.Curso;

/**
 * Dados do curso que a tela precisa para montar a tabela.
 * A entidade nao vai direto para a view.
 */
public record CursoListagemDTO(Long id, String nome, int cargaHoraria,
                               String professor, String departamento) {

    public static CursoListagemDTO de(Curso curso) {
        return new CursoListagemDTO(
                curso.getId(),
                curso.getNome(),
                curso.getCargaHoraria(),
                curso.getProfessor() == null ? "-" : curso.getProfessor().getNome(),
                curso.getDepartamento() == null ? "-" : curso.getDepartamento().getNome());
    }
}
