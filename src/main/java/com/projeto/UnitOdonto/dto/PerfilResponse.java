package com.projeto.UnitOdonto.dto;

public record PerfilResponse(
		Long id,
		String username,
		String nomeCompleto,
		String telefone,
		String dataNascimento) {
}
