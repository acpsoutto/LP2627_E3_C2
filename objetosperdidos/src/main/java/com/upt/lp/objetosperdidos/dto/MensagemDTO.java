package com.upt.lp.objetosperdidos.dto;

import java.time.LocalDateTime;

/**
 * @param id:  Id da mensagem
 * @param ChatId: Id do chat associado
 * @param emissorId: Id do emissor da mensagem
 * @param hora: ano, mês, dia, hora e minuto que a menssagem foi enviada
 * ^@para texto: texto da menssagem
 */
public record MensagemDTO(
		Integer id,
		Integer chatId,
		Integer emissorId,
		LocalDateTime hora,
		String texto
	) {}
