package com.upt.lp.objetosperdidos.mapper;

import com.upt.lp.objetosperdidos.dto.UtilizadorDTO;
import com.upt.lp.objetosperdidos.entity.Utilizador;
/**
 * Classe utilitária responsável por converter a entidade Utilizador
 * no respetivo DTO de saída.
 * <p>
 * Ao copiar apenas os campos públicos (id, nome, email e tipo), garante que a
 * password e as relações com anúncios e chats não são expostas pela API.
 */
public class UtilizadorMapper {

	/**
     * Converte uma entidade (Utilizador) num (UtilizadorDTO).
     *
     * @param utilizador entidade a converter (não pode ser (null))
     * @return DTO com o id, o nome, o email e o tipo de conta do utilizador
     * @throws NullPointerException se (utilizador) for (null)
     */
    public static UtilizadorDTO toDTO(Utilizador utilizador) {
        return new UtilizadorDTO(
            utilizador.getIdUtilizador(),
            utilizador.getNome(),
            utilizador.getEmail(),
            utilizador.getTipo()
        );
    }
}