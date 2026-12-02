package com.upt.lp.objetosperdidos.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO de resposta que representa um {@link com.upt.lp.objetosperdidos.entity.Chat} na API REST.
 * Evita expor diretamente as entidades JPA e coleções bidirecionais.
 *
 * @param id            identificador único do chat
 * @param anuncioId     identificador do anúncio associado
 * @param dataCriacao   data de criação do chat
 * @param utilizadorIds lista dos IDs dos utilizadores participantes no chat
 */

public record ChatDTO (
	Integer id,
	Integer anuncioId,
	LocalDate dataCriacao,
	List<Integer> utilizadorIds
	) 
{}
