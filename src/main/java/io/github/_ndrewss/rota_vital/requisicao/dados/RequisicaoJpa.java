package io.github._ndrewss.rota_vital.requisicao.dados;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.StatusRequisicao;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "requisicao")
public class RequisicaoJpa {

    @Id
    @Column(nullable = false, length = 100)
    private String id;

    @Column(name = "hospital_id", nullable = false, length = 100)
    private String hospitalId;

    @Column(name = "tempo_atendimento", nullable = false)
    private long tempoAtendimento;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusRequisicao status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "requisicao_bolsas", joinColumns = @JoinColumn(name = "requisicao_id"))
    @OrderColumn(name = "ordem")
    @Column(name = "bolsa_id", nullable = false)
    private List<UUID> bolsasPedidas = new ArrayList<>();

    protected RequisicaoJpa() {
    }

    RequisicaoJpa(String id, String hospitalId, long tempoAtendimento, LocalDateTime dataHora,
            StatusRequisicao status, List<UUID> bolsasPedidas) {
        this.id = id;
        this.hospitalId = hospitalId;
        this.tempoAtendimento = tempoAtendimento;
        this.dataHora = dataHora;
        this.status = status;
        this.bolsasPedidas = bolsasPedidas == null ? new ArrayList<>() : new ArrayList<>(bolsasPedidas);
    }

    String getId() { return id; }
    String getHospitalId() { return hospitalId; }
    long getTempoAtendimento() { return tempoAtendimento; }
    LocalDateTime getDataHora() { return dataHora; }
    StatusRequisicao getStatus() { return status; }
    List<UUID> getBolsasPedidas() { return bolsasPedidas; }
}