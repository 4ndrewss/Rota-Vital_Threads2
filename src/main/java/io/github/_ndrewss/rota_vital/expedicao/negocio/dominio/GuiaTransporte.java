package io.github._ndrewss.rota_vital.expedicao.negocio.dominio;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class GuiaTransporte {

    private final String id;
    private final String requisicaoId;
    private final String hospitalId;
    private final List<UUID> bolsasIds;
    private final LocalDateTime emitidaEm;

    public GuiaTransporte(String id, String requisicaoId, String hospitalId,
            List<UUID> bolsasIds, LocalDateTime emitidaEm) {
        this.id = Objects.requireNonNull(id);
        this.requisicaoId = Objects.requireNonNull(requisicaoId);
        this.hospitalId = Objects.requireNonNull(hospitalId);
        this.bolsasIds = bolsasIds == null ? List.of() : List.copyOf(bolsasIds);
        this.emitidaEm = Objects.requireNonNull(emitidaEm);
    }

    public String getId() {
        return id;
    }

    public String getRequisicaoId() {
        return requisicaoId;
    }

    public String getHospitalId() {
        return hospitalId;
    }

    public List<UUID> getBolsasIds() {
        return bolsasIds;
    }

    public LocalDateTime getEmitidaEm() {
        return emitidaEm;
    }
}