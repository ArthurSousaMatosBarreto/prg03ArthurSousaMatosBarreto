package br.com.ifba.departamento.controller;

import br.com.ifba.departamento.entity.Departamento;
import java.util.List;

public interface DepartamentoIController {

    Departamento save(Departamento departamento);

    List<Departamento> findAll();
}
