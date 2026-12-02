package com.upt.lp.objetosperdidos.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.upt.lp.objetosperdidos.entity.Chat;
import com.upt.lp.objetosperdidos.entity.Denuncia;
import com.upt.lp.objetosperdidos.entity.Estado;

/**
 * Repositorio Spring Data JPA para acesso e consultas sobre entidades {@link Denuncia}
 */
public interface DenunciaRepository extends JpaRepository<Denuncia, Integer> {

	/**
	 * Verifica se já existe uma denuncia submetida por um determinado utilizador num chat especifico.
	 * 
	 * @param idDenunciante identificador do utilizador denunciante
	 * @param idChat identificador do chat
	 * @return {@code true} se já existir uma denuncia desse denunciante nesse chat, {@code false} caso contrário
	 */
    boolean existsByDenunciante_IdUtilizadorAndChat_IdChat(int idDenunciante, int idChat);

    
    /**
     * Lista todas as denúncias que se encontram num determinado estado.
     *
     * @param estado estado da denúncia a filtrar
     * @return lista de denúncias com o estado indicado
     */
    List<Denuncia> findByEstado(Estado estado);

    /**
     * Lista todas as denúncias recebidas por um determinado utilizador num estado específico.
     *
     * @param idUtilizador identificador do utilizador denunciado
     * @param estado estado da denúncia a filtrar
     * @return lista de denúncias correspondentes ao utilizador e estado indicados
     */
    List<Denuncia> findByDenunciado_IdUtilizadorAndEstado(int idUtilizador, Estado estado);

    /**
     * Conta quantas denúncias um determinado utilizador possui num estado específico.
     *
     * @param idUtilizador identificador do utilizador denunciado
     * @param estado estado da denúncia a contabilizar
     * @return número de denúncias encontradas
     */
    int countByDenunciado_IdUtilizadorAndEstado(int idUtilizador, Estado estado);

    /**
     * Conta o número de denúncias registadas dentro de um intervalo temporal (limite inferior incluído, superior excluído).
     *
     * @param desde data e hora inicial do intervalo
     * @param ate data e hora final do intervalo (exclusiva)
     * @return total de denúncias registadas no intervalo
     */
    int countByDataHoraGreaterThanEqualAndDataHoraLessThan(LocalDateTime desde, LocalDateTime ate);

    /**
     * Conta o número de denúncias num dado estado dentro de um intervalo temporal
     * (limite inferior incluído, superior excluído).
     *
     * @param estado estado da denúncia a contabilizar
     * @param desde data e hora inicial do intervalo
     * @param ate data e hora final do intervalo (exclusiva)
     * @return total de denúncias que satisfazem o estado e o intervalo temporal
     */
    int countByEstadoAndDataHoraGreaterThanEqualAndDataHoraLessThan(Estado estado, LocalDateTime desde, LocalDateTime ate);

    /**
     * Obtém os chats distintos com denúncias num dado estado pertencentes a utilizadores denunciados
     * que acumulam pelo menos 3 denúncias no total.
     *
     * @param estado estado das denúncias a considerar
     * @return lista de entidades {@link Chat} elegíveis para análise do gestor
     */
    @Query("""
            SELECT DISTINCT d.chat FROM Denuncia d
            WHERE d.estado = :estado
              AND d.denunciado.idUtilizador IN (
                  SELECT d2.denunciado.idUtilizador FROM Denuncia d2
                  GROUP BY d2.denunciado.idUtilizador
                  HAVING COUNT(d2) >= 3
              )
            """)
    List<Chat> findChatsComDenunciasElegiveisParaGestor(@Param("estado") Estado estado);

    /**
     * Conta o total de denúncias num chat específico associadas a utilizadores denunciados
     * que acumulam pelo menos 3 denúncias no total.
     *
     * @param chatId identificador do chat a consultar
     * @return número de denúncias elegíveis associadas ao chat
     */
    @Query("""
            SELECT COUNT(d) FROM Denuncia d
            WHERE d.chat.idChat = :chatId
              AND d.denunciado.idUtilizador IN (
                  SELECT d2.denunciado.idUtilizador FROM Denuncia d2
                  GROUP BY d2.denunciado.idUtilizador
                  HAVING COUNT(d2) >= 3
              )
            """)
    int countDenunciasElegiveisParaGestor(@Param("chatId") int chatId);
}
