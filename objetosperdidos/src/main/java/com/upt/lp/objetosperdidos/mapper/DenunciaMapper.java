package com.upt.lp.objetosperdidos.mapper;

import com.upt.lp.objetosperdidos.dto.CriarDenunciaDTO;
import com.upt.lp.objetosperdidos.dto.DenunciaDTO;
import com.upt.lp.objetosperdidos.entity.Chat;
import com.upt.lp.objetosperdidos.entity.Denuncia;
import com.upt.lp.objetosperdidos.entity.Utilizador;

/**
 * Classe utilitária responsável pela conversao entre entidades {@link Denuncia}
 * e os respetivos objeteos de transferencia de dados ({@link DenunciaDTO} e {@link CriarDenunciaDTO})
 */
public class DenunciaMapper {
	
	/**
	 * Converte uma entidade {@link Denuncia} no respetivo {@link DenunciaDTO}
	 * @param d entidade de denuncia a converter
	 * @return instancia de {@link DenunciaDTO}, ou {@code null} se {@code d} for {@code null}
	 */
	public static DenunciaDTO toDTO(Denuncia d) {
		if(d == null) {
			return null;
		}
		return DenunciaDTO.fromEntity(d);
	}
	
	/**
	 * Constroi uma nova entidade {@link Denuncia} a partir de um {@link CriarDenunciaDTO}
	 * e das entidades associadas já encarregadas.
	 * 
	 * @param dto dados de criacao da denuncia
	 * @param denunciante entidade {@link Utilizador} que submete a denuncia
	 * @param denunciado entidade {@link Utilizador} alvo da denuncia
	 * @param chat entidade {@link Chat} onde a denuncia tem origem
	 * @return nova instancia de {@link Denuncia} com o motivo sem espaços
	 * nas extremidades, ou {@code null} se {@code dto} for {@code null}
	 */
	public static Denuncia toEntity(CriarDenunciaDTO dto, Utilizador denunciante, Utilizador denunciado, Chat chat) {
		if(dto == null) {
			return null;
		}
		return new Denuncia(denunciante, denunciado, chat, dto.motivo().trim());
	}
}
