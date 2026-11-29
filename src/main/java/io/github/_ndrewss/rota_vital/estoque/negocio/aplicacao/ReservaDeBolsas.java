package io.github._ndrewss.rota_vital.estoque.negocio.aplicacao;

import java.util.UUID;

/**
 * Interface pública do Estoque: a única porta que os outros contextos usam para reservar bolsas.
 * Ninguém fora do Estoque mexe nas tabelas ou nas classes de domínio da bolsa.
 */
public interface ReservaDeBolsas {

    /** Tenta reservar a bolsa para a requisição; nunca lança exceção de negócio, só recusa com motivo. */
    ResultadoReserva reservar(UUID bolsaId, String requisicaoId);
}