package com.upt.lp.objetosperdidos.mapper;

import com.upt.lp.objetosperdidos.dto.CriarDenunciaDTO;
import com.upt.lp.objetosperdidos.dto.DenunciaDTO;
import com.upt.lp.objetosperdidos.entity.Chat;
import com.upt.lp.objetosperdidos.entity.Denuncia;
import com.upt.lp.objetosperdidos.entity.Utilizador;


public class DenunciaMapper {
	
	public static DenunciaDTO toDTO(Denuncia d) {
		if(d == null) {
			return null;
		}
		return DenunciaDTO.fromEntity(d);
	}
	
	public static Denuncia toEntity(CriarDenunciaDTO dto, Utilizador denunciante, Utilizador denunciado, Chat chat) {
		if(dto == null) {
			return null;
		}
		return new Denuncia(denunciante, denunciado, chat, dto.motivo().trim());
	}
}
