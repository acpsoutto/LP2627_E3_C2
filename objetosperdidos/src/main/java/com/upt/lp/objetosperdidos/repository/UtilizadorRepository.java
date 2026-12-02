package com.upt.lp.objetosperdidos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.objetosperdidos.entity.TipoUtilizador;
import com.upt.lp.objetosperdidos.entity.Utilizador;
/**
 * Repositório Spring Data JPA para a entidade {@link Utilizador}.
 * <p>
 * Herda as operações CRUD de (JpaRepository) (o identificador é do tipo
 * (Integer)) e acrescenta consultas derivadas do nome dos métodos.
 */
public interface UtilizadorRepository extends JpaRepository<Utilizador, Integer> {

	/**
     * Procura um utilizador pelo email.
     *
     * @param email email a pesquisar
     * @return um (Optional) com o utilizador encontrado, ou vazio se não
     *         existir nenhum utilizador com esse email
     */
    Optional<Utilizador> findByEmail(String email);

    /**
     * Verifica se já existe um utilizador com o email indicado.
     *
     * @param email email a verificar
     * @return (true) se o email já estiver registado, (false) caso contrário
     */
    boolean existsByEmail(String email);
    
    /**
     * Conta quantos utilizadores existem com o tipo de conta indicado.
     *
     * @param tipo tipo de conta a contar (NORMAL, GESTOR ou BANIDO)
     * @return número de utilizadores desse tipo
     */
    int countByTipo(TipoUtilizador tipo);
}