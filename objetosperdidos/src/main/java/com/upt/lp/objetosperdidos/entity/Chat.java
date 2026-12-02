package com.upt.lp.objetosperdidos.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;


/**
 * Representa uma conversa ({@code chat}) entre dois utilizadores relativamente a um {@link Anuncio}.
 * <p>
 * Um chat é iniciado quando um utilizador interessado reivindica um anúncio, associando
 * o publicador do anúncio e o interessado através da tabela de associação {@code chat_utilizador}.
 * Contém ainda a lista de {@link Mensagem}s trocadas entre os participantes.
 * <p>
 * Esta classe é uma entidade JPA/Hibernate, mapeada na tabela {@code chat}.
 */
@Entity
@Table(name = "chat")
public class Chat {
	
	/** Identificador único do chat (gerado automaticamente pela base de dados). */
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idChat")
    private int idChat;

	/** Anúncio a que este chat está associado (coluna {@code idAnuncio}). Obrigatório. */
    @ManyToOne
    @JoinColumn(name = "idAnuncio", nullable = false)
    private Anuncio anuncio;

    
    /** Data em que o chat foi criado. Obrigatória. */
    @Column(nullable = false)
    private LocalDate dataCriacao;

    
    /** Lista de mensagens trocadas neste chat (excluída da serialização JSON para evitar ciclos). */
    @JsonIgnore
    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL)
    private List<Mensagem> mensagens = new ArrayList<>();

    
    
    /**
     * Participantes do chat (sempre no máximo 2: o publicador do anúncio e o interessado),
     * mapeados através da tabela intermédia {@code chat_utilizador}.
     */
    @JsonIgnore
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "chat_utilizador",
        joinColumns = @JoinColumn(name = "idChat"),
        inverseJoinColumns = @JoinColumn(name = "idUtilizador")
    )
    private List<Utilizador> utilizadores = new ArrayList<>();
    
    
    /**
     * Construtor vazio, necessário para o Hibernate criar instâncias da entidade.
     */
    public Chat() {
    	
    }
    
    /**
     * Cria um novo chat associado a um anúncio, registando a data atual
     * e adicionando automaticamente o publicador do anúncio e o utilizador interessado.
     *
     * @param anuncio     anúncio reivindicado
     * @param interessado utilizador interessado no anúncio
     */
    public Chat(Anuncio anuncio, Utilizador interessado) {
        this.anuncio = anuncio;
        this.dataCriacao = LocalDate.now();
        addUtilizador(anuncio.getUtilizador());
        addUtilizador(interessado);
    }
    
    /**
     * Adiciona um utilizador ao chat (até ao limite de 2 participantes) e mantém
     * ambos os lados da relação muitos-para-muitos sincronizados.
     *
     * @param u utilizador a adicionar ao chat
     */
    public void addUtilizador(Utilizador u) {
        if (utilizadores.size() < 2 && !utilizadores.contains(u)) {
            utilizadores.add(u);
        }
        if (!u.getChats().contains(this)) {
            u.getChats().add(this);
        }
    }

    
    /**
     * Verifica se um determinado utilizador participa neste chat, comparando pelo respetivo ID.
     *
     * @param u utilizador a verificar
     * @return {@code true} se o utilizador for participante do chat; {@code false} caso contrário
     */
    public boolean pertenceAoChat(Utilizador u) {
        for (Utilizador participante : utilizadores) {
            if (participante.getIdUtilizador() == u.getIdUtilizador()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adiciona uma mensagem a este chat e associa-lhe a referência do chat.
     * <p>
     * Regra de negócio: se a mensagem for enviada pelo publicador do anúncio com o texto
     * {@code "Este anuncio ficou resolvido"} (sem distinção de maiúsculas/minúsculas),
     * o anúncio passa automaticamente ao estado {@link Estado#RESOLVIDO} e regista a data de resolução.
     *
     * @param m mensagem a adicionar
     */
    public void adicionarMensagem(Mensagem m) {
        mensagens.add(m);
        m.setChat(this);

        if (m.getEmissor().getIdUtilizador() == anuncio.getUtilizador().getIdUtilizador() && m.getTexto().equalsIgnoreCase("Este anuncio ficou resolvido")) {
            anuncio.setEstado(Estado.RESOLVIDO);
            anuncio.setDataResolucao(LocalDate.now());
        }
    }

    /**
     * Devolve o utilizador criador (publicador) do anúncio associado ao chat.
     *
     * @return o utilizador publicador do anúncio
     */
    @JsonIgnore
    public Utilizador getCriador() {
        return anuncio.getUtilizador();
    }

    
    /**
     * Devolve o utilizador interessado (o participante do chat que não é o publicador do anúncio).
     *
     * @return o utilizador interessado, ou {@code null} caso não exista
     */
    @JsonIgnore
    public Utilizador getInteressado() {
        for (Utilizador u : utilizadores) {
            if (u.getIdUtilizador() != anuncio.getUtilizador().getIdUtilizador()) {
                return u;
            }
        }
        return null;
    }

    public int getIdChat() { 
    	return idChat; 
    }
    
    public Anuncio getAnuncio() { 
    	return anuncio; 
    }
    
    public void setAnuncio(Anuncio anuncio){ 
    	this.anuncio = anuncio; 
    }
    
    public LocalDate getDataCriacao() { 
    	return dataCriacao; 
    }
    
    public List<Mensagem> getMensagens() { 
    	return mensagens; 
    }
    
    public List<Utilizador> getUtilizador() { 
    	return utilizadores; 
    }
    
}

