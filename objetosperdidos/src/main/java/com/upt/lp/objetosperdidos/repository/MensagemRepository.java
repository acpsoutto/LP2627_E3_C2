package com.upt.lp.objetosperdidos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.upt.lp.objetosperdidos.entity.Mensagem;
/**
 * Repositório Spring Data JPA para persistência e consulta da entidade {@link Mensagem}.
 */

public interface MensagemRepository extends JpaRepository<Mensagem, Integer> {
	List<Mensagem> findByChat_IdChatOrderByHoraAsc(int idChat);
}