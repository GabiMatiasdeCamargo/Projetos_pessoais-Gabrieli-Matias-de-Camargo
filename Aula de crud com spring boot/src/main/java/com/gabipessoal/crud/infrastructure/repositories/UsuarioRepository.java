package com.gabipessoal.crud.infrastructure.repositories;

import com.gabipessoal.crud.infrastructure.entities.Usuario;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

//Jpa tem metodos prontos pra salvar, deletar, fazer get by Id, find out
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByEmail(String email);

    @Transactional // se der qlqr erro ele n pode deletar o email

    void deleteByEmail(String email);
}
