package com.upt.lp.objetosperdidos.mapper;

import java.time.LocalDate;

import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Response;
import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Tipo;
import com.upt.lp.objetosperdidos.entity.Anuncio;
import com.upt.lp.objetosperdidos.entity.AnuncioEncontrado;
import com.upt.lp.objetosperdidos.entity.AnuncioPerdido;

/**
 * Classe utilitária que converte entidades {@link Anuncio} em DTOs.
 * <p>
 * Todos os métodos são estáticos. Trata a herança das entidades
 * ({@link AnuncioEncontrado} e {@link AnuncioPerdido}), preenchendo apenas
 * os campos específicos de cada subclasse.
 * </p>
 */
public class AnuncioMapper {

	/**
	 * Converte a entidade (de qualquer subclasse) no DTO de resposta.
	 * A {@code localizacao} só é preenchida em anúncios encontrados e a
	 * {@code dataPerda} só em anúncios perdidos; o outro campo fica a null.
	 *
	 * @param a anúncio a converter (não pode ser null)
	 * @return DTO {@link Response} com os dados do anúncio e do seu publicador
	 */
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

	/**
	 * Devolve o tipo do anúncio consoante a subclasse da entidade.
	 *
	 * @param a anúncio a analisar
	 * @return {@link Tipo#ENCONTRADO} se for {@link AnuncioEncontrado},
	 *         caso contrário {@link Tipo#PERDIDO}
	 */
	public static Tipo tipoDe(Anuncio a) {
		return a instanceof AnuncioEncontrado ? Tipo.ENCONTRADO : Tipo.PERDIDO;
	}
}
