package com.upt.lp.objetosperdidos.dto;

import java.time.LocalDate;
import java.util.List;

public record ChatDTO (
	Integer id,
	Integer anuncioId,
	LocalDate dataCriacao,
	List<Integer> utilizadorIds
	) 
{}
