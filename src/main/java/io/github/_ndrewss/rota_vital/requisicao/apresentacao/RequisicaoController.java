package io.github._ndrewss.rota_vital.requisicao.apresentacao;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github._ndrewss.rota_vital.requisicao.negocio.aplicacao.AtenderRequisicao;
import io.github._ndrewss.rota_vital.requisicao.negocio.aplicacao.AtenderRequisicao.ResultadoAtendimento;
import io.github._ndrewss.rota_vital.requisicao.negocio.aplicacao.CriarRequisicao;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.Requisicao;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.RequisicaoRepository;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.StatusRequisicao;

@RestController
@RequestMapping("/requisicoes")
public class RequisicaoController {

    public record CriarRequisicaoRequest(String hospitalId, List<UUID> bolsasPedidas) {
    }

    public record RequisicaoResponse(String id, String hospitalId, long tempoAtendimento, LocalDateTime dataHora,
            StatusRequisicao status, List<UUID> bolsasPedidas, String motivoRecusa) {

        static RequisicaoResponse de(Requisicao requisicao) {
            return de(requisicao, null);
        }

        static RequisicaoResponse de(Requisicao requisicao, String motivoRecusa) {
            return new RequisicaoResponse(
                    requisicao.getId(),
                    requisicao.getHospitalId(),
                    requisicao.getTempoAtendimento(),
                    requisicao.getDataHora(),
                    requisicao.getStatus(),
                    requisicao.getBolsasPedidas(),
                    motivoRecusa
            );
        }
    }

    private final CriarRequisicao criarRequisicao;
    private final AtenderRequisicao atenderRequisicao;
    private final RequisicaoRepository repository;

    public RequisicaoController(CriarRequisicao criarRequisicao, AtenderRequisicao atenderRequisicao,
            RequisicaoRepository repository) {
        this.criarRequisicao = criarRequisicao;
        this.atenderRequisicao = atenderRequisicao;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<RequisicaoResponse> criar(@RequestBody CriarRequisicaoRequest request) {
        Requisicao criada = criarRequisicao.executar(request.hospitalId(), request.bolsasPedidas());
        return ResponseEntity.created(URI.create("/requisicoes/" + criada.getId()))
                .body(RequisicaoResponse.de(criada));
    }

    @GetMapping("/{id}")
    public RequisicaoResponse buscar(@PathVariable String id) {
        Requisicao encontrada = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Requisicao nao encontrada: " + id));
        return RequisicaoResponse.de(encontrada);
    }

    @PostMapping("/{id}/atender")
    public ResponseEntity<RequisicaoResponse> atender(@PathVariable String id) {
        ResultadoAtendimento resultado = atenderRequisicao.executar(id);
        RequisicaoResponse body = RequisicaoResponse.de(resultado.requisicao(), resultado.motivoRecusa());
        if (!resultado.atendida()) {
            return ResponseEntity.unprocessableEntity().body(body);
        }
        return ResponseEntity.ok(body);
    }
}