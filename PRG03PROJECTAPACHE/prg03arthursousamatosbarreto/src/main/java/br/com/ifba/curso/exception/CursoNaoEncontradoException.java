package br.com.ifba.curso.exception;

public class CursoNaoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CursoNaoEncontradoException(Long id) {
        super("Curso com id " + id + " não foi encontrado.");
    }
}
