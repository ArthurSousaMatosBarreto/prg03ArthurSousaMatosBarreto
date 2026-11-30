package br.com.ifba.usuario.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ifba.usuario.entity.Usuario;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

// Sobe só a camada JPA, com H2 em memória: não toca no MySQL.
@DataJpaTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository repository;

    private Usuario salvar(String nome, String cpf, String login, boolean ativo) {
        Usuario usuario = new Usuario(nome, cpf, login, "Senha1234");
        usuario.setAtivo(ativo);
        return repository.saveAndFlush(usuario);
    }

    // ---------- Task 04: consultas derivadas ----------

    @Test
    void existsByLogin_comLoginExistente_retornaTrue() {
        salvar("Ana Souza", "11111111111", "ana", true);

        assertTrue(repository.existsByLogin("ana"));
    }

    @Test
    void existsByLogin_comLoginInexistente_retornaFalse() {
        assertFalse(repository.existsByLogin("ninguem"));
    }

    @Test
    void existsByLoginAndIdNot_ignoraOProprioUsuario() {
        Usuario ana = salvar("Ana Souza", "11111111111", "ana", true);

        // na edição, o login dela não conta como repetido
        assertFalse(repository.existsByLoginAndIdNot("ana", ana.getId()));
    }

    @Test
    void existsByLoginAndIdNot_comOutroUsuarioComOMesmoLogin_retornaTrue() {
        salvar("Ana Souza", "11111111111", "ana", true);
        Usuario bruno = salvar("Bruno Lima", "22222222222", "bruno", true);

        assertTrue(repository.existsByLoginAndIdNot("ana", bruno.getId()));
    }

    @Test
    void existsByLogin_comIdIgnoradoNulo_usaACheckagemDeCadastro() {
        salvar("Ana Souza", "11111111111", "ana", true);

        assertTrue(repository.existsByLogin("ana", null));
    }

    // ---------- Task 05: @Query com duas condições e ordenação ----------

    @Test
    void buscarAtivosPorNome_devolveSoAtivosEmOrdemAlfabetica() {
        salvar("Carlos Souza", "33333333333", "carlos", true);
        salvar("Ana Souza", "11111111111", "ana", true);
        salvar("Zeca Souza", "44444444444", "zeca", false); // inativo: não entra
        salvar("Bruno Lima", "22222222222", "bruno", true);  // nome não casa

        List<Usuario> resultado = repository.buscarAtivosPorNome("souza");

        assertEquals(2, resultado.size());
        assertEquals("Ana Souza", resultado.get(0).getNome());
        assertEquals("Carlos Souza", resultado.get(1).getNome());
    }

    @Test
    void buscarAtivosPorNome_semCorrespondencia_devolveListaVazia() {
        salvar("Ana Souza", "11111111111", "ana", true);

        assertTrue(repository.buscarAtivosPorNome("xyz").isEmpty());
    }
}