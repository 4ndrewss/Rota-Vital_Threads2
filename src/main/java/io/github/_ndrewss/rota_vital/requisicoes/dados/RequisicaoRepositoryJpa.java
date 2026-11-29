package io.github._ndrewss.rota_vital.requisicoes.dados;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import io.github._ndrewss.rota_vital.model.Requisicao;
import io.github._ndrewss.rota_vital.requisicoes.negocio.dominio.RequisicaoRepository;

@Repository
public class RequisicaoRepositoryJpa implements RequisicaoRepository {

	private final RequisicaoJpaRepository jpaRepository;

	public RequisicaoRepositoryJpa(RequisicaoJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public Requisicao salvar(Requisicao requisicao) {
		RequisicaoJpa salvo = jpaRepository.save(RequisicaoMapper.paraJpa(requisicao));
		return RequisicaoMapper.paraDominio(salvo);
	}

	@Override
	public Optional<Requisicao> buscarPorId(String id) {
		return jpaRepository.findById(id).map(RequisicaoMapper::paraDominio);
	}
}