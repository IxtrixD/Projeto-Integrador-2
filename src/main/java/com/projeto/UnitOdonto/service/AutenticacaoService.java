package com.projeto.UnitOdonto.service;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.projeto.UnitOdonto.dto.AtualizarPerfilRequest;
import com.projeto.UnitOdonto.dto.LoginRequest;
import com.projeto.UnitOdonto.dto.RegistroRequest;
import com.projeto.UnitOdonto.model.Usuario;
import com.projeto.UnitOdonto.repository.UsuarioRepository;

@Service
public class AutenticacaoService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public AutenticacaoService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public Optional<Usuario> autenticar(LoginRequest request) {
		String username = request.username().trim().toLowerCase(Locale.ROOT);

		return usuarioRepository.findByUsername(username)
				.filter(usuario -> passwordEncoder.matches(request.password(), usuario.getPasswordHash()));
	}

	public Optional<Usuario> registrar(RegistroRequest request) {
		String username = request.username().trim().toLowerCase(Locale.ROOT);
		if (usuarioRepository.existsByUsername(username)) {
			return Optional.empty();
		}

		String nome = primeiroValor(request.nomeCompleto(), request.nome());
		String data = primeiroValor(request.dataNascimento(), request.birthDate());
		Usuario usuario = new Usuario(username, passwordEncoder.encode(request.password()), nome,
				limpar(request.telefone()), parseData(data));
		return Optional.of(usuarioRepository.save(usuario));
	}

	public Optional<Usuario> atualizarPerfil(Long usuarioId, AtualizarPerfilRequest request) {
		return usuarioRepository.findById(usuarioId).map(usuario -> {
			String nome = primeiroValor(request.nomeCompleto(), request.nome());
			String data = primeiroValor(request.dataNascimento(), request.birthDate());
			usuario.atualizarPerfil(limpar(nome), limpar(request.telefone()), parseData(data));
			return usuarioRepository.save(usuario);
		});
	}

	public Optional<Usuario> buscarPorId(Long usuarioId) {
		return usuarioRepository.findById(usuarioId);
	}

	private LocalDate parseData(String valor) {
		String limpo = limpar(valor);
		if (limpo == null) {
			return null;
		}
		try {
			return LocalDate.parse(limpo);
		} catch (RuntimeException exception) {
			return null;
		}
	}

	private String limpar(String valor) {
		return valor == null || valor.isBlank() ? null : valor.trim();
	}

	private String primeiroValor(String primeiro, String segundo) {
		String primeiroLimpo = limpar(primeiro);
		return primeiroLimpo != null ? primeiroLimpo : limpar(segundo);
	}
}