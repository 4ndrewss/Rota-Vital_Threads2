package io.github._ndrewss.rota_vital.expedicao.negocio.aplicacao;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaTransporte;
import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaTransporteRepository;

@Service
public class EmitirGuia {

    private final GuiaTransporteRepository repository;
    private final Clock relogio;

    public EmitirGuia(GuiaTransporteRepository repository, Clock relogio) {
        this.repository = repository;
        this.relogio = relogio;
    }

    public GuiaTransporte executar(String requisicaoId, String hospitalId, List<UUID> bolsasIds) {
        GuiaTransporte guia = new GuiaTransporte(
                UUID.randomUUID().toString(),
                requisicaoId,
                hospitalId,
                bolsasIds,
                LocalDateTime.now(relogio)
        );
        return repository.salvar(guia);
    }
}