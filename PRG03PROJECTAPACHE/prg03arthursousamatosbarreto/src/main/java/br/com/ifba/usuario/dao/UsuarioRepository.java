package br.com.ifba.usuario.dao;

import br.com.ifba.usuario.entity.Usuario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>, UsuarioIDao {

    // O JpaRepository não tem update: save faz insert ou update conforme o id.
    // O cast resolve a ambiguidade entre UsuarioIDao.save e CrudRepository.save.
    @Override
    default Usuario update(Usuario usuario) {
        return ((CrudRepository<Usuario, Long>) this).save(usuario);
    }

    @Override
    @Query("SELECT u FROM Usuario u WHERE LOWER(u.nome) LIKE LOWER(CONCAT('%', :termo, '%')) ORDER BY u.nome")
    List<Usuario> findByNome(@Param("termo") String termo);

    boolean existsByLogin(String login);

    boolean existsByLoginAndIdNot(String login, Long id);

    // Mantém o contrato da UsuarioIDao (Service e Fake não mudam):
    // cadastro (idIgnorado == null) usa a primeira, edição usa a segunda.
    @Override
    default boolean existsByLogin(String login, Long idIgnorado) {
        return idIgnorado == null
                ? existsByLogin(login)
                : existsByLoginAndIdNot(login, idIgnorado);
    }
    // Duas condições (ativo + nome) e ordenação. Em nome derivado ficaria
    // findByAtivoTrueAndNomeContainingIgnoreCaseOrderByNomeAsc: ilegível.

    @Query("SELECT u FROM Usuario u WHERE u.ativo = true "
            + "AND LOWER(u.nome) LIKE LOWER(CONCAT('%', :termo, '%')) "
            + "ORDER BY u.nome ASC")
    List<Usuario> buscarAtivosPorNome(@Param("termo") String termo);
}