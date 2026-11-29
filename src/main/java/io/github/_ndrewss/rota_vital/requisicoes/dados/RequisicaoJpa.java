package io.github._ndrewss.rota_vital.requisicoes.dados;

import java.time.LocalDateTime;

import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.StatusRequisicao;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "requisicao")
public class RequisicaoJpa {

	@Id
	private String id;
	private String hospitalId;
	private long tempoAtendimento;
	private LocalDateTime dataHora;
	private String tipoSanguineo;
	private int quantidade;

	@Enumerated(EnumType.STRING)
	private StatusRequisicao status;

	public RequisicaoJpa() {
	}

	public String getId() { return id; }
	public void setId(String id) { this.id = id; }

	public String getHospitalId() { return hospitalId; }
	public void setHospitalId(String hospitalId) { this.hospitalId = hospitalId; }

	public long getTempoAtendimento() { return tempoAtendimento; }
	public void setTempoAtendimento(long tempoAtendimento) { this.tempoAtendimento = tempoAtendimento; }

	public LocalDateTime getDataHora() { return dataHora; }
	public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

	public String getTipoSanguineo() { return tipoSanguineo; }
	public void setTipoSanguineo(String tipoSanguineo) { this.tipoSanguineo = tipoSanguineo; }

	public int getQuantidade() { return quantidade; }
	public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

	public StatusRequisicao getStatus() { return status; }
	public void setStatus(StatusRequisicao status) { this.status = status; }
}