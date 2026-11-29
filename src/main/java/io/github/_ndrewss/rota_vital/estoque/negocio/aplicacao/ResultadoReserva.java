package io.github._ndrewss.rota_vital.estoque.negocio.aplicacao;

/**
 * Resposta pública do Estoque a um pedido de reserva: aceita, ou recusada com o motivo.
 * Quem pede não precisa conhecer as exceções internas do Estoque.
 */
public record ResultadoReserva(boolean reservada, String motivo) {

    public static ResultadoReserva aceita() {
        return new ResultadoReserva(true, null);
    }

    public static ResultadoReserva recusada(String motivo) {
        return new ResultadoReserva(false, motivo);
    }
}