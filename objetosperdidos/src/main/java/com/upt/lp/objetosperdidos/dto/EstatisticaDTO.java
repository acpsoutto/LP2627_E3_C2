package com.upt.lp.objetosperdidos.dto;

import java.time.LocalDate;
/**
 * @param dataInicio: data de onde se começa a vizualizar a estatisticas
 * @param dataFim: data de onde se acaba de ver estatisticas
 * @param objetosPerdidos: numero de objtos perdidos registados no intervalo de tempo [dataInicio-dataFim]
 * @param objetosEncontrados: numero de objtos encontrados registados no intervalo de tempo [dataInicio-dataFim]
 * @param objetosPerdidosResolvidos: numero de objtos encontrados e perdidos resolvidos no intervalo de tempo [dataInicio-dataFim]
 * @param categoriaMaisPerdida: categoria mais perdida de objetos
 * @param categoriaMaisEncontrada: categoria mais encontrada de objetos
 * @param totalDenuncias: numero de denucias realizadas no intervalo de tempo [dataInicio-dataFim]
 * @param denunciasAceites: numero de denuncias aceites pelo gestor no intervalo de tempo [dataInicio-dataFim]
 * @param utilizadoresBanidos: numero de utilizadores banidos no intervalo de tempo [dataInicio-dataFim]
 */
public record EstatisticaDTO(
	LocalDate dataInicio,
	LocalDate dataFim,
	int objetosPerdidos,
	int objetosEncontrados,
	int objetosPerdidosResolvidos,
	String categoriaMaisPerdida,
	String categoriaMaisEncontrada,
	int totalDenuncias,
	int denunciasAceites,
	int utilizadoresBanidos
) {}
