package com.gabipessoal.crud.service;

import com.gabipessoal.crud.infrastructure.entities.Usuario;
import com.gabipessoal.crud.infrastructure.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service //classe de servico
public class UsuarioService {
 private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public void salvarUsuario(Usuario usuario) { //metodo de salvar usuario
        repository.saveAndFlush(usuario); //salvar e fechar
    }
    public Usuario buscarUsuarioPorEmail(String email) {
        return repository.findByEmail(email).orElseThrow(
                () -> new RuntimeException("Email não Encontrado!")  //criando excecao
        );
    }

    public void deletarUsuarioPorEmail(String email) {
        repository.deleteByEmail(email);
    }

    public void atualizarUsuarioPorEmail(String email, Usuario usuario) {
        Usuario usuarioEntity = buscarUsuarioPorEmail(email);
        Usuario usuarioAtualizado = Usuario.builder()
                .id(usuarioEntity.getId())
                .email(usuario.getEmail() != null ? usuario.getEmail() : usuarioEntity.getEmail())
                .nome(usuario.getNome() != null ? usuario.getNome() : usuarioEntity.getNome())
                .build();
        repository.saveAndFlush(usuarioAtualizado);


    }
}
