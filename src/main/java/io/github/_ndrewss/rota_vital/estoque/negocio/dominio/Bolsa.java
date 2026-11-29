package io.github._ndrewss.rota_vital.estoque.negocio.dominio;

import java.time.LocalDate;

public class Bolsa {

	private final String id;
	private final String tipoSanguineo;
	private final LocalDate validade;
	private boolean reservada;

	public Bolsa(String id, String tipoSanguineo, LocalDate validade) {
		this.id = id;
		this.tipoSanguineo = tipoSanguineo;
		this.validade = validade;
	}

	public boolean disponivel(LocalDate hoje) {
		return !reservada && !validade.isBefore(hoje);
	}

	public void reservar() {
		this.reservada = true;
	}

	public String getId() { return id; }
	public String getTipoSanguineo() { return tipoSanguineo; }
	public LocalDate getValidade() { return validade; }
	public boolean isReservada() { return reservada; }
}