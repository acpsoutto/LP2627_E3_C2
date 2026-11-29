package com.upt.lp.objetosperdidos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarDenunciaDTO (
		
		@NotNull Integer idDenunciante,
		@NotNull Integer idDenunciado,
		@NotNull Integer idChat,
		@NotBlank @Size(max = 255) String motivo
)
{}
