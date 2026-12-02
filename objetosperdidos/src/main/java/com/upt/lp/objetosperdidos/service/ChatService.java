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


/**
 * Camada de serviço responsável pela lógica de negócio dos {@link Chat}s e {@link Mensagem}s,
 * incluindo a reivindicação de anúncios, controlo de permissões e envio/leitura de mensagens.
 */
@Service
public class ChatService {
	
	private final ChatRepository chatRepository;
	private final MensagemRepository mensagemRepository;
	private final AnuncioService anuncioService;
	private final UtilizadorService utilizadorService;
	private final DenunciaRepository denunciaRepository;

	
	/**
     * Construtor com injeção de dependências.
     *
     * @param chatRepository     repositório de chats
     * @param mensagemRepository repositório de mensagens
     * @param anuncioService     serviço de anúncios
     * @param utilizadorService  serviço de utilizadores
     * @param denunciaRepository repositório de denúncias
     */
    public ChatService(ChatRepository chatRepository, MensagemRepository mensagemRepository, AnuncioService anuncioService, UtilizadorService utilizadorService, DenunciaRepository denunciaRepository) {
    	
        this.chatRepository = chatRepository;
        this.mensagemRepository = mensagemRepository;
        this.anuncioService=anuncioService;
        this.utilizadorService = utilizadorService;
        this.denunciaRepository=denunciaRepository;
    }
    
    
    /**
     * Obtém um chat pelo seu identificador.
     *
     * @param id identificador do chat
     * @return entidade {@link Chat} encontrada
     * @throws ResponseStatusException {@code 404 NOT_FOUND} se o chat não existir
     */
    @Transactional(readOnly = true)
    public Chat getChat(int id) {
		return chatRepository.findById(id)
				.orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Chat não encontrado."));
	 } 
    
    
    /**
     * Devolve os chats ativos de um utilizador: apenas chats cujos anúncios ainda estejam
     * em estado {@link Estado#PENDENTE} e nos quais nenhum participante esteja {@link TipoUtilizador#BANIDO}.
     *
     * @param utilizadorId identificador do utilizador
     * @return lista de chats ativos do utilizador
     * @throws ResponseStatusException {@code 403 FORBIDDEN} se o utilizador estiver banido;
     *                                 {@code 404 NOT_FOUND} se o utilizador não existir
     */
    @Transactional(readOnly = true)
    public List<Chat> getChatsDoUtilizador(int utilizadorId) {
        utilizadorService.getAtivo(utilizadorId);
        return chatRepository.findByUtilizadores_IdUtilizador(utilizadorId).stream()
                .filter(c -> c.getAnuncio().getEstado() == Estado.PENDENTE)
                .filter(c -> c.getUtilizador().stream().noneMatch(u -> u.getTipo() == TipoUtilizador.BANIDO))
                .toList();
    }
	
	
    /**
	 * Reivindica um anúncio criando um novo {@link Chat} entre o publicador e o interessado
	 * e enviando automaticamente a primeira mensagem adequada ao tipo de anúncio.
	 *
	 * @param anuncioId     identificador do anúncio a reivindicar
	 * @param interessadoId identificador do utilizador interessado
	 * @return entidade {@link Chat} criada e persistida
	 * @throws ResponseStatusException {@code 400 BAD_REQUEST} se o interessado for o próprio publicador;
	 *                                 {@code 403 FORBIDDEN} se o interessado estiver banido;
	 *                                 {@code 404 NOT_FOUND} se o anúncio ou utilizador não existir;
	 *                                 {@code 409 CONFLICT} se o anúncio já não estiver pendente ou já existir chat
	 */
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
    
    
    
    /**
     * Devolve o histórico de mensagens de um chat ordenadas por hora crescente.
     * Permite acesso aos participantes do chat ou a um {@link TipoUtilizador#GESTOR} caso o chat
     * envolva um utilizador denunciado com 3 ou mais denúncias acumuladas.
     *
     * @param chatId       identificador do chat
     * @param utilizadorId identificador do utilizador que solicita a leitura
     * @return lista ordenada de mensagens do chat
     * @throws ResponseStatusException {@code 403 FORBIDDEN} se o utilizador não tiver permissão ou estiver banido;
     *                                 {@code 404 NOT_FOUND} se o chat ou utilizador não existir
     */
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

    
    /**
     * Envia uma nova mensagem num chat, validando o texto, a participação do emissor
     * e a ausência de participantes banidos. Se o publicador enviar a frase de resolução,
     * o anúncio associado passa automaticamente a {@link Estado#RESOLVIDO}.
     *
     * @param chatId    identificador do chat
     * @param emissorId identificador do utilizador emissor
     * @param texto     conteúdo da mensagem (obrigatório, máx. 500 caracteres)
     * @return entidade {@link Mensagem} criada e persistida
     * @throws ResponseStatusException {@code 400 BAD_REQUEST} se o texto for vazio ou exceder 500 caracteres;
     *                                 {@code 403 FORBIDDEN} se o emissor não pertencer ao chat ou houver participante banido;
     *                                 {@code 404 NOT_FOUND} se o chat ou emissor não existir
     */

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

