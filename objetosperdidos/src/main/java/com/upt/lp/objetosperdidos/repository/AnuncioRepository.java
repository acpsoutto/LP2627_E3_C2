package com.upt.lp.objetosperdidos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.upt.lp.objetosperdidos.entity.Anuncio;
import com.upt.lp.objetosperdidos.entity.Categoria;
import com.upt.lp.objetosperdidos.entity.Estado;

/**
 * Repositório JPA para a entidade {@link Anuncio}.
 * <p>
 * Como {@code Anuncio} é a superclasse de {@code AnuncioEncontrado} e
 * {@code AnuncioPerdido}, as consultas aqui definidas são polimórficas e
 * devolvem anúncios de ambos os tipos.
 * </p>
 */
public interface AnuncioRepository extends JpaRepository<Anuncio, Integer> {

	/**
	 * Consulta polimórfica: devolve anúncios de ambos os tipos. Filtros opcionais (null = não filtra).
	 * A cor e o título são comparados por pesquisa parcial, sem distinguir maiúsculas
	 * de minúsculas. Ordenação: data de publicação decrescente e, em empate, id decrescente.
	 *
	 * @param estado    estado que os anúncios devem ter (obrigatório)
	 * @param categoria categoria do objeto; null para não filtrar
	 * @param cor       texto contido na cor; null para não filtrar
	 * @param titulo    texto contido no título; null para não filtrar
	 * @return lista de anúncios que cumprem os filtros, do mais recente para o mais antigo
	 */
	@Query("""
			SELECT a FROM Anuncio a
			WHERE a.estado = :estado
			  AND (:categoria IS NULL OR a.categoria = :categoria)
			  AND (:cor IS NULL OR LOWER(a.cor)  LIKE LOWER(CONCAT('%', :cor, '%')))
			  AND (:titulo IS NULL OR LOWER(a.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')))
			ORDER BY a.dataPublicacao DESC, a.idAnuncio DESC
			""")
	List<Anuncio> filtrar(@Param("estado") Estado estado,
			@Param("categoria") Categoria categoria,
			@Param("cor") String cor,
			@Param("titulo") String titulo);

	/**
	 * Devolve todos os anúncios (em qualquer estado) de um dado utilizador.
	 * Consulta derivada do nome do método pelo Spring Data.
	 *
	 * @param idUtilizador identificador do utilizador publicador
	 * @return lista de anúncios do utilizador
	 */
	List<Anuncio> findByUtilizador_IdUtilizador(int idUtilizador);
}
