package io.github._ndrewss.rota_vital.expedicao.negocio.aplicacao;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaRepository;
import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaTransporte;
import io.github._ndrewss.rota_vital.model.Requisicao;

@Service
public class EmitirGuia {

	private final GuiaRepository repository;

	public EmitirGuia(GuiaRepository repository) {
		this.repository = repository;
	}

	public GuiaTransporte executar(Requisicao requisicao) {
		GuiaTransporte guia = new GuiaTransporte(
				UUID.randomUUID().toString(),
				requisicao.getId(),
				requisicao.getHospitalId(),
				requisicao.getTipoSanguineo(),
				requisicao.getQuantidade(),
				LocalDateTime.now());
		return repository.salvar(guia);
	}
}