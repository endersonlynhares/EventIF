package br.edu.ifce.eventif.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaForm(
        @NotBlank(message = "Informe o nome da categoria.")
        @Size(max = 100, message = "Use até 100 caracteres.") String nome) {}
