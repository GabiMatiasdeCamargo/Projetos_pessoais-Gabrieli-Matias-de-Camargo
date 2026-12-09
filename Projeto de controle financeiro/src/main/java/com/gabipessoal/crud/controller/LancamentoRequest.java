package com.gabipessoal.crud.controller;

import com.gabipessoal.crud.infrastructure.entities.TipoLancamento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

// Formato dos dados recebidos pela API ao criar ou atualizar um lançamento.
public record LancamentoRequest(
        // Texto obrigatório com até 120 caracteres.
        @NotBlank @Size(max = 120) String descricao,
        // Valor mínimo de 0,01, com até 10 dígitos inteiros e 2 casas decimais.
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 10, fraction = 2) BigDecimal valor,
        // Tipo obrigatório: RECEITA ou DESPESA.
        @NotNull TipoLancamento tipo,
        // Categoria obrigatória com até 60 caracteres.
        @NotBlank @Size(max = 60) String categoria,
        // Data obrigatória no padrão ISO, por exemplo 2026-12-08.
        @NotNull LocalDate data
) {
}
