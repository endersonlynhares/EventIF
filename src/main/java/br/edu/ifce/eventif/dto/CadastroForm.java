package br.edu.ifce.eventif.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroForm(
        @NotBlank(message = "Informe seu nome.")
        @Size(max = 160, message = "Use até 160 caracteres.") String nome,
        @NotBlank(message = "Informe seu e-mail.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 254, message = "Use até 254 caracteres.") String email,
        @NotBlank(message = "Informe uma senha.")
        @Size(min = 8, max = 72, message = "Use de 8 a 72 caracteres.") String senha) {}
