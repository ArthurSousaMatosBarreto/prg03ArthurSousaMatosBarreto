package br.com.ifba.curso.dao;

import br.com.ifba.usuario.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

public interface CursoRepository extends JpaRepository<Curso, Long>, CursoIDao {

    // o Spring Data nao tem "update": o save faz o papel (mesmo padrao do UsuarioRepository)
    @Override
    default Curso update(Curso curso) {
        return ((CrudRepository<Curso, Long>) this).save(curso);
    }
}
