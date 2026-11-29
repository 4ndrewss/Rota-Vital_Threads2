package io.github._ndrewss.rota_vital.expedicao.negocio.dominio;

import java.time.LocalDateTime;

public record GuiaTransporte(
		String id,
		String requisicaoId,
		String hospitalId,
		String tipoSanguineo,
		int quantidade,
		LocalDateTime emitidaEm) {
}