package com.gabipessoal.crud.infrastructure.entities;

import jakarta.persistence.*;
import lombok.*;

//minha tabela que vai ser salva no banco de dados / minha model de usuario
@Getter //Obter infromações de algum atributo
@Setter // Setar informaçoes
@AllArgsConstructor // Construtores para acessar essa minha classe
@NoArgsConstructor
@Builder // Update
@Table(name = "usuario") //tabela
@Entity //entidade

public class Usuario {
    @Id //id unico
    @GeneratedValue(strategy = GenerationType.IDENTITY) // gera automaticamente o nosso Id
    private Integer id;

    @Column(name= "email", unique = true)
    private String email;

    @Column(name = "Nome")
    private String nome;
}
