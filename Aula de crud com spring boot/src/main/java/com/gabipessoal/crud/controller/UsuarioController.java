package com.gabipessoal.crud.controller;

import com.gabipessoal.crud.infrastructure.entities.Usuario;
import com.gabipessoal.crud.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // controller padrao rest
@RequestMapping("/usuario")
@RequiredArgsConstructor // construtor
public class UsuarioController {
    private final UsuarioService usuarioService;

    @PostMapping //gravar dados
    public ResponseEntity<Void> salvarUsuario(@RequestBody Usuario usuario){ //melhor usar dto(classe de transferencia de objetos/de uma classe para a outra) que expor o usuario
    usuarioService.salvarUsuario(usuario);
    return ResponseEntity.ok().build(); //retornar qlqr reposta http
    }

    @GetMapping
    public ResponseEntity<Usuario> buscarUsuarioPorEmail(@RequestParam String email){
        return ResponseEntity.ok(usuarioService.buscarUsuarioPorEmail(email));
    }
    @DeleteMapping
    public ResponseEntity<Void> deletarUsuarioPorEmail(@RequestParam String email) {
        usuarioService.deletarUsuarioPorEmail(email);
        return ResponseEntity.ok().build();
    }
    @PutMapping //Atualiza tudo - Patch atualiza so uma parte
    public ResponseEntity<Void> atualizarUsuarioPorEmail(@RequestParam String email, @RequestBody Usuario usuario){
        usuarioService.atualizarUsuarioPorEmail(email, usuario);
        return ResponseEntity.ok().build();
    }
}
