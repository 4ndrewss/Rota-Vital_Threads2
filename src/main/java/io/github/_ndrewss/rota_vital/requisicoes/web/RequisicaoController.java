package io.github._ndrewss.rota_vital.requisicoes.web;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github._ndrewss.rota_vital.model.Requisicao;
import io.github._ndrewss.rota_vital.requisicoes.negocio.aplicacao.AtenderRequisicao;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.RequisicaoRepository;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.StatusRequisicao;

@RestController
@RequestMapping("/requisicoes")
public class RequisicaoController {

	private final RequisicaoRepository repository;
	private final AtenderRequisicao atenderRequisicao;

	public RequisicaoController(RequisicaoRepository repository, AtenderRequisicao atenderRequisicao) {
		this.repository = repository;
		this.atenderRequisicao = atenderRequisicao;
	}

	public record NovaRequisicao(String hospitalId, String tipoSanguineo, int quantidade) {
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Requisicao criar(@RequestBody NovaRequisicao pedido) {
		Requisicao requisicao = new Requisicao();
		requisicao.setId(UUID.randomUUID().toString());
		requisicao.setHospitalId(pedido.hospitalId());
		requisicao.setTipoSanguineo(pedido.tipoSanguineo());
		requisicao.setQuantidade(pedido.quantidade());
		requisicao.setDataHora(LocalDateTime.now());
		requisicao.setStatus(StatusRequisicao.PENDENTE);
		return repository.salvar(requisicao);
	}

	@GetMapping("/{id}")
	public Requisicao buscar(@PathVariable String id) {
		return repository.buscarPorId(id)
				.orElseThrow(() -> new NoSuchElementException("Requisição não encontrada: " + id));
	}

	@PostMapping("/{id}/atender")
	public Requisicao atender(@PathVariable String id) {
		return atenderRequisicao.executar(id);
	}

	@ExceptionHandler(NoSuchElementException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String naoEncontrada(NoSuchElementException erro) {
		return erro.getMessage();
	}
}