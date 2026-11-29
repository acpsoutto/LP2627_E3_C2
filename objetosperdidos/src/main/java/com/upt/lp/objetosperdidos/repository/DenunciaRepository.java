package com.upt.lp.objetosperdidos.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.upt.lp.objetosperdidos.entity.Chat;
import com.upt.lp.objetosperdidos.entity.Denuncia;
import com.upt.lp.objetosperdidos.entity.Estado;

public interface DenunciaRepository extends JpaRepository<Denuncia, Integer> {

    boolean existsByDenunciante_IdUtilizadorAndChat_IdChat(int idDenunciante, int idChat);

    List<Denuncia> findByEstado(Estado estado);

    List<Denuncia> findByDenunciado_IdUtilizadorAndEstado(int idUtilizador, Estado estado);

    int countByDenunciado_IdUtilizadorAndEstado(int idUtilizador, Estado estado);

    int countByDataHoraGreaterThanEqualAndDataHoraLessThan(LocalDateTime desde, LocalDateTime ate);

    int countByEstadoAndDataHoraGreaterThanEqualAndDataHoraLessThan(Estado estado, LocalDateTime desde, LocalDateTime ate);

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
