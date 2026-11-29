package com.upt.lp.objetosperdidos.controller;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.upt.lp.objetosperdidos.dto.EstatisticaDTO;
import com.upt.lp.objetosperdidos.service.EstatisticaService;

@RestController
@RequestMapping("/api/estatisticas")
@Tag(name = "Estatísticas", description = "Indicadores estatísticos para o gestor")
public class EstatisticaController {
	private final EstatisticaService estatisticaService;

	public EstatisticaController(EstatisticaService estatisticaService) {
		this.estatisticaService = estatisticaService;
	}
	
	@GetMapping
	public EstatisticaDTO obterEstatisticas(
			@Parameter(description = "ID do gestor") @RequestParam int gestorId,
			@Parameter(description = "Data início (AAAA-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@Parameter(description = "Data fim (AAAA-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
		return estatisticaService.obterEstatisticas(gestorId, inicio, fim);
	}
}
