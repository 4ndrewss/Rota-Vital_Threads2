package io.github._ndrewss.rota_vital.requisicoes.negocio.aplicacao;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import io.github._ndrewss.rota_vital.model.Requisicao;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.RequisicaoRepository;

class RepositorioFalso implements RequisicaoRepository {

	private final Map<String, Requisicao> dados = new HashMap<>();

	@Override
	public Requisicao salvar(Requisicao requisicao) {
		dados.put(requisicao.getId(), requisicao);
		return requisicao;
	}

	@Override
	public Optional<Requisicao> buscarPorId(String id) {
		return Optional.ofNullable(dados.get(id));
	}
}