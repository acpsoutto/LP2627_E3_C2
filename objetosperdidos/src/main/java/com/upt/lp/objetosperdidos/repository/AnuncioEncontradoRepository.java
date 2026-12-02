package com.upt.lp.objetosperdidos.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.upt.lp.objetosperdidos.entity.AnuncioEncontrado;

/**
 * Repositório JPA para a entidade {@link AnuncioEncontrado}.
 * <p>
 * Além das operações CRUD, fornece contagens e agregações usadas nas
 * estatísticas da plataforma (indicadores para o gestor).
 * </p>
 */
public interface AnuncioEncontradoRepository extends JpaRepository<AnuncioEncontrado, Integer> {

    /**
     * Conta os anúncios encontrados publicados num intervalo de datas (inclusivo).
     *
     * @param inicio data inicial do intervalo
     * @param fim    data final do intervalo
     * @return número de anúncios encontrados publicados nesse período
     */
    int countByDataPublicacaoBetween(LocalDate inicio, LocalDate fim);

    /**
     * Agrupa os anúncios encontrados por categoria num intervalo de datas.
     * Ordenação: categoria mais frequente primeiro e, em empate, por ordem da categoria.
     *
     * @param inicio data inicial do intervalo (inclusivo)
     * @param fim    data final do intervalo (inclusivo)
     * @return lista de pares {@code [Categoria, Long]} com a categoria e o respetivo total
     */
    @Query("""
            SELECT a.categoria, COUNT(a) FROM AnuncioEncontrado a
            WHERE a.dataPublicacao >= :inicio AND a.dataPublicacao <= :fim
            GROUP BY a.categoria
            ORDER BY COUNT(a) DESC, a.categoria ASC
            """)
    List<Object[]> categoriaMaisFrequente(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
