package io.github._ndrewss.rota_vital.requisicao.negocio.dominio;

import java.util.List;
import java.util.Optional;

public interface RequisicaoRepository {

    Requisicao salvar(Requisicao requisicao);

    Optional<Requisicao> buscarPorId(String id);

    List<Requisicao> listar();
}
