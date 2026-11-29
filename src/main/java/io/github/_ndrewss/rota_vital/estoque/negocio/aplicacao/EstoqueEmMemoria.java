package io.github._ndrewss.rota_vital.estoque.negocio.aplicacao;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github._ndrewss.rota_vital.estoque.negocio.dominio.Bolsa;

@Service
public class EstoqueEmMemoria implements ReservaDeBolsas {

	private final List<Bolsa> bolsas = new ArrayList<>();
	private final Clock relogio;

	public EstoqueEmMemoria() {
		this(Clock.systemDefaultZone());
	}

	public EstoqueEmMemoria(Clock relogio) {
		this.relogio = relogio;
	}

	public synchronized Bolsa cadastrar(String tipoSanguineo, LocalDate validade) {
		Bolsa bolsa = new Bolsa(UUID.randomUUID().toString(), tipoSanguineo, validade);
		bolsas.add(bolsa);
		return bolsa;
	}

	public synchronized List<Bolsa> listar() {
		return List.copyOf(bolsas);
	}

	@Override
	public synchronized ResultadoReserva reservar(String tipoSanguineo, int quantidade) {
		LocalDate hoje = LocalDate.now(relogio);

		List<Bolsa> livresDoTipo = bolsas.stream()
				.filter(b -> b.getTipoSanguineo().equals(tipoSanguineo) && !b.isReservada())
				.toList();

		List<Bolsa> disponiveis = livresDoTipo.stream()
				.filter(b -> b.disponivel(hoje))
				.limit(quantidade)
				.toList();

		if (disponiveis.size() < quantidade) {
			boolean soTemVencidas = disponiveis.isEmpty() && !livresDoTipo.isEmpty();
			if (soTemVencidas) {
				return new ResultadoReserva(false, "Bolsa vencida");
			}
			return new ResultadoReserva(false, "Estoque insuficiente");
		}

		disponiveis.forEach(Bolsa::reservar);
		return new ResultadoReserva(true, quantidade + " bolsa(s) reservada(s)");
	}
}