package io.github._ndrewss.rota_vital.requisicao.negocio.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Requisicao {

    private String id;
    private String hospitalId;
    private long tempoAtendimento;
    private LocalDateTime dataHora;
    private StatusRequisicao status;
    private List<UUID> bolsasPedidas;

    public Requisicao() {
        this.status = StatusRequisicao.PENDENTE;
        this.bolsasPedidas = new ArrayList<>();
    }

    public Requisicao(String hospitalId, long tempoAtendimento) {
        this(null, hospitalId, tempoAtendimento, LocalDateTime.now(), StatusRequisicao.PENDENTE, List.of());
    }

    public Requisicao(String id, String hospitalId, long tempoAtendimento, LocalDateTime dataHora) {
        this(id, hospitalId, tempoAtendimento, dataHora, StatusRequisicao.PENDENTE, List.of());
    }

    public Requisicao(String id, String hospitalId, long tempoAtendimento, LocalDateTime dataHora,
            StatusRequisicao status, List<UUID> bolsasPedidas) {
        this.id = id;
        this.hospitalId = hospitalId;
        this.tempoAtendimento = tempoAtendimento;
        this.dataHora = dataHora;
        this.status = status == null ? StatusRequisicao.PENDENTE : status;
        this.bolsasPedidas = bolsasPedidas == null ? new ArrayList<>() : new ArrayList<>(bolsasPedidas);
    }

    public void iniciarAtendimento() {
        this.status = StatusRequisicao.EM_ATENDIMENTO;
    }

    public void concluirAtendimento() {
        this.status = StatusRequisicao.ATENDIDA;
    }

    public void manterPendente() {
        this.status = StatusRequisicao.PENDENTE;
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

    public StatusRequisicao getStatus() {
        return status;
    }

    public void setStatus(StatusRequisicao status) {
        this.status = status;
    }

    public List<UUID> getBolsasPedidas() {
        return Collections.unmodifiableList(bolsasPedidas);
    }

    public void setBolsasPedidas(List<UUID> bolsasPedidas) {
        this.bolsasPedidas = bolsasPedidas == null ? new ArrayList<>() : new ArrayList<>(bolsasPedidas);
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
                && Objects.equals(id, outra.id)
                && Objects.equals(hospitalId, outra.hospitalId)
                && Objects.equals(dataHora, outra.dataHora)
                && status == outra.status
                && Objects.equals(bolsasPedidas, outra.bolsasPedidas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, hospitalId, tempoAtendimento, dataHora, status, bolsasPedidas);
    }

    @Override
    public String toString() {
        return "Requisicao{" +
                "id='" + id + '\'' +
                ", hospitalId='" + hospitalId + '\'' +
                ", tempoAtendimento=" + tempoAtendimento +
                ", dataHora=" + dataHora +
                ", status=" + status +
                ", bolsasPedidas=" + bolsasPedidas +
                '}';
    }
}