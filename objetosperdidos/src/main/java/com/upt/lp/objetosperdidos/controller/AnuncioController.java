package com.upt.lp.objetosperdidos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Request;
import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Response;
import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Tipo;
import com.upt.lp.objetosperdidos.entity.Categoria;
import com.upt.lp.objetosperdidos.service.AnuncioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/anuncios")
@Tag(name = "Anúncios", description = "Gestão de anúncios de objetos encontrados e perdidos")
public class AnuncioController {

	private final AnuncioService service;

	public AnuncioController(AnuncioService service) {
		this.service = service;
	}

	@Operation(summary = "Listar e filtrar anúncios pendentes (US05, US06, US09)",
	        description = "Devolve anúncios PENDENTE ordenados do mais recente para o mais antigo. Filtros opcionais: tipo, categoria, cor e título (mín. 3 letras).")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "Lista de anúncios",
	            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Response.class)))),
	        @ApiResponse(responseCode = "400", description = "Título com menos de 3 letras",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
	    })
	@GetMapping
	public List<Response> listar(
			 @Parameter(description = "ENCONTRADO ou PERDIDO") @RequestParam(required = false) Tipo tipo,
	            @Parameter(description = "Categoria do objeto") @RequestParam(required = false) Categoria categoria,
	            @Parameter(description = "Texto da cor") @RequestParam(required = false) String cor,
	            @Parameter(description = "Texto do título (mín. 3 letras)") @RequestParam(required = false) String titulo) {
		return service.listar(tipo, categoria, cor, titulo);
	}
	@Operation(summary = "Obter anúncio por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Anúncio encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Response.class))),
        @ApiResponse(responseCode = "404", description = "Anúncio não existe ou foi apagado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
	@GetMapping("/{id}")
	public Response obter(@PathVariable int id) {
		return service.obter(id);
	}

	@Operation(summary = "Listar anúncios de um utilizador")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de anúncios do utilizador",
            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Response.class)))),
        @ApiResponse(responseCode = "404", description = "Utilizador não encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    @GetMapping("/utilizador/{utilizadorId}")
    public List<Response> listarPorUtilizador(@PathVariable int utilizadorId) {
        return service.listarPorUtilizador(utilizadorId);
    }
	
	@Operation(summary = "Criar anúncio perdido ou encontrado",
	        description = "utilizadorId deve identificar um utilizador existente e ativo. ENCONTRADO exige localizacao; PERDIDO exige dataPerda (não futura).")
	    @ApiResponses({
	        @ApiResponse(responseCode = "201", description = "Anúncio criado com sucesso",
	            headers = @Header(name = "Location", description = "URI do anúncio criado", schema = @Schema(type = "string")),
	            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Response.class))),
	        @ApiResponse(responseCode = "400", description = "Campos obrigatórios em falta ou inválidos",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
	        @ApiResponse(responseCode = "403", description = "Utilizador banido",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
	        @ApiResponse(responseCode = "404", description = "Utilizador não encontrado",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
	    })
	@PostMapping
	public ResponseEntity<Response> criar(@Valid @RequestBody Request r) {
		Response criado = service.criar(r);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(criado.id()).toUri();
		return ResponseEntity.created(location).body(criado);
	}

	 @Operation(summary = "Atualizar um anúncio existente")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "Anúncio atualizado",
	            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Response.class))),
	        @ApiResponse(responseCode = "400", description = "Dados inválidos ou tentativa de alterar o tipo",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
	        @ApiResponse(responseCode = "403", description = "Utilizador banido ou não é o publicador",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
	        @ApiResponse(responseCode = "404", description = "Anúncio ou utilizador não encontrado",
	            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
	    })
	@PutMapping("/{id}")
	public Response atualizar(@PathVariable int id, @Valid @RequestBody Request r) {
		return service.atualizar(id, r);
	}

	 @Operation(summary = "Eliminar logicamente um anúncio (US12)",
		        description = "Apenas o dono ativo pode eliminar. Altera o estado para APAGADO_PENDENTE ou APAGADO_RESOLVIDO.")
		    @ApiResponses({
		        @ApiResponse(responseCode = "204", description = "Anúncio apagado"),
		        @ApiResponse(responseCode = "403", description = "Utilizador banido ou não é o publicador",
		            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
		        @ApiResponse(responseCode = "404", description = "Anúncio ou utilizador não encontrado",
		            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
		    })
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void apagar(@PathVariable int id, @Parameter(description = "ID do utilizador publicador") @RequestParam int utilizadorId) {
		service.apagar(id, utilizadorId);
	}
}
