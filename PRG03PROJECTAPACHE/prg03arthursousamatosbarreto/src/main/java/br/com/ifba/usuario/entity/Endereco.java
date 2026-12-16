package br.com.ifba.usuario.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Endereco de um usuario (relacao 1:1 com Usuario).
 * @author Arthur
 */
@Entity
@Table(name = "enderecos")
public class Endereco extends PersistenceEntity {

    @Column(name = "rua", length = 150)
    private String rua;

    @Column(name = "cidade", length = 100)
    private String cidade;

    @Column(name = "cep", length = 10)
    private String cep;

    public Endereco() {
    }

    public Endereco(String rua, String cidade, String cep) {
        this.rua = rua;
        this.cidade = cidade;
        this.cep = cep;
    }

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        this.rua = rua;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }
}
