package br.com.ifba.departamento.service;

import br.com.ifba.departamento.entity.Departamento;
import java.util.List;

public interface DepartamentoIService {

    Departamento save(Departamento departamento);

    List<Departamento> findAll();
}
