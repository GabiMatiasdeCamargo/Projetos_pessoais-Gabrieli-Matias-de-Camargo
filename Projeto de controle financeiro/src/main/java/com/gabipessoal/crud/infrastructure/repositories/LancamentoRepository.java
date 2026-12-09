package com.gabipessoal.crud.infrastructure.repositories;

import com.gabipessoal.crud.infrastructure.entities.Lancamento;
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring Data implementa automaticamente as operações CRUD deste repositório.
public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {
}
