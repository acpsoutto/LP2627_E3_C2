package com.upt.lp.objetosperdidos.mapper;

import com.upt.lp.objetosperdidos.dto.ChatDTO;
import com.upt.lp.objetosperdidos.entity.Chat;
import com.upt.lp.objetosperdidos.entity.Utilizador;

public class ChatMapper {
	
	public static ChatDTO toDTO(Chat c) {
		return new ChatDTO(
				c.getIdChat(),
				c.getAnuncio().getIdAnuncio(),
				c.getDataCriacao(),
				c.getUtilizador().stream().map(Utilizador::getIdUtilizador).toList()
				);
	}

}
