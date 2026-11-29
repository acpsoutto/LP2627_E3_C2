package com.upt.lp.objetosperdidos.controller;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
	
	@Operation(summary = "Visualizar indicadores estatísticos (US13)",
	        description = "Restrito a GESTOR. Se inicio e fim forem omitidos, devolve os últimos 30 dias até hoje.")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "Operação bem sucedida.",
	            content = @Content(mediaType = "application/json", schema = @Schema(implementation = EstatisticaDTO.class))),
	        @ApiResponse(responseCode = "400", description = "Data de início posterior à data de fim",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
	        @ApiResponse(responseCode = "403", description = "Acesso restrito a gestores",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
	        @ApiResponse(responseCode = "404", description = "Gestor não encontrado",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
	    })
	@GetMapping
	public EstatisticaDTO obterEstatisticas(
			@Parameter(description = "ID do gestor") @RequestParam int gestorId,
			@Parameter(description = "Data início (AAAA-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@Parameter(description = "Data fim (AAAA-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
		return estatisticaService.obterEstatisticas(gestorId, inicio, fim);
	}
}
