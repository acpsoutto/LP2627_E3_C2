package com.upt.lp.objetosperdidos.mapper;

import com.upt.lp.objetosperdidos.dto.ChatDTO;
import com.upt.lp.objetosperdidos.entity.Chat;
import com.upt.lp.objetosperdidos.entity.Utilizador;


/**
 * Classe utilitária responsável por converter entidades {@link Chat} em {@link ChatDTO}.
 */
public class ChatMapper {
	
	
	/**
	 * Converte uma entidade {@link Chat} num {@link ChatDTO}, mapeando os participantes
	 * apenas para a lista dos seus identificadores.
	 *
	 * @param c entidade chat a converter
	 * @return DTO correspondente ao chat
	 */
	public static ChatDTO toDTO(Chat c) {
		return new ChatDTO(
				c.getIdChat(),
				c.getAnuncio().getIdAnuncio(),
				c.getDataCriacao(),
				c.getUtilizador().stream().map(Utilizador::getIdUtilizador).toList()
				);
	}

}
