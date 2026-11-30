package com.projeto.UnitOdonto.model;

import java.time.LocalDate;
import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 254)
	private String username;

	@Column(name = "password_hash", nullable = false, length = 100)
	private String passwordHash;

	@Column(name = "nome_completo", length = 120)
	private String nomeCompleto;

	@Column(length = 30)
	private String telefone;

	@Column(name = "data_nascimento")
	private LocalDate dataNascimento;

	protected Usuario() {
	}

	public Usuario(String username, String passwordHash) {
		this.username = username.trim().toLowerCase(Locale.ROOT);
		this.passwordHash = passwordHash;
	}

	public Usuario(String username, String passwordHash, String nomeCompleto, String telefone, LocalDate dataNascimento) {
		this(username, passwordHash);
		this.nomeCompleto = nomeCompleto;
		this.telefone = telefone;
		this.dataNascimento = dataNascimento;
	}

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public String getNomeCompleto() {
		return nomeCompleto;
	}

	public String getTelefone() {
		return telefone;
	}

	public LocalDate getDataNascimento() {
		return dataNascimento;
	}

	public void atualizarPerfil(String nomeCompleto, String telefone, LocalDate dataNascimento) {
		this.nomeCompleto = nomeCompleto;
		this.telefone = telefone;
		this.dataNascimento = dataNascimento;
	}
}