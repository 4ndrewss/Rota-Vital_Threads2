package io.github._ndrewss.rota_vital.model;

import java.time.LocalDateTime;
import java.util.Objects;

import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.StatusRequisicao;

/**
 * Representa uma requisição de bolsas de sangue feita por um hospital.
 */
public class Requisicao {

	/** Identificador da requisição. */
	private String id;

	/** Hospital que fez a requisição. */
	private String hospitalId;

	/** Tempo de atendimento em milissegundos. */
	private long tempoAtendimento;

	/** Momento em que a requisição foi registrada. */
	private LocalDateTime dataHora;

	/** Tipo sanguíneo das bolsas pedidas (ex: O+). */
	private String tipoSanguineo;

	/** Quantidade de bolsas pedidas. */
	private int quantidade;

	/** Situação da requisição. Começa sempre PENDENTE. */
	private StatusRequisicao status = StatusRequisicao.PENDENTE;

	public Requisicao() {
	}

	public Requisicao(String hospitalId, long tempoAtendimento) {
		this(null, hospitalId, tempoAtendimento, LocalDateTime.now());
	}

	public Requisicao(String id, String hospitalId, long tempoAtendimento, LocalDateTime dataHora) {
		this.id = id;
		this.hospitalId = hospitalId;
		this.tempoAtendimento = tempoAtendimento;
		this.dataHora = dataHora;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getHospitalId() {
		return hospitalId;
	}

	public void setHospitalId(String hospitalId) {
		this.hospitalId = hospitalId;
	}

	public long getTempoAtendimento() {
		return tempoAtendimento;
	}

	public void setTempoAtendimento(long tempoAtendimento) {
		this.tempoAtendimento = tempoAtendimento;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}

	public void setDataHora(LocalDateTime dataHora) {
		this.dataHora = dataHora;
	}

	public String getTipoSanguineo() {
		return tipoSanguineo;
	}

	public void setTipoSanguineo(String tipoSanguineo) {
		this.tipoSanguineo = tipoSanguineo;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(int quantidade) {
		this.quantidade = quantidade;
	}

	public StatusRequisicao getStatus() {
		return status;
	}

	public void setStatus(StatusRequisicao status) {
		this.status = status;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Requisicao outra)) {
			return false;
		}
		return tempoAtendimento == outra.tempoAtendimento
				&& quantidade == outra.quantidade
				&& Objects.equals(id, outra.id)
				&& Objects.equals(hospitalId, outra.hospitalId)
				&& Objects.equals(dataHora, outra.dataHora)
				&& Objects.equals(tipoSanguineo, outra.tipoSanguineo)
				&& status == outra.status;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, hospitalId, tempoAtendimento, dataHora, tipoSanguineo, quantidade, status);
	}

	@Override
	public String toString() {
		return "Requisicao{" +
				"id='" + id + '\'' +
				", hospitalId='" + hospitalId + '\'' +
				", tempoAtendimento=" + tempoAtendimento +
				", dataHora=" + dataHora +
				", tipoSanguineo='" + tipoSanguineo + '\'' +
				", quantidade=" + quantidade +
				", status=" + status +
				'}';
	}

}