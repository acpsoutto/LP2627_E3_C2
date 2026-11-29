package com.upt.lp.objetosperdidos.service;

import org.springframework.http.HttpStatus; 
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.objetosperdidos.entity.Chat;
import com.upt.lp.objetosperdidos.entity.Mensagem;
import com.upt.lp.objetosperdidos.entity.Utilizador;
import com.upt.lp.objetosperdidos.repository.MensagemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List; 

@Service
public class MensagemService{
	private final MensagemRepository mensagemRepository;
	private final ChatService chatService;
	private final UtilizadorService utilizadorService;

	@Transactional(readOnly = true)
	public List<Mensagem> getMensagens(int chatId, int utilizadorId) {
		Chat chat = chatService.getChat(chatId);
		Utilizador u = utilizadorService.getUtilizador(utilizadorId);
		if (!chat.pertenceAoChat(u)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não pertences a este chat");
		}
		return mensagemRepository.findByChat_IdChatOrderByHoraAsc(chatId);
	}
	
	@Transactional
	public Mensagem enviarMensagem(int chatId, int emissorId, String texto) {
		if (UtilizadorService.vazio(texto) || texto.length() > 500) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Texto obrigatório (máx. 500 caracteres)");
		}
		Chat chat = chatService.getChat(chatId);
		Utilizador emissor = utilizadorService.getAtivo(emissorId);
		if (!chat.pertenceAoChat(emissor)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não pertences a este chat");
		}
		Mensagem m = new Mensagem(chat, emissor, texto);
		chat.adicionarMensagem(m);
		return mensagemRepository.save(m);
	}
}
