package io.github._ndrewss.rota_vital.expedicao.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaRepository;
import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaTransporte;

@RestController
@RequestMapping("/guias")
public class GuiaController {

	private final GuiaRepository repository;

	public GuiaController(GuiaRepository repository) {
		this.repository = repository;
	}

	@GetMapping
	public List<GuiaTransporte> listar() {
		return repository.listar();
	}

	@GetMapping("/{id}")
	public ResponseEntity<GuiaTransporte> buscar(@PathVariable String id) {
		return repository.buscarPorId(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}
}