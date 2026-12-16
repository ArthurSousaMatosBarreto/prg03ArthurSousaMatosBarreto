package br.com.ifba.disciplina.dao;

import br.com.ifba.disciplina.entity.Disciplina;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisciplinaRepository extends JpaRepository<Disciplina, Long> {
}
