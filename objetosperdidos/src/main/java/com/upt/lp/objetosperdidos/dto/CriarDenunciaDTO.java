package com.upt.lp.objetosperdidos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Objeto de transferencia de dados (DTO) utilizado para submeter uma nova denuncia num chat.
 * 
 * @param idDenunciante identificador do utilizador que submete a denuncia (obrigatório)
 * @param idChat identificador do chat onde ocorre a denuncia (obrigatório)
 * @param motivo descricao ou motivo da denuncia, não vazio e com no máximo 255 caracteres
 */
public record CriarDenunciaDTO (
		@NotNull Integer idDenunciante,
		@NotNull Integer idChat,
		@NotBlank @Size(max = 255) String motivo
){}
