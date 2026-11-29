package io.github._ndrewss.rota_vital.requisicoes.negocio.aplicacao;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.ReservaDeBolsas;
import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.ResultadoReserva;
import io.github._ndrewss.rota_vital.expedicao.negocio.aplicacao.EmitirGuia;
import io.github._ndrewss.rota_vital.model.Requisicao;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.RequisicaoRepository;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.StatusRequisicao;

@Service
public class AtenderRequisicao {

	private final RequisicaoRepository repository;
	private final ReservaDeBolsas estoque;
	private final EmitirGuia emitirGuia;

	public AtenderRequisicao(RequisicaoRepository repository, ReservaDeBolsas estoque, EmitirGuia emitirGuia) {
		this.repository = repository;
		this.estoque = estoque;
		this.emitirGuia = emitirGuia;
	}

	public Requisicao executar(String id) {
		Requisicao requisicao = repository.buscarPorId(id)
				.orElseThrow(() -> new NoSuchElementException("Requisição não encontrada: " + id));

		if (requisicao.getStatus() == StatusRequisicao.ATENDIDA) {
			return requisicao;
		}

		ResultadoReserva resultado = estoque.reservar(requisicao.getTipoSanguineo(), requisicao.getQuantidade());

		if (resultado.reservou()) {
			requisicao.setStatus(StatusRequisicao.ATENDIDA);
			requisicao.setTempoAtendimento(
					Duration.between(requisicao.getDataHora(), LocalDateTime.now()).toMillis());
			Requisicao salva = repository.salvar(requisicao);
			emitirGuia.executar(salva);
			return salva;
		}

		// reserva recusada: a requisição continua PENDENTE e nada é salvo
		return requisicao;
	}
}