package io.github._ndrewss.rota_vital.estoque.negocio.aplicacao;

public interface ReservaDeBolsas {

	ResultadoReserva reservar(String tipoSanguineo, int quantidade);
}