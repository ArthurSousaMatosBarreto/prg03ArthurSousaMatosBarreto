package br.com.ifba.matricula.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.usuario.entity.Curso;
import br.com.ifba.usuario.entity.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidade associativa: resolve o N:N entre Aluno e Curso
 * e guarda os dados da matricula (data e nota).
 * @author Arthur
 */
@Entity
@Table(name = "matriculas",
        uniqueConstraints = @UniqueConstraint(columnNames = {"aluno_id", "curso_id"}))
@NoArgsConstructor
@ToString(exclude = {"aluno", "curso"})
public class Matricula extends PersistenceEntity {

    // aluno matriculado (relacao 3)
    @Getter @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Usuario aluno;

    // curso da matricula (relacao 4)
    @Getter @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @Getter @Setter
    @Column(name = "data_matricula", nullable = false)
    private LocalDate dataMatricula;

    @Getter @Setter
    @Column(name = "nota", precision = 4, scale = 2)
    private BigDecimal nota;
}
