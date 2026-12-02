package com.upt.lp.objetosperdidos.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.upt.lp.objetosperdidos.entity.AnuncioPerdido;
import com.upt.lp.objetosperdidos.entity.Estado;

/**
 * Repositório JPA para a entidade {@link AnuncioPerdido}.
 * <p>
 * Além das operações CRUD, fornece contagens e agregações usadas nas
 * estatísticas da plataforma (indicadores para o gestor).
 * </p>
 */
public interface AnuncioPerdidoRepository extends JpaRepository<AnuncioPerdido, Integer> {

    /**
     * Conta os anúncios perdidos publicados num intervalo de datas (inclusivo).
     *
     * @param inicio data inicial do intervalo
     * @param fim    data final do intervalo
     * @return número de anúncios perdidos publicados nesse período
     */
    int countByDataPublicacaoBetween(LocalDate inicio, LocalDate fim);

    /**
     * Conta os anúncios perdidos publicados num intervalo de datas (inclusivo)
     * cujo estado esteja na lista indicada.
     *
     * @param inicio  data inicial do intervalo
     * @param fim     data final do intervalo
     * @param estados estados aceites (por exemplo, para contar os resolvidos)
     * @return número de anúncios perdidos que cumprem os critérios
     */
    int countByDataPublicacaoBetweenAndEstadoIn(LocalDate inicio, LocalDate fim, List<Estado> estados);

    /**
     * Agrupa os anúncios perdidos por categoria num intervalo de datas.
     * Ordenação: categoria mais frequente primeiro e, em empate, por ordem da categoria.
     *
     * @param inicio data inicial do intervalo (inclusivo)
     * @param fim    data final do intervalo (inclusivo)
     * @return lista de pares {@code [Categoria, Long]} com a categoria e o respetivo total
     */
    @Query("""
            SELECT a.categoria, COUNT(a) FROM AnuncioPerdido a
            WHERE a.dataPublicacao >= :inicio AND a.dataPublicacao <= :fim
            GROUP BY a.categoria
            ORDER BY COUNT(a) DESC, a.categoria ASC
            """)
    List<Object[]> categoriaMaisFrequente(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
