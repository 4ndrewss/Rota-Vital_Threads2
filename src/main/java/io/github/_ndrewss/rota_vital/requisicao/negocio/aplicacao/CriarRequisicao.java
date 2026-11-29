package io.github._ndrewss.rota_vital.requisicao.negocio.aplicacao;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.Requisicao;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.RequisicaoRepository;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.StatusRequisicao;

@Service
public class CriarRequisicao {

    private final RequisicaoRepository repository;
    private final Clock relogio;

    public CriarRequisicao(RequisicaoRepository repository, Clock relogio) {
        this.repository = repository;
        this.relogio = relogio;
    }

    public Requisicao executar(String hospitalId, List<UUID> bolsasPedidas) {
        if (hospitalId == null || hospitalId.isBlank()) {
            throw new IllegalArgumentException("hospitalId e obrigatorio");
        }
        List<UUID> bolsas = bolsasPedidas == null ? List.of() : List.copyOf(bolsasPedidas);

        Requisicao requisicao = new Requisicao(
                UUID.randomUUID().toString(),
                hospitalId.trim(),
                0L,
                LocalDateTime.now(relogio),
                StatusRequisicao.PENDENTE,
                bolsas
        );
        return repository.salvar(requisicao);
    }
}