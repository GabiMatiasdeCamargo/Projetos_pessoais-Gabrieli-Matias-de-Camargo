package com.gabipessoal.crud.controller;

import com.gabipessoal.crud.infrastructure.entities.Lancamento;
import com.gabipessoal.crud.service.LancamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/lancamentos")
// Expõe as operações HTTP da API de lançamentos financeiros.
public class LancamentoController {
    // Serviço responsável pelas regras e operações de persistência.
    private final LancamentoService service;

    public LancamentoController(LancamentoService service) {
        this.service = service;
    }

    // Cadastra um lançamento validado e responde 201 com o endereço do novo recurso.
    @PostMapping
    public ResponseEntity<Lancamento> criar(@Valid @RequestBody LancamentoRequest request) {
        Lancamento criado = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    // Lista os lançamentos cadastrados.
    @GetMapping
    public List<Lancamento> listar() {
        return service.listar();
    }

    // Busca um lançamento pelo ID informado na URL.
    @GetMapping("/{id}")
    public Lancamento buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    // Atualiza todos os campos do lançamento com os dados validados do corpo.
    @PutMapping("/{id}")
    public Lancamento atualizar(@PathVariable Long id, @Valid @RequestBody LancamentoRequest request) {
        return service.atualizar(id, request);
    }

    // Exclui o lançamento e responde 204 quando a operação termina.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
