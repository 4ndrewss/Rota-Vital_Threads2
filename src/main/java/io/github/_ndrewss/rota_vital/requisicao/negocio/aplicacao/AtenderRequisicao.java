package io.github._ndrewss.rota_vital.requisicao.negocio.aplicacao;

import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.ReservaDeBolsas;
import io.github._ndrewss.rota_vital.estoque.negocio.aplicacao.ResultadoReserva;
import io.github._ndrewss.rota_vital.expedicao.negocio.aplicacao.EmitirGuia;
import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaTransporte;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.Requisicao;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.RequisicaoRepository;

@Service
public class AtenderRequisicao {

    public record ResultadoAtendimento(Requisicao requisicao, GuiaTransporte guia,
            boolean atendida, String motivoRecusa) {
    }

    private final RequisicaoRepository repository;
    private final ReservaDeBolsas reservaDeBolsas;
    private final EmitirGuia emitirGuia;

    public AtenderRequisicao(RequisicaoRepository repository, ReservaDeBolsas reservaDeBolsas,
            EmitirGuia emitirGuia) {
        this.repository = repository;
        this.reservaDeBolsas = reservaDeBolsas;
        this.emitirGuia = emitirGuia;
    }

    public ResultadoAtendimento executar(String requisicaoId) {
        Requisicao requisicao = repository.buscarPorId(requisicaoId)
                .orElseThrow(() -> new IllegalArgumentException("Requisicao nao encontrada: " + requisicaoId));

        requisicao.iniciarAtendimento();

        for (UUID bolsaId : requisicao.getBolsasPedidas()) {
            ResultadoReserva resultado = reservaDeBolsas.reservar(bolsaId, requisicao.getId());
            if (!resultado.reservada()) {
                requisicao.manterPendente();
                Requisicao salva = repository.salvar(requisicao);
                return new ResultadoAtendimento(salva, null, false, resultado.motivo());
            }
        }

        GuiaTransporte guia = emitirGuia.executar(
                requisicao.getId(),
                requisicao.getHospitalId(),
                requisicao.getBolsasPedidas()
        );
        requisicao.concluirAtendimento();
        Requisicao salva = repository.salvar(requisicao);
        return new ResultadoAtendimento(salva, guia, true, null);
    }
}