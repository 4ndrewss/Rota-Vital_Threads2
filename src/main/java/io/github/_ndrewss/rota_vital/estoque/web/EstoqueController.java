package io.github._ndrewss.rota_vital.estoque.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.EstoqueEmMemoria;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.Bolsa;

@RestController
@RequestMapping("/estoque/bolsas")
public class EstoqueController {

	private final EstoqueEmMemoria estoque;

	public EstoqueController(EstoqueEmMemoria estoque) {
		this.estoque = estoque;
	}

	public record NovaBolsa(String tipoSanguineo, LocalDate validade) {
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Bolsa cadastrar(@RequestBody NovaBolsa bolsa) {
		return estoque.cadastrar(bolsa.tipoSanguineo(), bolsa.validade());
	}

	@GetMapping
	public List<Bolsa> listar() {
		return estoque.listar();
	}
}