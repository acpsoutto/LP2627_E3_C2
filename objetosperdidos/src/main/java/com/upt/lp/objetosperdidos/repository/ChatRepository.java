package com.upt.lp.objetosperdidos.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.objetosperdidos.entity.Chat;


/**
 * Repositório Spring Data JPA para gestão e consulta da entidade {@link Chat}.
 */
public interface ChatRepository extends JpaRepository<Chat, Integer> {
	
	/**
	 * Devolve todos os chats em que um determinado utilizador participa.
	 *
	 * @param idUtilizador identificador do utilizador participante
	 * @return lista de chats do utilizador
	 */
	List<Chat>findByUtilizadores_IdUtilizador(int idUtilizador);
	
	/**
	 * Verifica se já existe um chat associado a um anúncio específico onde um determinado
	 * utilizador já participa (evita reivindicações duplicadas).
	 *
	 * @param idAnuncio    identificador do anúncio
	 * @param idUtilizador identificador do utilizador interessado
	 * @return {@code true} se o chat já existir; {@code false} caso contrário
	 */
	boolean existsByAnuncio_IdAnuncioAndUtilizadores_IdUtilizador(int idAnuncio, int idUtilizador);
}
