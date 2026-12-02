package com.upt.lp.objetosperdidos.entity;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

/**
 * Entidade JPA que representa um utilizador da aplicação de objetos perdidos.
 * <p>
 * Está mapeada para a tabela (utilizador). Cada utilizador pode ser
 * autor de vários (Anuncio) e participar em vários {@link Chat}.
 */
@Entity
@Table(name = "utilizador")
public class Utilizador {

    /** Identificador único do utilizador, gerado automaticamente pela base de dados. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idUtilizador")
    private int idUtilizador;

    /** Nome do utilizador (obrigatório, máximo 100 caracteres). */
    @Column(nullable = false, length = 100)
    private String nome;

    /** Email do utilizador (obrigatório, único, máximo 100 caracteres). */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /**
     * Password do utilizador, guardada encriptada com BCrypt (obrigatória).
     * <p>
     * Marcada como {@code WRITE_ONLY}, pelo que é aceite na desserialização JSON
     * mas nunca incluída nas respostas.
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false, length = 150)
    private String password;

    /** Tipo de conta do utilizador, guardado como texto na base de dados. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoUtilizador tipo;

    /**
     * Anúncios publicados pelo utilizador.
     * <p>
     * Ignorada na serialização JSON para evitar referências circulares.
     */
    @JsonIgnore
    @OneToMany(mappedBy = "utilizador", cascade = CascadeType.PERSIST)
    private List<Anuncio> anuncios = new ArrayList<>();

    /**
     * Chats em que o utilizador participa.
     * <p>
     * Ignorada na serialização JSON para evitar referências circulares.
     */
    @JsonIgnore
    @ManyToMany(mappedBy = "utilizadores")
    private List<Chat> chats = new ArrayList<>();

  
    public Utilizador() {}
  /**
     * Cria um utilizador com os dados indicados.
     *
     * @param nome     nome do utilizador
     * @param email    email do utilizador (único no sistema)
     * @param password password já encriptada
     * @param tipo     tipo de conta do utilizador
     */
    public Utilizador(String nome, String email, String password, TipoUtilizador tipo) {
        this.nome = nome;
        this.email = email;
        this.password = password;
        this.tipo = tipo;
    }

    public int getIdUtilizador() { 
    	return idUtilizador; 
    	}
    public String getNome() { 
    	return nome; 
    	}
    public void setNome(String nome) { 
    	this.nome = nome; 
    	}
    public String getEmail() { 
    	return email; 
    	}
    public void setEmail(String email) { 
    	this.email = email; 
    	}
    public String getPassword() { 
    	return password; 
    	}
    public void setPassword(String password) { 
    	this.password = password; 
    	}
    public TipoUtilizador getTipo() { 
    	return tipo; 
    	}
    public void setTipo(TipoUtilizador tipo) { 
    	this.tipo = tipo; 
    	}
    public List<Anuncio> getAnuncios() { 
    	return anuncios; 
    	}
    public List<Chat> getChats() { 
    	return chats; 
    	}
}
