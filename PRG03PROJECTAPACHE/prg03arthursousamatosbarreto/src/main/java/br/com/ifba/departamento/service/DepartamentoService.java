package br.com.ifba.departamento.service;

import br.com.ifba.departamento.dao.DepartamentoIDao;
import br.com.ifba.departamento.entity.Departamento;
import br.com.ifba.infrastructure.exception.NegocioException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepartamentoService implements DepartamentoIService {

    private final DepartamentoIDao dao;

    @Override
    public Departamento save(Departamento departamento) {
        if (departamento.getNome() == null || departamento.getNome().isBlank()) {
            log.warn("Tentativa de salvar departamento sem nome");
            throw new NegocioException("Nome do departamento é obrigatório.");
        }
        log.info("Salvando departamento: {}", departamento.getNome());
        return dao.save(departamento);
    }

    @Override
    public List<Departamento> findAll() {
        return dao.findAll();
    }
}
