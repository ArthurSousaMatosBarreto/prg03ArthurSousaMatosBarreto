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

    @Override
    @Query("SELECT COUNT(u) > 0 FROM Usuario u WHERE u.login = :login AND (:idIgnorado IS NULL OR u.id <> :idIgnorado)")
    boolean existsByLogin(@Param("login") String login, @Param("idIgnorado") Long idIgnorado);
}