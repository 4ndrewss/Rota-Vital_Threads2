package io.github._ndrewss.rota_vital.requisicoes.negocio.dominio;

import java.util.Optional;

import io.github._ndrewss.rota_vital.model.Requisicao;

public interface RequisicaoRepository {

	Requisicao salvar(Requisicao requisicao);

	Optional<Requisicao> buscarPorId(String id);
}