package br.com.ifba.departamento.dao;

import br.com.ifba.departamento.entity.Departamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartamentoRepository extends JpaRepository<Departamento, Long>, DepartamentoIDao {
}
