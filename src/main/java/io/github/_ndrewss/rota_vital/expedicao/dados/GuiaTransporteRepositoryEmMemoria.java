package io.github._ndrewss.rota_vital.expedicao.dados;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaTransporte;
import io.github._ndrewss.rota_vital.expedicao.negocio.dominio.GuiaTransporteRepository;

@Repository
public class GuiaTransporteRepositoryEmMemoria implements GuiaTransporteRepository {

    private final Map<String, GuiaTransporte> guias = new ConcurrentHashMap<>();

    @Override
    public GuiaTransporte salvar(GuiaTransporte guia) {
        guias.put(guia.getId(), guia);
        return guia;
    }

    @Override
    public Optional<GuiaTransporte> buscarPorId(String id) {
        return Optional.ofNullable(guias.get(id));
    }

    @Override
    public List<GuiaTransporte> listar() {
        return new ArrayList<>(guias.values());
    }
}