package br.com.ifba.departamento.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.usuario.entity.Curso;
import br.com.ifba.usuario.entity.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Departamento da instituicao. Oferece cursos (1:N) e reune usuarios (1:N).
 * @author Arthur
 */
@Entity
@Table(name = "departamentos")
@NoArgsConstructor
@ToString(exclude = {"cursos", "usuarios"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Departamento extends PersistenceEntity {

    @EqualsAndHashCode.Include
    @Getter @Setter
    @Column(name = "nome", nullable = false, unique = true, length = 100)
    private String nome;

    // lado inverso das relacoes: a chave estrangeira fica em Curso e em Usuario
    @OneToMany(mappedBy = "departamento")
    private List<Curso> cursos = new ArrayList<>();

    @OneToMany(mappedBy = "departamento")
    private List<Usuario> usuarios = new ArrayList<>();

    public Departamento(String nome) {
        this.nome = nome;
    }
}
