package br.com.ifba.disciplina.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.usuario.entity.Curso;
import br.com.ifba.usuario.entity.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Disciplina de um curso, lecionada por um professor.
 * @author Arthur
 */
@Entity
@Table(name = "disciplinas")
@NoArgsConstructor
@ToString(exclude = {"curso", "professor"})
public class Disciplina extends PersistenceEntity {

    @Getter @Setter
    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    // curso ao qual a disciplina pertence (relacao 7)
    @Getter @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    // professor que leciona a disciplina (relacao 8)
    @Getter @Setter
    @ManyToOne
    @JoinColumn(name = "professor_id")
    private Usuario professor;
}
