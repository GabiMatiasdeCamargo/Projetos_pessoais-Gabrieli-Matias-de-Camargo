package com.gabipessoal.crud.service;

import com.gabipessoal.crud.controller.LancamentoRequest;
import com.gabipessoal.crud.infrastructure.entities.Lancamento;
import com.gabipessoal.crud.infrastructure.repositories.LancamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
// Aplica as regras do CRUD e coordena o acesso ao repositório.
public class LancamentoService {
    // Componente que consulta e grava os lançamentos no banco.
    private final LancamentoRepository repository;

    public LancamentoService(LancamentoRepository repository) {
        this.repository = repository;
    }

    // Cria uma entidade a partir dos dados recebidos e a salva no banco.
    public Lancamento criar(LancamentoRequest request) {
        return repository.save(toEntity(request));
    }

    // Retorna todos os lançamentos cadastrados.
    public List<Lancamento> listar() {
        return repository.findAll();
    }

    // Busca pelo identificador ou informa que o recurso não existe (HTTP 404).
    public Lancamento buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lançamento não encontrado"));
    }

    // Substitui todos os campos do lançamento encontrado pelos dados recebidos.
    public Lancamento atualizar(Long id, LancamentoRequest request) {
        Lancamento lancamento = buscar(id);
        lancamento.setDescricao(request.descricao());
        lancamento.setValor(request.valor());
        lancamento.setTipo(request.tipo());
        lancamento.setCategoria(request.categoria());
        lancamento.setData(request.data());
        return repository.save(lancamento);
    }

    // Remove o lançamento; a busca prévia permite responder 404 se o ID não existir.
    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    // Converte os dados de entrada da API para a entidade persistida pelo JPA.
    private Lancamento toEntity(LancamentoRequest request) {
        Lancamento lancamento = new Lancamento();
        lancamento.setDescricao(request.descricao());
        lancamento.setValor(request.valor());
        lancamento.setTipo(request.tipo());
        lancamento.setCategoria(request.categoria());
        lancamento.setData(request.data());
        return lancamento;
    }
}
