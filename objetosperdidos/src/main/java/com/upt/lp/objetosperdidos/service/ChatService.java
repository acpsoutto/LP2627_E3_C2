package com.upt.lp.objetosperdidos.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.objetosperdidos.entity.*;
import com.upt.lp.objetosperdidos.repository.ChatRepository;
import com.upt.lp.objetosperdidos.repository.DenunciaRepository;
import com.upt.lp.objetosperdidos.repository.MensagemRepository; 



@Service
public class ChatService {
	
	private final ChatRepository chatRepository;
	private final MensagemRepository mensagemRepository;
	private final AnuncioService anuncioService;
	private final UtilizadorService utilizadorService;
	private final DenunciaRepository denunciaRepository;

    public ChatService(ChatRepository chatRepository, MensagemRepository mensagemRepository, AnuncioService anuncioService, UtilizadorService utilizadorService, DenunciaRepository denunciaRepository) {
    	
        this.chatRepository = chatRepository;
        this.mensagemRepository = mensagemRepository;
        this.anuncioService=anuncioService;
        this.utilizadorService = utilizadorService;
        this.denunciaRepository=denunciaRepository;
    }
    
    @Transactional(readOnly = true)
    public Chat getChat(int id) {
		return chatRepository.findById(id)
				.orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Chat não encontrado."));
	 } 
    
    
    @Transactional(readOnly = true)
    public List<Chat> getChatsDoUtilizador(int utilizadorId) {
        utilizadorService.getAtivo(utilizadorId);
        return chatRepository.findByUtilizadores_IdUtilizador(utilizadorId).stream()
                .filter(c -> c.getAnuncio().getEstado() == Estado.PENDENTE)
                .filter(c -> c.getUtilizador().stream().noneMatch(u -> u.getTipo() == TipoUtilizador.BANIDO))
                .toList();
    }
	
	
	//Reinvidicar um anuncio : cria o chat entre o dono e o interessado
    @Transactional
	public Chat criarChat(int anuncioId, int interessadoId) { 
    	Anuncio anuncio = anuncioService.getAnuncio(anuncioId);
    	Utilizador interessado = utilizadorService.getAtivo(interessadoId);
    	
    	if(anuncio.getEstado()!= Estado.PENDENTE) {
    		throw new ResponseStatusException(HttpStatus.CONFLICT, "O anuncio já está resolvido.");
    	}
    	if(anuncio.getUtilizador().getIdUtilizador() == interessadoId) {
    		throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nao podes revindicar o teu próprio anuncio.");
    	}
    	if(chatRepository.existsByAnuncio_IdAnuncioAndUtilizadores_IdUtilizador(anuncioId, interessadoId)) {
    		throw new ResponseStatusException(HttpStatus.CONFLICT, "Já reivindicaste este anuncio");
    	}
    	
    	Chat chat = new Chat(anuncio, interessado);
    	anuncio.addChat(chat);
    	
    	
    	String textoInicial = (anuncio instanceof AnuncioEncontrado)
    			? "Olá, acho que encontrou o meu pertence"
    			: "Olá, eu acho que encontrei o seu pertence";
    	chat.adicionarMensagem(new Mensagem (chat, interessado, textoInicial));
    	
    	
    	return chatRepository.save(chat);
    			
	 }
    
    @Transactional(readOnly = true)
    public List<Mensagem> getMensagens(int chatId, int utilizadorId) {
        Chat chat = getChat(chatId);
        Utilizador u = utilizadorService.getAtivo(utilizadorId);

        boolean gestorAutorizado = u.getTipo() == TipoUtilizador.GESTOR
                && denunciaRepository.countDenunciasElegiveisParaGestor(chatId) > 0;

        if (!chat.pertenceAoChat(u) && !gestorAutorizado) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não tens permissão para consultar este chat.");
        }
        return mensagemRepository.findByChat_IdChatOrderByHoraAsc(chatId);
    }

    @Transactional
    public Mensagem enviarMensagem(int chatId, int emissorId, String texto) {
        if (texto == null || texto.isBlank() || texto.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Texto obrigatório (máx. 500 caracteres).");
        }
        Chat chat = getChat(chatId);
        Utilizador emissor = utilizadorService.getAtivo(emissorId);

        if (!chat.pertenceAoChat(emissor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não pertences a este chat.");
        }
        if (chat.getUtilizador().stream().anyMatch(u -> u.getTipo() == TipoUtilizador.BANIDO)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Não é possível enviar mensagens num chat com utilizador banido.");
        }

        Mensagem m = new Mensagem(chat, emissor, texto.trim());
        chat.adicionarMensagem(m);
        return mensagemRepository.save(m);
    }
 } 

