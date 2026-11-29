package io.github._ndrewss.rota_vital.expedicao.negocio.dominio;

import java.util.List;
import java.util.Optional;

public interface GuiaTransporteRepository {

    GuiaTransporte salvar(GuiaTransporte guia);

    Optional<GuiaTransporte> buscarPorId(String id);

    List<GuiaTransporte> listar();
}