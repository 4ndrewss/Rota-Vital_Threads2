package io.github._ndrewss.rota_vital.requisicoes.dados;

import io.github._ndrewss.rota_vital.model.Requisicao;

public class RequisicaoMapper {

	public static RequisicaoJpa paraJpa(Requisicao requisicao) {
		RequisicaoJpa jpa = new RequisicaoJpa();
		jpa.setId(requisicao.getId());
		jpa.setHospitalId(requisicao.getHospitalId());
		jpa.setTempoAtendimento(requisicao.getTempoAtendimento());
		jpa.setDataHora(requisicao.getDataHora());
		jpa.setTipoSanguineo(requisicao.getTipoSanguineo());
		jpa.setQuantidade(requisicao.getQuantidade());
		jpa.setStatus(requisicao.getStatus());
		return jpa;
	}

	public static Requisicao paraDominio(RequisicaoJpa jpa) {
		Requisicao requisicao = new Requisicao();
		requisicao.setId(jpa.getId());
		requisicao.setHospitalId(jpa.getHospitalId());
		requisicao.setTempoAtendimento(jpa.getTempoAtendimento());
		requisicao.setDataHora(jpa.getDataHora());
		requisicao.setTipoSanguineo(jpa.getTipoSanguineo());
		requisicao.setQuantidade(jpa.getQuantidade());
		requisicao.setStatus(jpa.getStatus());
		return requisicao;
	}
}