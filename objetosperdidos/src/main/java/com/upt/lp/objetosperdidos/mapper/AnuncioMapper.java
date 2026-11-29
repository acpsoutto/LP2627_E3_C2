package com.upt.lp.objetosperdidos.mapper;

import java.time.LocalDate;

import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Response;
import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Tipo;
import com.upt.lp.objetosperdidos.entity.Anuncio;
import com.upt.lp.objetosperdidos.entity.AnuncioEncontrado;
import com.upt.lp.objetosperdidos.entity.AnuncioPerdido;

public class AnuncioMapper {

	/** Converte a entidade (de qualquer subclasse) no DTO de resposta. */
	public static Response toDTO(Anuncio a) {
		String localizacao = null;
		LocalDate dataPerda = null;

		if (a instanceof AnuncioEncontrado e) {
			localizacao = e.getLocalizacao();
		} else if (a instanceof AnuncioPerdido p) {
			dataPerda = p.getDataPerda();
		}

		return new Response(
				a.getIdAnuncio(),
				tipoDe(a),
				a.getTitulo(),
				a.getCategoria(),
				a.getCor(),
				a.getDescricao(),
				localizacao,
				dataPerda,
				a.getDataPublicacao(),
				a.getEstado(),
				a.getUtilizador().getIdUtilizador(),
				a.getUtilizador().getNome());
	}

	/** Devolve o tipo do anúncio consoante a subclasse da entidade. */
	public static Tipo tipoDe(Anuncio a) {
		return a instanceof AnuncioEncontrado ? Tipo.ENCONTRADO : Tipo.PERDIDO;
	}
}