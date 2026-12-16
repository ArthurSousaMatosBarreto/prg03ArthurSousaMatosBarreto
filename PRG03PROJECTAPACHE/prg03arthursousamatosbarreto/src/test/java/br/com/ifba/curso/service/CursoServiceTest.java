package br.com.ifba.curso.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.ifba.curso.dao.CursoIDao;
import br.com.ifba.curso.exception.CursoNaoEncontradoException;
import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.usuario.entity.Curso;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

    @Mock
    private CursoIDao dao;

    @InjectMocks
    private CursoService service;

    @Test
    void save_comCargaHorariaInvalida_lancaNegocioExceptionENaoSalva() {
        assertThrows(NegocioException.class, () -> service.save(new Curso("POO", 0)));
        verify(dao, never()).save(any(Curso.class));
    }

    @Test
    void save_semNome_lancaNegocioException() {
        assertThrows(NegocioException.class, () -> service.save(new Curso("  ", 60)));
    }

    @Test
    void save_comCursoValido_salvaNoDao() {
        when(dao.save(any(Curso.class))).thenAnswer(i -> i.getArgument(0));

        Curso salvo = service.save(new Curso("POO", 80));

        assertEquals("POO", salvo.getNome());
        verify(dao).save(any(Curso.class));
    }

    @Test
    void findById_comIdInexistente_lancaCursoNaoEncontradoException() {
        when(dao.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CursoNaoEncontradoException.class, () -> service.findById(99L));
    }

    @Test
    void update_comCursoInexistente_lancaCursoNaoEncontradoException() {
        Curso curso = new Curso("POO", 80);
        curso.setId(5L);
        when(dao.findById(5L)).thenReturn(Optional.empty());

        assertThrows(CursoNaoEncontradoException.class, () -> service.update(curso));
        verify(dao, never()).update(any(Curso.class));
    }
}
