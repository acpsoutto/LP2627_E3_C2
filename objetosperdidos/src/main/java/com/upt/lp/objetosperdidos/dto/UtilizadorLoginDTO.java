package com.upt.lp.objetosperdidos.dto;
/**
 * DTO com as credenciais necessárias para autenticar um utilizador.
 *
 * @param email    email com que o utilizador se registrou
 * @param password password, validada contra o hash guardado
 */
public record UtilizadorLoginDTO(String email, String password) {}
