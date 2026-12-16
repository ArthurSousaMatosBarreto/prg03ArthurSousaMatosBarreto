package br.com.ifba.usuario.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.usuario.interfaces.Autenticavel;
import br.com.ifba.departamento.entity.Departamento;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 *
 * @author PC
 */
@Entity
@Table(name = "usuarios")
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"senha", "endereco", "departamento"}) // a senha nunca vai para o log
// Identidade pelo login (chave de negócio), como já era antes do Lombok
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Usuario extends PersistenceEntity implements Autenticavel {

    @Getter @Setter
    @Column(name = "txtnome", nullable = false)
    private String nome;

    @Getter @Setter
    @Column(name = "txtcpf", nullable = false, length = 14)
    private String cpf;

    @Getter @Setter
    @Column(name = "combgen")
    private String genero;

    @Getter @Setter
    @Column(name = "data_nascimento")
    private String dataNascimento;

    @Getter @Setter
    @Column(name = "txt_telefone")
    private String telefone;

    @Getter @Setter
    @Column(name = "txtemail")
    private String email;

    @EqualsAndHashCode.Include
    @Getter @Setter
    @Column(name = "txtlogin", nullable = false, unique = true)
    private String login;

    @Getter @Setter
    @Column(name = "txtsenha", nullable = false)
    private String senha;

    @Getter @Setter
    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    @Getter @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_usuario")
    private TipoUsuario tipoUsuario = TipoUsuario.ALUNO; // valor padrao

    // relacao 1: um usuario tem um endereco (a chave estrangeira fica em usuarios)
    @Getter @Setter
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "endereco_id")
    private Endereco endereco;

    // relacao 6: um departamento reune varios usuarios
    @Getter @Setter
    @ManyToOne
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    @Transient
    private final List<Curso> cursos = new ArrayList<>();

    public Usuario(String nome, String cpf, String login, String senha) {
        this.nome = nome;
        this.cpf = cpf;
        this.login = login;
        this.senha = senha;
    }

    @Override
    public boolean autenticar(String login, String senha) { //compara os parametros recebidos com os internos
        return this.login.equals(login) && this.senha.equals(senha);
    }

    // nao expoe a lista diretamente: devolve uma copia
    public List<Curso> getCursos() {
        return new ArrayList<>(cursos);
    }

    // adiciona um curso sem deixar a lista original exposta
    public void adicionarCurso(Curso curso) {
        this.cursos.add(curso);
    }

    public String descreverPapel() {
        return "Usuario do sistema academico";
    }
}