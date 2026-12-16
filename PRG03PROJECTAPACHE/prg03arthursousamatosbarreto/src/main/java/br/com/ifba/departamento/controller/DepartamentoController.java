package br.com.ifba.departamento.controller;

import br.com.ifba.departamento.entity.Departamento;
import br.com.ifba.departamento.service.DepartamentoIService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class DepartamentoController implements DepartamentoIController {

    private final DepartamentoIService service;

    @Override
    public Departamento save(Departamento departamento) {
        return service.save(departamento);
    }

    @Override
    public List<Departamento> findAll() {
        return service.findAll();
    }
}
