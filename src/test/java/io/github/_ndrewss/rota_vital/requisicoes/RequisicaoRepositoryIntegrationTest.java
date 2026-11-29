package io.github._ndrewss.rota_vital.requisicoes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import io.github._ndrewss.rota_vital.model.Requisicao;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.RequisicaoRepository;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.StatusRequisicao;

@SpringBootTest
class RequisicaoRepositoryIntegrationTest {

	@Autowired
	private RequisicaoRepository repository;

	@Test
	void salvaEBuscaRequisicaoPorId() {
		Requisicao requisicao = new Requisicao();
		requisicao.setId("req-1");
		requisicao.setHospitalId("HOSP-01");
		requisicao.setTipoSanguineo("O+");
		requisicao.setQuantidade(2);
		requisicao.setDataHora(LocalDateTime.now());
		requisicao.setStatus(StatusRequisicao.PENDENTE);

		repository.salvar(requisicao);

		Optional<Requisicao> encontrada = repository.buscarPorId("req-1");

		assertTrue(encontrada.isPresent());
		assertEquals("HOSP-01", encontrada.get().getHospitalId());
		assertEquals("O+", encontrada.get().getTipoSanguineo());
		assertEquals(2, encontrada.get().getQuantidade());
		assertEquals(StatusRequisicao.PENDENTE, encontrada.get().getStatus());
	}
}