package com.projeto.UnitOdonto.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
		@NotBlank String username,
		@NotBlank @Size(min = 8) String password,
		String nomeCompleto,
		String nome,
		String telefone,
		String dataNascimento,
		String birthDate) {
}
