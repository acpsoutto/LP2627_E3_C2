package com.upt.lp.objetosperdidos.mapper;

import com.upt.lp.objetosperdidos.dto.MensagemDTO;
import com.upt.lp.objetosperdidos.entity.Mensagem;

/**
* Classe utilitária responsável por converter entidades {@link Mensagem} em {@link MensagemDTO}.
*/
public class MensagemMapper {

	/**
	 * Converte uma entidade {@link Mensagem} num {@link MensagemDTO}.
	 *
	 * @param m: entidade mensagem a converter
	 * @return MensagemDTO: correspondente à mensagem
	 */
	public static MensagemDTO toDTO(Mensagem m) {
		return new MensagemDTO(m.getIdMensagem(), m.getChat().getIdChat(),
		m.getEmissor().getIdUtilizador(), m.getHora(), m.getTexto()
		);
	}
}
