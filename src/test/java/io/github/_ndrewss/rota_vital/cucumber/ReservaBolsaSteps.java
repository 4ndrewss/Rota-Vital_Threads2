package io.github._ndrewss.rota_vital.cucumber;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.Bolsa;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.BolsaVencida;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.TipoSanguineo;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.Validade;

public class ReservaBolsaSteps {

private LocalDate dataReferencia;
private Bolsa bolsa;
private String motivoRecusa;

@Dado("que a data de referência é {string}")
public void queADataDeReferenciaE(String data) {
    this.dataReferencia = LocalDate.parse(data);
}

@Dado("existe uma bolsa de tipo {string} com validade {string}")
public void existeUmaBolsaDeTipoComValidade(String tipo, String validade) {
    this.bolsa = Bolsa.nova(new TipoSanguineo(tipo), new Validade(LocalDate.parse(validade)));
}

@Quando("tento reservar a bolsa para a requisição {string}")
public void tentoReservarABolsaParaARequisicao(String requisicaoId) {
    BolsaVencida excecao = assertThrows(BolsaVencida.class,
            () -> bolsa.reservar(requisicaoId, dataReferencia));
    String msg = excecao.getMessage() == null ? "" : excecao.getMessage();
    this.motivoRecusa = msg.toLowerCase().contains("bolsa vencida") ? "Bolsa vencida" : msg;
}

@Então("a reserva deve ser recusada com motivo {string}")
public void aReservaDeveSerRecusadaComMotivo(String motivoEsperado) {
    assertEquals(motivoEsperado, motivoRecusa);
    assertTrue(motivoEsperado.equalsIgnoreCase("Bolsa vencida"));
}

@Então("a bolsa deve continuar sem reserva")
public void aBolsaDeveContinuarSemReserva() {
    assertFalse(bolsa.estaReservada());
}
}