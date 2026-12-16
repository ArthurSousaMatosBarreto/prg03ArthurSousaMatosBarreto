package br.com.ifba.curso.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.ifba.departamento.dao.DepartamentoRepository;
import br.com.ifba.departamento.entity.Departamento;
import br.com.ifba.disciplina.dao.DisciplinaRepository;
import br.com.ifba.disciplina.entity.Disciplina;
import br.com.ifba.matricula.dao.MatriculaRepository;
import br.com.ifba.matricula.entity.Matricula;
import br.com.ifba.usuario.dao.UsuarioRepository;
import br.com.ifba.usuario.entity.Curso;
import br.com.ifba.usuario.entity.Endereco;
import br.com.ifba.usuario.entity.TipoUsuario;
import br.com.ifba.usuario.entity.Usuario;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

// Testa as 8 relacoes JPA com H2 em memoria: nao toca no MySQL.
@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
class CursoRepositoryTest {

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private DepartamentoRepository departamentoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MatriculaRepository matriculaRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    // le direto do banco (limpa o cache de 1o nivel antes de buscar)
    @Autowired
    private TestEntityManager em;

    private Usuario novoUsuario(String login, TipoUsuario tipo) {
        Usuario usuario = new Usuario("Fulano " + login, "11111111111", login, "Senha1234");
        usuario.setTipoUsuario(tipo);
        return usuarioRepository.saveAndFlush(usuario);
    }

    @Test
    void usuarioDeveGuardarEndereco() { // relacao 1
        Usuario usuario = new Usuario("Ana Souza", "22222222222", "ana", "Senha1234");
        usuario.setEndereco(new Endereco("Rua A", "Irecê", "44900-000"));

        Usuario salvo = usuarioRepository.saveAndFlush(usuario);
        em.clear();
        Usuario lido = em.find(Usuario.class, salvo.getId());

        assertEquals("Irecê", lido.getEndereco().getCidade());
    }

    @Test
    void cursoDeveGuardarProfessorEDepartamento() { // relacoes 2 e 5
        Departamento departamento = departamentoRepository.saveAndFlush(new Departamento("Informática"));
        Usuario professor = novoUsuario("prof", TipoUsuario.PROFESSOR);
        Curso curso = new Curso("POO", 80);
        curso.setProfessor(professor);
        curso.setDepartamento(departamento);

        Curso salvo = cursoRepository.saveAndFlush(curso);
        em.clear();
        Curso lido = em.find(Curso.class, salvo.getId());

        assertEquals("prof", lido.getProfessor().getLogin());
        assertEquals("Informática", lido.getDepartamento().getNome());
    }

    @Test
    void usuarioDeveGuardarDepartamento() { // relacao 6
        Departamento departamento = departamentoRepository.saveAndFlush(new Departamento("Letras"));
        Usuario usuario = new Usuario("Bia Lima", "33333333333", "bia", "Senha1234");
        usuario.setDepartamento(departamento);

        Usuario salvo = usuarioRepository.saveAndFlush(usuario);

        em.clear();
        assertEquals("Letras", em.find(Usuario.class, salvo.getId()).getDepartamento().getNome());
    }

    @Test
    void matriculaDeveLigarAlunoECurso() { // relacoes 3 e 4
        Usuario aluno = novoUsuario("aluno", TipoUsuario.ALUNO);
        Curso curso = cursoRepository.saveAndFlush(new Curso("Banco de Dados", 60));
        Matricula matricula = new Matricula();
        matricula.setAluno(aluno);
        matricula.setCurso(curso);
        matricula.setDataMatricula(LocalDate.of(2026, 12, 1));

        matriculaRepository.saveAndFlush(matricula);

        Matricula lida = matriculaRepository.findAll().get(0);
        assertEquals("aluno", lida.getAluno().getLogin());
        assertEquals("Banco de Dados", lida.getCurso().getNome());
    }

    @Test
    void naoDevePermitirMatriculaDuplicadaDoMesmoAlunoNoMesmoCurso() {
        Usuario aluno = novoUsuario("aluno2", TipoUsuario.ALUNO);
        Curso curso = cursoRepository.saveAndFlush(new Curso("Redes", 40));

        Matricula primeira = new Matricula();
        primeira.setAluno(aluno);
        primeira.setCurso(curso);
        primeira.setDataMatricula(LocalDate.now());
        matriculaRepository.saveAndFlush(primeira);

        Matricula repetida = new Matricula();
        repetida.setAluno(aluno);
        repetida.setCurso(curso);
        repetida.setDataMatricula(LocalDate.now());

        assertThrows(DataIntegrityViolationException.class,
                () -> matriculaRepository.saveAndFlush(repetida));
    }

    @Test
    void disciplinaDeveGuardarCursoEProfessor() { // relacoes 7 e 8
        Curso curso = cursoRepository.saveAndFlush(new Curso("Engenharia de Software", 80));
        Usuario professor = novoUsuario("prof2", TipoUsuario.PROFESSOR);
        Disciplina disciplina = new Disciplina();
        disciplina.setNome("UML");
        disciplina.setCurso(curso);
        disciplina.setProfessor(professor);

        Disciplina salva = disciplinaRepository.saveAndFlush(disciplina);
        em.clear();
        Disciplina lida = em.find(Disciplina.class, salva.getId());

        assertEquals("Engenharia de Software", lida.getCurso().getNome());
        assertEquals("prof2", lida.getProfessor().getLogin());
    }
}
