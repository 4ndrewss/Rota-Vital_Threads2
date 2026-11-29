package io.github._ndrewss.rota_vital.expedicao.apresentacao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaTransporte;
import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaTransporteRepository;

@RestController
@RequestMapping("/expedicao/guias")
public class ExpedicaoController {

    public record GuiaResponse(String id, String requisicaoId, String hospitalId,
            List<UUID> bolsasIds, LocalDateTime emitidaEm) {

        static GuiaResponse de(GuiaTransporte guia) {
            return new GuiaResponse(
                    guia.getId(),
                    guia.getRequisicaoId(),
                    guia.getHospitalId(),
                    guia.getBolsasIds(),
                    guia.getEmitidaEm()
            );
        }
    }

    private final GuiaTransporteRepository repository;

    public ExpedicaoController(GuiaTransporteRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<GuiaResponse> listar() {
        return repository.listar().stream().map(GuiaResponse::de).toList();
    }

    @GetMapping("/{id}")
    public GuiaResponse buscar(@PathVariable String id) {
        GuiaTransporte guia = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Guia nao encontrada: " + id));
        return GuiaResponse.de(guia);
    }
}