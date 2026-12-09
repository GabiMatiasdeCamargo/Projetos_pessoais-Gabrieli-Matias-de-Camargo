package com.gabipessoal.crud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// Classe de configuração e ponto de entrada da aplicação Spring Boot.
public class CrudApplication {

	public static void main(String[] args) {
		// Inicia o servidor e registra os componentes da aplicação.
		SpringApplication.run(CrudApplication.class, args);
	}

}
