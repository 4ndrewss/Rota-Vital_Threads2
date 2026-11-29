package io.github._ndrewss.rota_vital.requisicao.dados;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.Requisicao;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.RequisicaoRepository;

@SpringBootTest
class RequisicaoRepositoryJpaIntegracaoTest {

private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 27, 10, 30);

@Autowired
private RequisicaoRepository repository;

@Autowired
private JdbcTemplate jdbc;

@BeforeEach
void limparBanco() {
    jdbc.update("delete from requisicao");
}

@Test
void salvaEBuscaRequisicaoNoH2() {
    Requisicao requisicao = new Requisicao("req-100", "hosp-recife-1", 120L, AGORA);

    repository.salvar(requisicao);
    Requisicao lida = repository.buscarPorId("req-100").orElseThrow();

    assertEquals("req-100", lida.getId());
    assertEquals("hosp-recife-1", lida.getHospitalId());
    assertEquals(120L, lida.getTempoAtendimento());
    assertEquals(AGORA, lida.getDataHora());
}

@Test
void buscarIdInexistenteRetornaVazio() {
    assertEquals(Optional.empty(), repository.buscarPorId("inexistente"));
}

@Test
void listaRequisicoesPersistidas() {
    repository.salvar(new Requisicao("req-1", "hosp-a", 50L, AGORA));
    repository.salvar(new Requisicao("req-2", "hosp-b", 80L, AGORA.plusMinutes(1)));

    assertEquals(2, repository.listar().size());
    assertTrue(repository.listar().stream().anyMatch(r -> r.getId().equals("req-2")));
}
}