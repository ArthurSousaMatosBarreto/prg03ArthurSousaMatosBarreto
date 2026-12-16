package br.com.ifba.usuario.entity;

import br.com.ifba.departamento.entity.Departamento;
import br.com.ifba.disciplina.entity.Disciplina;
import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.matricula.entity.Matricula;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa um curso do sistema academico.
 * Relacionamentos: professor (N:1), departamento (N:1),
 * disciplinas (1:N) e matriculas (1:N).
 * @author Arthur
 */
@Entity
@Table(name = "cursos")
public class Curso extends PersistenceEntity {

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "carga_horaria", nullable = false)
    private int cargaHoraria;

    // professor responsavel pelo curso (relacao 2)
    @ManyToOne
    @JoinColumn(name = "professor_id")
    private Usuario professor;

    // departamento que oferece o curso (relacao 5)
    @ManyToOne
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    // lado inverso: quem guarda a chave estrangeira e a Disciplina
    @OneToMany(mappedBy = "curso")
    private List<Disciplina> disciplinas = new ArrayList<>();

    // lado inverso: quem guarda a chave estrangeira e a Matricula
    @OneToMany(mappedBy = "curso")
    private List<Matricula> matriculas = new ArrayList<>();

    public Curso() {
    }

    public Curso(String nome, int cargaHoraria) {
        this.nome = nome;
        this.cargaHoraria = cargaHoraria;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(int cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public Usuario getProfessor() {
        return professor;
    }

    public void setProfessor(Usuario professor) {
        this.professor = professor;
    }

    public Departamento getDepartamento() {
        return departamento;
    }

    public void setDepartamento(Departamento departamento) {
        this.departamento = departamento;
    }

    public List<Disciplina> getDisciplinas() {
        return new ArrayList<>(disciplinas);
    }

    public List<Matricula> getMatriculas() {
        return new ArrayList<>(matriculas);
    }
}
