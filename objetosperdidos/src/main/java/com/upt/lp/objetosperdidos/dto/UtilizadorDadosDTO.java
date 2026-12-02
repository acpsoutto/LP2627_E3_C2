package com.upt.lp.objetosperdidos.dto;

/**
 * DTO com os dados pessoais de um utilizador, usado no registo e na
 * atualização de dados.
 * <p>
 * No registo, todos os campos são obrigatórios. Na atualização, os campos
 * não preenchidos (null) são ignorados e mantêm o valor atual.
 *
 * @param nome     nome do utilizador
 * @param email    endereço de email (tem de ser válido e único no sistema)
 * @param password password em texto simples; tem de conter pelo menos uma
 *                 maiúscula e um carácter especial e é guardada encriptada
 *                 com BCrypt
 */
public record UtilizadorDadosDTO(
    String nome,
    String email,
    String password
) {}