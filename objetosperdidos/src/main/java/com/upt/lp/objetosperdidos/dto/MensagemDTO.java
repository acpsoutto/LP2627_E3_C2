package com.upt.lp.objetosperdidos.dto;

import java.time.LocalDateTime;

public record MensagemDTO(
		Integer id,
		Integer chatId,
		Integer emissorId,
		LocalDateTime hora,
		String texto
	) {}
