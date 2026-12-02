package com.upt.lp.objetosperdidos.dto;

import java.time.LocalDate;

import com.upt.lp.objetosperdidos.entity.Categoria;
import com.upt.lp.objetosperdidos.entity.Estado;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Agrupa os DTOs (Data Transfer Objects) usados na API para anúncios.
 * <p>
 * Contém o enum {@link Tipo} e os records {@link Request} (entrada) e
 * {@link Response} (saída), evitando expor diretamente as entidades JPA.
 * </p>
 */
public interface AnuncioDTO {

	/** Discriminador: indica de que tipo de anúncio se trata. */
	enum Tipo {
		/** Objeto que alguém encontrou e quer devolver ao dono. */
		ENCONTRADO,
		/** Objeto que o dono perdeu e quer recuperar. */
		PERDIDO
	}

	/**
	 * Corpo do POST/PUT. Campos específicos de cada tipo:
	 * ENCONTRADO exige "localizacao"; PERDIDO exige "dataPerda".
	 * Essa validação condicional é feita no service.
	 *
	 * @param utilizadorId identificador do utilizador que publica o anúncio
	 * @param tipo         tipo do anúncio (ENCONTRADO ou PERDIDO)
	 * @param titulo       título do anúncio (obrigatório, máx. 100 caracteres)
	 * @param categoria    categoria do objeto
	 * @param cor          cor do objeto (obrigatória, máx. 30 caracteres)
	 * @param descricao    descrição do objeto (obrigatória, máx. 500 caracteres)
	 * @param localizacao  local onde foi encontrado (obrigatório só em ENCONTRADO, máx. 100)
	 * @param dataPerda    data em que foi perdido (obrigatória só em PERDIDO, não futura)
	 */
	record Request(
			@NotNull Integer utilizadorId,
			@NotNull Tipo tipo,
			@NotBlank @Size(max = 100) String titulo,
			@NotNull Categoria categoria,
			@NotBlank @Size(max = 30) String cor,
			@NotBlank @Size(max = 500) String descricao,
			@Size(max = 100) String localizacao,
			LocalDate dataPerda) {
	}

	/**
	 * Resposta: os campos que não se aplicam ao tipo vão a null.
	 *
	 * @param id             identificador do anúncio
	 * @param tipo           tipo do anúncio
	 * @param titulo         título do anúncio
	 * @param categoria      categoria do objeto
	 * @param cor            cor do objeto
	 * @param descricao      descrição do objeto
	 * @param localizacao    local onde foi encontrado (null se PERDIDO)
	 * @param dataPerda      data da perda (null se ENCONTRADO)
	 * @param dataPublicacao data em que o anúncio foi publicado
	 * @param estado         estado atual do anúncio
	 * @param publicadorId   identificador do utilizador que publicou
	 * @param publicadorNome nome do utilizador que publicou
	 */
	record Response(
			int id,
			Tipo tipo,
			String titulo,
			Categoria categoria,
			String cor,
			String descricao,
			String localizacao,
			LocalDate dataPerda,
			LocalDate dataPublicacao,
			Estado estado,
			int publicadorId,
			String publicadorNome) {
	}
}
