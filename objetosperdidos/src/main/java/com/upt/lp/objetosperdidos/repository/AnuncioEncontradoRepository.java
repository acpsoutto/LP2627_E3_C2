package com.upt.lp.objetosperdidos.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.upt.lp.objetosperdidos.entity.AnuncioEncontrado;

public interface AnuncioEncontradoRepository extends JpaRepository<AnuncioEncontrado, Integer> {

    int countByDataPublicacaoBetween(LocalDate inicio, LocalDate fim);

    @Query("""
            SELECT a.categoria, COUNT(a) FROM AnuncioEncontrado a
            WHERE a.dataPublicacao >= :inicio AND a.dataPublicacao <= :fim
            GROUP BY a.categoria
            ORDER BY COUNT(a) DESC, a.categoria ASC
            """)
    List<Object[]> categoriaMaisFrequente(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
