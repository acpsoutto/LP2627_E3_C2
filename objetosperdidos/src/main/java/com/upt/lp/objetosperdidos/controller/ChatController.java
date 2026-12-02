package com.upt.lp.objetosperdidos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.objetosperdidos.dto.ChatDTO;
import com.upt.lp.objetosperdidos.dto.MensagemDTO;
import com.upt.lp.objetosperdidos.entity.Chat;
import com.upt.lp.objetosperdidos.entity.Mensagem;
import com.upt.lp.objetosperdidos.mapper.ChatMapper;
import com.upt.lp.objetosperdidos.mapper.MensagemMapper;
import com.upt.lp.objetosperdidos.service.ChatService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;


/**
 * Controller responsável pelos endpoints de reivindicação de anúncios,
 * consulta de chats e troca de mensagens ({@code /api/chats}).
 */

@RestController
@RequestMapping("/api/chats")
@Tag(name = "Chats e Mensagens", description = "Reivindicação de anúncios, conversas e troca de mensagens")
public class ChatController {
	
	private final ChatService chatService;

	/**
	 * Construtor com injeção de dependências.
	 *
	 * @param chatService service de chat
	 */
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }
    
    /**
     * Reivindica um anúncio pendente criando um novo chat com mensagem inicial automática.
     *
     * @param anuncioId     id do anúncio a reivindicar
     * @param interessadoId id do utilizador interessado
     * @return resposta HTTP {@code 201 Created} com o cabeçalho {@code Location} e o {@link ChatDTO} criado
     */
    @Operation(summary = "Reivindicar um anúncio e criar chat",
            description = "Cria o chat entre dono e interessado e envia automaticamente a primeira mensagem.")
        @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Chat criado com sucesso",
                headers = @Header(name = "Location", description = "URI do chat criado", schema = @Schema(type = "string")),
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ChatDTO.class))),
            @ApiResponse(responseCode = "400", description = "O interessado é o dono do anúncio",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Utilizador banido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Anúncio ou utilizador não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "409", description = "Anúncio não pendente ou chat já existente",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
        })
    @PostMapping("/anuncio/{anuncioId}/interessado/{interessadoId}")
	public ResponseEntity<ChatDTO> create(@PathVariable Integer anuncioId, @PathVariable Integer interessadoId) {
		Chat created = chatService.criarChat(anuncioId, interessadoId);
		URI location = URI.create("/api/chats/" + created.getIdChat());
		return ResponseEntity.created(location).body(ChatMapper.toDTO(created));
	}

    /**
	 * Obtém os dados de um chat específico pelo seu identificador.
	 *
	 * @param id do chat
	 * @return DTO do chat encontrado
	 */
    @Operation(summary = "Obter chat por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Chat encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ChatDTO.class))),
        @ApiResponse(responseCode = "404", description = "Chat não encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
	@GetMapping("/{id}")
	public ChatDTO getById(@PathVariable Integer id) {
		return ChatMapper.toDTO(chatService.getChat(id));
	}
    
    
    
    /**
     * Lista os chats ativos de um utilizador (anúncios pendentes e sem participantes banidos).
     *
     * @param utilizadorId id do utilizador
     * @return lista de DTOs dos chats ativos do utilizador
     */
    @Operation(summary = "Visualizar os meus chats ativos",
            description = "Devolve chats de anúncios PENDENTE sem participantes banidos.")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de chats ativos",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ChatDTO.class)))),
            @ApiResponse(responseCode = "403", description = "Utilizador banido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Utilizador não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
        })
	@GetMapping("/utilizador/{utilizadorId}")
	public List<ChatDTO> getByUtilizador(@PathVariable Integer utilizadorId) {
		return chatService.getChatsDoUtilizador(utilizadorId).stream()
			.map(ChatMapper::toDTO)
			.toList();
	}

    /**
	 * Lista todas as mensagens de um chat ordenadas cronologicamente.
	 * Permite acesso aos participantes ou a um gestor autorizado no âmbito de denúncias.
	 *
	 * @param chatId       id do chat
	 * @param utilizadorId id do participante ou gestor autorizado
	 * @return lista ordenada de DTOs das mensagens do chat
	 */
    @Operation(summary = "Visualizar mensagens de um chat",
            description = "Acessível aos participantes do chat ou ao GESTOR quando o denunciado acumule 3 ou mais denúncias.")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de mensagens ordenadas por hora",
                content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = MensagemDTO.class)))),
            @ApiResponse(responseCode = "403", description = "Sem permissão para aceder a este chat",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Chat ou utilizador não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
        })
	@GetMapping("/{chatId}/mensagens")
	public List<MensagemDTO> getMensagens(@PathVariable Integer chatId,
			@Parameter(description = "ID do participante ou do gestor autorizado") @RequestParam Integer utilizadorId) {
		return chatService.getMensagens(chatId, utilizadorId).stream()
			.map(MensagemMapper::toDTO)
			.toList();
	}
    
    
    
    /**
     * Envia uma nova mensagem num chat, devolvendo {@code 201 Created} com o cabeçalho {@code Location}.
     *
     * @param chatId id do chat
     * @param dto    DTO contendo o {@code emissorId} e o {@code texto} da mensagem
     * @return resposta HTTP {@code 201} contendo o DTO da mensagem enviada
     * @throws ResponseStatusException {@code 400 BAD_REQUEST} se {@code emissorId} for nulo
     */
    @Operation(summary = "Enviar mensagem num chat",
            description = "Se o dono do anúncio enviar \"Este anuncio ficou resolvido\", o anúncio passa a RESOLVIDO.")
        @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mensagem enviada",
                headers = @Header(name = "Location", description = "URI das mensagens do chat", schema = @Schema(type = "string")),
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = MensagemDTO.class))),
            @ApiResponse(responseCode = "400", description = "emissorId em falta ou texto inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Emissor não pertence ao chat ou há um participante banido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Chat ou emissor não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
        })
	@PostMapping("/{chatId}/mensagens")
	public ResponseEntity<MensagemDTO> enviarMensagem(@PathVariable Integer chatId, @RequestBody MensagemDTO dto) {
		if (dto.emissorId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O emissorId é obrigatório");
		}
		Mensagem created = chatService.enviarMensagem(chatId, dto.emissorId(), dto.texto());
		URI location = URI.create("/api/chats/" + chatId + "/mensagens?utilizadorId=" + dto.emissorId());
		return ResponseEntity.created(location).body(MensagemMapper.toDTO(created));
	}
}
    	

