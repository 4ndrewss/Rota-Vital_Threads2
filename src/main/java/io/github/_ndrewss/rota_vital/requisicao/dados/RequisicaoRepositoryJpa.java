package io.github._ndrewss.rota_vital.requisicao.dados;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.Requisicao;
import io.github._ndrewss.rota_vital.requisicao.negocio.dominio.RequisicaoRepository;

@Repository
public class RequisicaoRepositoryJpa implements RequisicaoRepository {

    private final RequisicaoJpaSpringRepository jpa;

    RequisicaoRepositoryJpa(RequisicaoJpaSpringRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Requisicao salvar(Requisicao requisicao) {
        return RequisicaoMapper.paraDominio(jpa.save(RequisicaoMapper.paraJpa(requisicao)));
    }

    @Override
    public Optional<Requisicao> buscarPorId(String id) {
        return jpa.findById(id).map(RequisicaoMapper::paraDominio);
    }

    @Override
    public List<Requisicao> listar() {
        return jpa.findAll().stream().map(RequisicaoMapper::paraDominio).toList();
    }
}
