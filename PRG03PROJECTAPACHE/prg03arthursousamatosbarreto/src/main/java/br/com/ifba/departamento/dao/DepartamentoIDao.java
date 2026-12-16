package br.com.ifba.departamento.dao;

import br.com.ifba.departamento.entity.Departamento;
import java.util.List;

public interface DepartamentoIDao {

    Departamento save(Departamento departamento);

    List<Departamento> findAll();
}
