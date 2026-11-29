package com.upt.lp.objetosperdidos.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.objetosperdidos.dto.EstatisticaDTO;
import com.upt.lp.objetosperdidos.entity.Estado;
import com.upt.lp.objetosperdidos.entity.TipoUtilizador;
import com.upt.lp.objetosperdidos.repository.AnuncioEncontradoRepository;
import com.upt.lp.objetosperdidos.repository.AnuncioPerdidoRepository;
import com.upt.lp.objetosperdidos.repository.DenunciaRepository;
import com.upt.lp.objetosperdidos.repository.UtilizadorRepository;


@Service
public class EstatisticaService {
	private final AnuncioPerdidoRepository anuncioPerdidoRepository;
	private final AnuncioEncontradoRepository anuncioEncontradoRepository;
	private final DenunciaRepository denunciaRepository;
	private final UtilizadorRepository utilizadorRepository;
	private final UtilizadorService utilizadorService;
	
	public EstatisticaService(AnuncioPerdidoRepository anuncioPerdidoRepository,
			AnuncioEncontradoRepository anuncioEncontradoRepository,
			DenunciaRepository denunciaRepository,
			UtilizadorRepository utilizadorRepository,
			UtilizadorService utilizadorService) {
		this.anuncioPerdidoRepository = anuncioPerdidoRepository;
		this.anuncioEncontradoRepository = anuncioEncontradoRepository;
		this.denunciaRepository = denunciaRepository;
		this.utilizadorRepository = utilizadorRepository;
		this.utilizadorService = utilizadorService;
	}

	@Transactional(readOnly = true)
	public EstatisticaDTO obterEstatisticas(int gestorId, LocalDate inicio, LocalDate fim) {
		utilizadorService.exigirGestor(gestorId);

		LocalDate dataInicio = (inicio != null) ? inicio : LocalDate.now().minusDays(30);
		LocalDate dataFim = (fim != null) ? fim : LocalDate.now();
		if (dataInicio.isAfter(dataFim)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"A data de início não pode ser posterior à data de fim");
		}
		
		LocalDateTime desde = dataInicio.atStartOfDay();
		LocalDateTime ate = dataFim.plusDays(1).atStartOfDay();
		
		int perdidos = anuncioPerdidoRepository.countByDataPublicacaoBetween(dataInicio, dataFim);
		int encontrados = anuncioEncontradoRepository.countByDataPublicacaoBetween(dataInicio, dataFim);
		int resolvidos = anuncioPerdidoRepository.countByDataPublicacaoBetweenAndEstadoIn(dataInicio, dataFim, List.of(Estado.RESOLVIDO, Estado.APAGADO_RESOLVIDO));

		String catPerdida = formatarCategoriaTop(anuncioPerdidoRepository.categoriaMaisFrequente(dataInicio, dataFim));
		String catEncontrada = formatarCategoriaTop(anuncioEncontradoRepository.categoriaMaisFrequente(dataInicio, dataFim));

		int totalDenuncias = denunciaRepository.countByDataHoraGreaterThanEqualAndDataHoraLessThan(desde, ate);
		int denunciasAceites = denunciaRepository.countByEstadoAndDataHoraGreaterThanEqualAndDataHoraLessThan(Estado.ACEITE,desde, ate);
		
		int utilizadoresBanidos = utilizadorRepository.countByTipo(TipoUtilizador.BANIDO);

		return new EstatisticaDTO(
			dataInicio, dataFim, perdidos, encontrados, resolvidos,
			catPerdida, catEncontrada, totalDenuncias, denunciasAceites, utilizadoresBanidos
		);
	}

	private String formatarCategoriaTop(List<Object[]> resultados) {
		if (resultados.isEmpty()) {
			return "0";
		}
		Object[] top = resultados.get(0);
		return top[0] + " (" + top[1] + ")";
	}
}
