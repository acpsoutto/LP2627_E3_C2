package com.upt.lp.objetosperdidos.dto;

import java.time.LocalDate;

import com.upt.lp.objetosperdidos.entity.Categoria;
import com.upt.lp.objetosperdidos.entity.Estado;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface AnuncioDTO {

	/** Discriminador: indica de que tipo de anúncio se trata. */
	enum Tipo {
		ENCONTRADO, PERDIDO
	}

	/**
	 * Corpo do POST/PUT. Campos específicos de cada tipo:
	 * ENCONTRADO exige "localizacao"; PERDIDO exige "dataPerda".
	 * Essa validação condicional é feita no service.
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

	/** Resposta: os campos que não se aplicam ao tipo vão a null. */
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
