package com.upt.lp.objetosperdidos.controller;

import java.net.URI;
import java.util.List;

import org.hibernate.annotations.Parameter;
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

@RestController
@RequestMapping("/api/chats")
public class ChatController {
	
	private final ChatService chatService;

	
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/anuncio/{anuncioId}/interessado/{interessadoId}")
	public ResponseEntity<ChatDTO> create(@PathVariable Integer anuncioId, @PathVariable Integer interessadoId) {
		Chat created = chatService.criarChat(anuncioId, interessadoId);
		URI location = URI.create("/api/chats/" + created.getIdChat());
		return ResponseEntity.created(location).body(ChatMapper.toDTO(created));
	}

	
	@GetMapping("/{id}")
	public ChatDTO getById(@PathVariable Integer id) {
		return ChatMapper.toDTO(chatService.getChat(id));
	}

	
	@GetMapping("/utilizador/{utilizadorId}")
	public List<ChatDTO> getByUtilizador(@PathVariable Integer utilizadorId) {
		return chatService.getChatsDoUtilizador(utilizadorId).stream()
			.map(ChatMapper::toDTO)
			.toList();
	}

	
	@GetMapping("/{chatId}/mensagens")
	public List<MensagemDTO> getMensagens(@PathVariable Integer chatId,
			@Parameter(description = "ID do participante ou do gestor autorizado") @RequestParam Integer utilizadorId) {
		return chatService.getMensagens(chatId, utilizadorId).stream()
			.map(MensagemMapper::toDTO)
			.toList();
	}

	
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
    	

