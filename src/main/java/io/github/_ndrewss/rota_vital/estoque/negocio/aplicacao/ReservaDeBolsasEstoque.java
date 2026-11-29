package io.github._ndrewss.rota_vital.estoque.negocio.aplicacao;

import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github._ndrewss.rota_vital.estoque.negocio.dominio.BolsaJaReservada;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.BolsaNaoEncontrada;
import io.github._ndrewss.rota_vital.estoque.negocio.dominio.BolsaVencida;

/** Adaptador: usa o caso de uso ReservarBolsa e traduz as exceções do Estoque em recusas com motivo. */
@Service
public class ReservaDeBolsasEstoque implements ReservaDeBolsas {

    private final ReservarBolsa reservarBolsa;

    public ReservaDeBolsasEstoque(ReservarBolsa reservarBolsa) {
        this.reservarBolsa = reservarBolsa;
    }

    @Override
    public ResultadoReserva reservar(UUID bolsaId, String requisicaoId) {
        try {
            reservarBolsa.executar(bolsaId, requisicaoId);
            return ResultadoReserva.aceita();
        } catch (BolsaVencida e) {
            return ResultadoReserva.recusada("Bolsa vencida");
        } catch (BolsaJaReservada e) {
            return ResultadoReserva.recusada("Bolsa já reservada");
        } catch (BolsaNaoEncontrada e) {
            return ResultadoReserva.recusada("Bolsa não encontrada");
        }
    }
}