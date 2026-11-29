package io.github._ndrewss.rota_vital.requisicoes.negocio.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.EstoqueEmMemoria;
import io.github._ndrewss.rota_vital.expedicao.dados.GuiaRepositoryEmMemoria;
import io.github._ndrewss.rota_vital.expedicao.negocio.aplicacao.EmitirGuia;
import io.github._ndrewss.rota_vital.model.Requisicao;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.StatusRequisicao;

class FluxoPontaAPontaTest {

	private final RepositorioFalso repositorio = new RepositorioFalso();
	private final EstoqueEmMemoria estoque = new EstoqueEmMemoria();
	private final GuiaRepositoryEmMemoria guias = new GuiaRepositoryEmMemoria();
	private final AtenderRequisicao atender = new AtenderRequisicao(repositorio, estoque, new EmitirGuia(guias));

	private void novaRequisicao(String tipo, int quantidade) {
		Requisicao requisicao = new Requisicao();
		requisicao.setId("req-1");
		requisicao.setHospitalId("HOSP-01");
		requisicao.setTipoSanguineo(tipo);
		requisicao.setQuantidade(quantidade);
		requisicao.setDataHora(LocalDateTime.now());
		requisicao.setStatus(StatusRequisicao.PENDENTE);
		repositorio.salvar(requisicao);
	}

	@Test
	void bolsaValidaAtendeRequisicaoEEmiteGuia() {
		estoque.cadastrar("O+", LocalDate.now().plusDays(10));
		novaRequisicao("O+", 1);

		Requisicao resultado = atender.executar("req-1");

		assertEquals(StatusRequisicao.ATENDIDA, resultado.getStatus());
		assertEquals(1, guias.listar().size());
	}

	@Test
	void bolsaVencidaERecusadaERequisicaoContinuaPendente() {
		estoque.cadastrar("O+", LocalDate.now().minusDays(1));
		novaRequisicao("O+", 1);

		Requisicao resultado = atender.executar("req-1");

		assertEquals(StatusRequisicao.PENDENTE, resultado.getStatus());
		assertTrue(guias.listar().isEmpty());
	}
}