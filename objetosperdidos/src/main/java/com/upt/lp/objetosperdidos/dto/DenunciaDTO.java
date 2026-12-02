package com.upt.lp.objetosperdidos.dto;

import java.time.LocalDateTime;

import com.upt.lp.objetosperdidos.entity.Estado;
import com.upt.lp.objetosperdidos.entity.Denuncia;

/**
 * Objeto de transferencia de dados (DTO) que representa uma denuncia exposta pela API.
 * @param idDenuncia identificador unico da denuncia
 * @param idDenunciante identificador do utilizador que submeteu a denuncia
 * @param nomeDenunciante nome do utilizador que submeteu a denuncia
 * @param idDenunciado identificador do utilizador visado pela denuncia
 * @param nomeDenunciado nome do utilizador visado pela denuncia
 * @param idChat identificador do chat que ocorreu a interacao denunciada
 * @param motivo justificacao ou motivo indicado para a denuncia
 * @param estado estado atual da denuncia (por exemplo, {@code PENDENTE}, {@code ACEITE} ou {@code DESCARTADO})
 * @param dataHora data e hora em que a denuncia foi registada
 */
public record DenunciaDTO(
		int idDenuncia,
		int idDenunciante,
		String nomeDenunciante,
		int idDenunciado,
		String nomeDenunciado,
		int idChat,
		String motivo,
		Estado estado,
		LocalDateTime dataHora
		
){
	/**
	 * Converte uma entidade {@link Denuncia} na respetiva representacao {@link DenunciaDTO}.
	 * 
	 * @param d entidade de denuncia a converter
	 * @return instancia de {@link DenunciaDTO} preenchida com os dados da entidade
	 */
	public static DenunciaDTO fromEntity(Denuncia d) {
		return new DenunciaDTO(
				d.getIdDenuncia(),
				d.getDenunciante() != null ? d.getDenunciante().getIdUtilizador() : 0,
				d.getDenunciante() != null ? d.getDenunciante().getNome() : null,
				d.getDenunciado() != null ? d.getDenunciado().getIdUtilizador() : 0,
				d.getDenunciado() != null ? d.getDenunciado().getNome() : null,
				d.getChat() != null ? d.getChat().getIdChat() : 0,
				d.getMotivo(),
				d.getEstado(),
				d.getDataHora()
				);
	}
}
