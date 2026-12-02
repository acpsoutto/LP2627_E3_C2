package com.upt.lp.objetosperdidos.dto;

import com.upt.lp.objetosperdidos.entity.TipoUtilizador;

/**
 * DTO de saída que representa um utilizador nas respostas da API.
 * <p>
 * Não inclui a password nem outros dados sensíveis da entidade.
 *
 * @param id    identificador único do utilizador
 * @param nome  nome do utilizador
 * @param email endereço de email do utilizador
 * @param tipo  tipo de conta do utilizador (por exemplo, NORMAL ou BANIDO)
 */
public record UtilizadorDTO(
        Integer id,
        String nome,
        String email,
        TipoUtilizador tipo
) {}