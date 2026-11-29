package com.upt.lp.objetosperdidos.mapper;

import com.upt.lp.objetosperdidos.dto.MensagemDTO;
import com.upt.lp.objetosperdidos.entity.Mensagem;

public class MensagemMapper {

	public static MensagemDTO toDTO(Mensagem m) {
		return new MensagemDTO(m.getIdMensagem(), m.getChat().getIdChat(),
		m.getEmissor().getIdUtilizador(), m.getHora(), m.getTexto()
		);
	}
}
