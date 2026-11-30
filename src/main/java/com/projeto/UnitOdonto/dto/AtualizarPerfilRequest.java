package com.projeto.UnitOdonto.dto;

public record AtualizarPerfilRequest(
		String nomeCompleto,
		String nome,
		String telefone,
		String dataNascimento,
		String birthDate) {
}
