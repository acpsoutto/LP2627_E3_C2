package com.upt.lp.objetosperdidos.controller;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.upt.lp.objetosperdidos.dto.MensagemDTO;
import com.upt.lp.objetosperdidos.entity.Mensagem;
import com.upt.lp.objetosperdidos.mapper.MensagemMapper;
import com.upt.lp.objetosperdidos.service.MensagemService; 
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List; 

import io.swagger.v3.oas.annotations.media.Content; 
import io.swagger.v3.oas.annotations.media.Schema; 
import io.swagger.v3.oas.annotations.responses.ApiResponse; 
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header; 
 
@RestController 
@RequestMapping("/api/mensagens") 
@Tag(name = "Mensagens", description = "Mensagens trocadas dentro de um chat")
public class MensagemController { 
 
    private final MensagemService mensagemService; 
 
    public MensagemController(MensagemService mensagemService) { 
        this.mensagemService = mensagemService; 
    } 
 
    @Operation(summary = "Listar as mensagens de um chat",
    		description = "Ordenadas da mais antiga para a mais recente. Só os participantes do chat podem ver as mensagens.")
    	@ApiResponses({
    		@ApiResponse(responseCode = "200", description = "Lista de mensagens"),
    		@ApiResponse(responseCode = "403", description = "O utilizador não pertence ao chat"),
    		@ApiResponse(responseCode = "404", description = "O chat ou o utilizador não existe")
    	})
    @GetMapping
	public List<MensagemDTO> getAll(@PathVariable Integer chatId,
			@Parameter(description = "ID do utilizador que consulta") @RequestParam int utilizadorId) {
		return mensagemService.getMensagens(chatId, utilizadorId).stream().map(MensagemMapper::toDTO).toList();
	} 
 
    @Operation(summary = "Enviar uma mensagem",
    		description = "Usa o id do emissor e texto. Se o dono do anúncio enviar este anuncio ficou resovido, o anuncio passa a resolvido.")
    	@ApiResponses({
    		@ApiResponse(responseCode = "201", description = "Mensagem enviada",
    			headers = @Header(name = "Location", description = "URI da lista de mensagens do chat", schema = @Schema(type = "string")),
    			content = @Content(mediaType = "application/json", schema = @Schema(implementation = MensagemDTO.class))),
    		@ApiResponse(responseCode = "400", description = "Texto vazio ou com mais de 500 caracteres"),
    		@ApiResponse(responseCode = "403", description = "O emissor não pertence ao chat ou está banido"),
    		@ApiResponse(responseCode = "404", description = "O chat ou o emissor não existe")
    	})
    	@PostMapping
    	public ResponseEntity<MensagemDTO> create(@PathVariable Integer chatId, @RequestBody MensagemDTO dto) {
    		if (dto.emissorId() == null) {
    			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O emissorId é obrigatório");
    		}
    		Mensagem created = mensagemService.enviarMensagem(chatId, dto.emissorId(), dto.texto());
    		URI location = URI.create("/api/chats/" + chatId + "/mensagens");
    		return ResponseEntity.created(location).body(MensagemMapper.toDTO(created));
    	}
    }
