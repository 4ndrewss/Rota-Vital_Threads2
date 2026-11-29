package io.github._ndrewss.rota_vital.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.EstoqueEmMemoria;
import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.ResultadoReserva;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.Bolsa;

public class BolsaVencidaSteps {

	private LocalDate hoje;
	private EstoqueEmMemoria estoque;
	private Bolsa bolsa;
	private ResultadoReserva resultado;

	@Given("que hoje é {string}")
	public void queHojeE(String data) {
		hoje = LocalDate.parse(data);
		ZoneId zona = ZoneId.systemDefault();
		Clock relogioFixo = Clock.fixed(hoje.atStartOfDay(zona).toInstant(), zona);
		estoque = new EstoqueEmMemoria(relogioFixo);
	}

	@Given("existe uma bolsa de sangue {string} com validade ontem")
	public void existeBolsaVencidaOntem(String tipoSanguineo) {
		bolsa = estoque.cadastrar(tipoSanguineo, hoje.minusDays(1));
	}

	@When("eu tentar reservar {int} bolsa {string}")
	public void euTentarReservar(int quantidade, String tipoSanguineo) {
		resultado = estoque.reservar(tipoSanguineo, quantidade);
	}

	@Then("a reserva é recusada com o motivo {string}")
	public void aReservaERecusada(String motivo) {
		assertFalse(resultado.reservou());
		assertEquals(motivo, resultado.motivo());
	}

	@Then("a bolsa continua sem reserva")
	public void aBolsaContinuaSemReserva() {
		assertFalse(bolsa.isReservada());
	}
}