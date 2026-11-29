package io.github._ndrewss.rota_vital.requisicoes.negocio.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.ReservaDeBolsas;
import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.ResultadoReserva;
import io.github._ndrewss.rota_vital.expedicao.dados.GuiaRepositoryEmMemoria;
import io.github._ndrewss.rota_vital.expedicao.negocio.aplicacao.EmitirGuia;
import io.github._ndrewss.rota_vital.model.Requisicao;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.StatusRequisicao;

class AtenderRequisicaoTest {

	private Requisicao pendente(RepositorioFalso repositorio) {
		Requisicao requisicao = new Requisicao();
		requisicao.setId("req-1");
		requisicao.setHospitalId("HOSP-01");
		requisicao.setTipoSanguineo("O+");
		requisicao.setQuantidade(2);
		requisicao.setDataHora(LocalDateTime.now());
		requisicao.setStatus(StatusRequisicao.PENDENTE);
		return repositorio.salvar(requisicao);
	}

	@Test
	void reservaRecusadaMantemRequisicaoPendente() {
		RepositorioFalso repositorio = new RepositorioFalso();
		pendente(repositorio);
		ReservaDeBolsas estoqueFalso = (tipo, qtd) -> new ResultadoReserva(false, "sem estoque");
		EmitirGuia emitirGuia = new EmitirGuia(new GuiaRepositoryEmMemoria());

		Requisicao resultado = new AtenderRequisicao(repositorio, estoqueFalso, emitirGuia).executar("req-1");

		assertEquals(StatusRequisicao.PENDENTE, resultado.getStatus());
	}

	@Test
	void reservaAceitaMarcaRequisicaoComoAtendida() {
		RepositorioFalso repositorio = new RepositorioFalso();
		pendente(repositorio);
		ReservaDeBolsas estoqueFalso = (tipo, qtd) -> new ResultadoReserva(true, "ok");
		EmitirGuia emitirGuia = new EmitirGuia(new GuiaRepositoryEmMemoria());

		Requisicao resultado = new AtenderRequisicao(repositorio, estoqueFalso, emitirGuia).executar("req-1");

		assertEquals(StatusRequisicao.ATENDIDA, resultado.getStatus());
	}
}