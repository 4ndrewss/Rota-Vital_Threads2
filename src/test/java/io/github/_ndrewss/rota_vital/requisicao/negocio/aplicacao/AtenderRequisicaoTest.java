package io.github._ndrewss.rota_vital.requisicao.negocio.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.ReservaDeBolsas;
import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.ResultadoReserva;
import io.github._ndrewss.rota_vital.expedicao.dados.GuiaTransporteRepositoryEmMemoria;
import io.github._ndrewss.rota_vital.expedicao.negocio.aplicacao.EmitirGuia;
import io.github._ndrewss.rota_vital.requisicao.negocio.aplicacao.AtenderRequisicao.ResultadoAtendimento;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.Requisicao;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.RequisicaoRepository;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.StatusRequisicao;

class AtenderRequisicaoTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 29, 17, 30);
    private final Clock relogio = Clock.fixed(AGORA.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @Test
    void atendeRequisicaoReservaBolsasEEEmiteGuia() {
        UUID b1 = UUID.randomUUID();
        UUID b2 = UUID.randomUUID();
        RequisicaoRepoEmMemoria repo = new RequisicaoRepoEmMemoria();
        repo.salvar(new Requisicao("req-1", "hosp-1", 0L, AGORA, StatusRequisicao.PENDENTE, List.of(b1, b2)));

        EstoqueFalso estoque = new EstoqueFalso(Set.of());
        GuiaTransporteRepositoryEmMemoria guiaRepo = new GuiaTransporteRepositoryEmMemoria();
        EmitirGuia emitirGuia = new EmitirGuia(guiaRepo, relogio);
        AtenderRequisicao casoDeUso = new AtenderRequisicao(repo, estoque, emitirGuia);

        ResultadoAtendimento resultado = casoDeUso.executar("req-1");

        assertTrue(resultado.atendida());
        assertNull(resultado.motivoRecusa());
        assertNotNull(resultado.guia());
        assertEquals("req-1", resultado.guia().getRequisicaoId());
        assertEquals(List.of(b1, b2), resultado.guia().getBolsasIds());
        assertEquals(StatusRequisicao.ATENDIDA, resultado.requisicao().getStatus());
        assertEquals(List.of(b1, b2), estoque.bolsasReservadas);
        assertEquals(1, guiaRepo.listar().size());
    }

    @Test
    void mantemRequisicaoPendenteENaoEmiteGuiaQuandoEstoqueRecusaReserva() {
        UUID b1 = UUID.randomUUID();
        UUID b2 = UUID.randomUUID();
        RequisicaoRepoEmMemoria repo = new RequisicaoRepoEmMemoria();
        repo.salvar(new Requisicao("req-2", "hosp-1", 0L, AGORA, StatusRequisicao.PENDENTE, List.of(b1, b2)));

        EstoqueFalso estoque = new EstoqueFalso(Set.of(b2));
        GuiaTransporteRepositoryEmMemoria guiaRepo = new GuiaTransporteRepositoryEmMemoria();
        EmitirGuia emitirGuia = new EmitirGuia(guiaRepo, relogio);
        AtenderRequisicao casoDeUso = new AtenderRequisicao(repo, estoque, emitirGuia);

        ResultadoAtendimento resultado = casoDeUso.executar("req-2");

        assertFalse(resultado.atendida());
        assertNull(resultado.guia());
        assertEquals("Bolsa vencida", resultado.motivoRecusa());
        assertEquals(StatusRequisicao.PENDENTE, repo.buscarPorId("req-2").orElseThrow().getStatus());
        assertTrue(guiaRepo.listar().isEmpty());
    }

    private static class EstoqueFalso implements ReservaDeBolsas {
        private final Set<UUID> recusadas;
        private final List<UUID> bolsasReservadas = new ArrayList<>();

        EstoqueFalso(Set<UUID> recusadas) {
            this.recusadas = recusadas;
        }

        @Override
        public ResultadoReserva reservar(UUID bolsaId, String requisicaoId) {
            if (recusadas.contains(bolsaId)) {
                return ResultadoReserva.recusada("Bolsa vencida");
            }
            bolsasReservadas.add(bolsaId);
            return ResultadoReserva.aceita();
        }
    }

    private static class RequisicaoRepoEmMemoria implements RequisicaoRepository {
        private final Map<String, Requisicao> dados = new HashMap<>();

        @Override
        public Requisicao salvar(Requisicao requisicao) {
            dados.put(requisicao.getId(), requisicao);
            return requisicao;
        }

        @Override
        public Optional<Requisicao> buscarPorId(String id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public List<Requisicao> listar() {
            return new ArrayList<>(dados.values());
        }
    }
}