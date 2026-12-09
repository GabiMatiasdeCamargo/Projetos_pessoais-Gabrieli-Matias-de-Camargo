package com.gabipessoal.crud.infrastructure.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

// Lombok gera os acessores e o construtor vazio exigido pelo JPA.
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "lancamentos")
// Representa um lançamento financeiro e define como ele será armazenado na tabela.
public class Lancamento {
    // Identificador único gerado automaticamente pelo banco de dados.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome ou motivo do lançamento, obrigatório e limitado a 120 caracteres.
    @Column(nullable = false, length = 120)
    private String descricao;

    // Valor monetário com até 10 dígitos inteiros e 2 casas decimais.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    // Armazena o tipo como texto no banco: RECEITA ou DESPESA.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoLancamento tipo;

    // Grupo usado para classificar o lançamento, como Moradia ou Salário.
    @Column(nullable = false, length = 60)
    private String categoria;

    // Dia em que a receita foi recebida ou a despesa ocorreu.
    @Column(nullable = false)
    private LocalDate data;
}
