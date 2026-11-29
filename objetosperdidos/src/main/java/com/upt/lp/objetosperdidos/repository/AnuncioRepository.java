package com.upt.lp.objetosperdidos.repository;

import java.util.List;
import com.upt.lp.objetosperdidos.entity.Anuncio;

public interface AnuncioRepository {
	List<Anuncio> findAllByOrderByDataPublicacaoDesc();
	List<Anuncio> findByUtilizador_IdUtilizador(int idUtilizador);
}
