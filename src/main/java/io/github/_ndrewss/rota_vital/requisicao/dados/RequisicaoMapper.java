package io.github._ndrewss.rota_vital.requisicao.dados;

import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.Requisicao;

final class RequisicaoMapper {

    private RequisicaoMapper() {
    }

    static RequisicaoJpa paraJpa(Requisicao requisicao) {
        return new RequisicaoJpa(
                requisicao.getId(),
                requisicao.getHospitalId(),
                requisicao.getTempoAtendimento(),
                requisicao.getDataHora(),
                requisicao.getStatus(),
                requisicao.getBolsasPedidas()
        );
    }

    static Requisicao paraDominio(RequisicaoJpa jpa) {
        return new Requisicao(
                jpa.getId(),
                jpa.getHospitalId(),
                jpa.getTempoAtendimento(),
                jpa.getDataHora(),
                jpa.getStatus(),
                jpa.getBolsasPedidas()
        );
    }
}