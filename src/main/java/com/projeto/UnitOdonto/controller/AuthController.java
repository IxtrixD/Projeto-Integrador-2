package com.projeto.UnitOdonto.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.projeto.UnitOdonto.dto.AtualizarPerfilRequest;
import com.projeto.UnitOdonto.dto.LoginRequest;
import com.projeto.UnitOdonto.dto.LoginResponse;
import com.projeto.UnitOdonto.dto.PerfilResponse;
import com.projeto.UnitOdonto.dto.RegistroRequest;
import com.projeto.UnitOdonto.service.AutenticacaoService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
public class AuthController {

	private final AutenticacaoService autenticacaoService;

	public AuthController(AutenticacaoService autenticacaoService) {
		this.autenticacaoService = autenticacaoService;
	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
		return autenticacaoService.autenticar(request)
				.map(usuario -> {
					session.setAttribute("usuarioId", usuario.getId());
					return ResponseEntity.ok(new LoginResponse("Login efetuado com sucesso", usuario.getUsername()));
				})
				.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(new LoginResponse("Usuário ou senha inválidos", null)));
	}

	@PostMapping({"/registrar", "/register", "/api/registrar", "/api/register"})
	public ResponseEntity<LoginResponse> registrar(@Valid @RequestBody RegistroRequest request, HttpSession session) {
		return autenticacaoService.registrar(request)
				.map(usuario -> {
					session.setAttribute("usuarioId", usuario.getId());
					return ResponseEntity.status(HttpStatus.CREATED)
							.body(new LoginResponse("Cadastro realizado com sucesso", usuario.getUsername()));
				})
				.orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new LoginResponse("Já existe uma conta com este usuário", null)));
	}

	@GetMapping("/api/perfil")
	public ResponseEntity<PerfilResponse> perfil(HttpSession session) {
		Long usuarioId = usuarioId(session);
		if (usuarioId == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return autenticacaoService.buscarPorId(usuarioId)
				.map(usuario -> ResponseEntity.ok(toPerfil(usuario)))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

	@PutMapping("/api/perfil")
	public ResponseEntity<PerfilResponse> atualizarPerfil(@RequestBody AtualizarPerfilRequest request, HttpSession session) {
		Long usuarioId = usuarioId(session);
		if (usuarioId == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return autenticacaoService.atualizarPerfil(usuarioId, request)
				.map(usuario -> ResponseEntity.ok(toPerfil(usuario)))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

	@PostMapping("/logout")
	public ResponseEntity<LoginResponse> logout(HttpSession session) {
		session.invalidate();
		return ResponseEntity.ok(new LoginResponse("Logout efetuado com sucesso", null));
	}

	private Long usuarioId(HttpSession session) {
		Object usuarioId = session.getAttribute("usuarioId");
		return usuarioId instanceof Long id ? id : null;
	}

	private PerfilResponse toPerfil(com.projeto.UnitOdonto.model.Usuario usuario) {
		return new PerfilResponse(usuario.getId(), usuario.getUsername(), usuario.getNomeCompleto(),
				usuario.getTelefone(), usuario.getDataNascimento() == null ? null : usuario.getDataNascimento().toString());
	}
}