package io.github._ndrewss.rota_vital.estoque.negocio.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import io.github._ndrewss.rota_vital.estoque.negocio.dominio.Bolsa;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.TipoSanguineo;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.Validade;

/** Cartão #13: o Estoque oferece uma interface pública; quem pede só vê "aceita" ou "recusada". */
class ReservaDeBolsasEstoqueTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 11, 27);
    private final Clock relogio = Clock.fixed(HOJE.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneId.of("UTC"));
    private final BolsaRepositoryEmMemoria repository = new BolsaRepositoryEmMemoria();
    private final ReservaDeBolsas reserva = new ReservaDeBolsasEstoque(new ReservarBolsa(repository, relogio));

    private Bolsa gravada(LocalDate validade) {
        return repository.salvar(Bolsa.nova(new TipoSanguineo("O+"), new Validade(validade)));
    }

    @Test
    void bolsaValidaEReservada() {
        Bolsa bolsa = gravada(HOJE.plusDays(2));

        ResultadoReserva resultado = reserva.reservar(bolsa.getId(), "req-1");

        assertTrue(resultado.reservada());
        assertNull(resultado.motivo());
        assertTrue(repository.buscarPorId(bolsa.getId()).orElseThrow().estaReservada());
    }

    @Test
    void bolsaVencidaERecusadaESemReserva() {
        Bolsa bolsa = gravada(HOJE.minusDays(1));

        ResultadoReserva resultado = reserva.reservar(bolsa.getId(), "req-1");

        assertFalse(resultado.reservada());
        assertEquals("Bolsa vencida", resultado.motivo());
        assertFalse(repository.buscarPorId(bolsa.getId()).orElseThrow().estaReservada());
    }

    @Test
    void bolsaJaReservadaERecusada() {
        Bolsa bolsa = gravada(HOJE.plusDays(2));
        reserva.reservar(bolsa.getId(), "req-1");

        ResultadoReserva resultado = reserva.reservar(bolsa.getId(), "req-2");

        assertFalse(resultado.reservada());
        assertEquals("Bolsa já reservada", resultado.motivo());
    }

    @Test
    void bolsaInexistenteERecusada() {
        ResultadoReserva resultado = reserva.reservar(UUID.randomUUID(), "req-1");

        assertFalse(resultado.reservada());
        assertEquals("Bolsa não encontrada", resultado.motivo());
    }
}