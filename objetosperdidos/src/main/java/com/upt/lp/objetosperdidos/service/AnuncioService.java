package com.upt.lp.objetosperdidos.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Request;
import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Response;
import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Tipo;
import com.upt.lp.objetosperdidos.entity.*;
import com.upt.lp.objetosperdidos.repository.AnuncioRepository;
import com.upt.lp.objetosperdidos.mapper.AnuncioMapper;


@Service
public class AnuncioService {

	private final AnuncioRepository repo;
	private final UtilizadorService utilizadorService;

	public AnuncioService(AnuncioRepository repo, UtilizadorService utilizadorService) {
		this.repo = repo;
		this.utilizadorService = utilizadorService;
	}

	@Transactional(readOnly = true)
	public List<Response> listar(Tipo tipo, Categoria categoria, String cor, String titulo) {
		String t = (titulo == null || titulo.isBlank()) ? null : titulo.trim();
		String c = (cor == null || cor.isBlank()) ? null : cor.trim();
		if (t != null && t.length() < 3) {
			throw erro(HttpStatus.BAD_REQUEST, "A pesquisa por título exige pelo menos 3 letras");
		}
		return repo.filtrar(Estado.PENDENTE, categoria, c, t).stream()
				.filter(a -> tipo == null || AnuncioMapper.tipoDe(a) == tipo)
				.map(AnuncioMapper::toDTO)
				.toList();
	}

	@Transactional(readOnly = true)
    public List<Response> listarPorUtilizador(int utilizadorId) {
        utilizadorService.getUtilizador(utilizadorId);
        return repo.findByUtilizador_IdUtilizador(utilizadorId).stream()
                .filter(a -> !isApagado(a))
                .map(AnuncioMapper::toDTO)
                .toList();
    }
	
	@Transactional(readOnly = true)
	public Response obter(int id) {
		return AnuncioMapper.toDTO(getAnuncio(id));
	}
	
    @Transactional(readOnly = true)
    public Anuncio getAnuncio(int id) {
        Anuncio a = repo.findById(id)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Anúncio não encontrado"));
        if (isApagado(a)) {
            throw erro(HttpStatus.NOT_FOUND, "Anúncio não encontrado");
        }
        return a;
    }

	@Transactional
	public Response criar(Request r) {
		Utilizador u = utilizadorService.getAtivo(r.utilizadorId());

		String titulo = r.titulo().trim();
		String descricao = r.descricao().trim();
		String cor = r.cor().trim();

		// O construtor da entidade define estado PENDENTE e dataPublicacao = hoje
		Anuncio a = switch (r.tipo()) {
			case ENCONTRADO -> new AnuncioEncontrado(u, titulo, r.categoria(), descricao, cor, exigirLocalizacao(r));
			case PERDIDO -> new AnuncioPerdido(u, titulo, r.categoria(), descricao, cor,exigirDataPerda(r));
		};
		return AnuncioMapper.toDTO(repo.save(a));
	}

	@Transactional
	public Response atualizar(int id, Request r) {
		utilizadorService.getAtivo(r.utilizadorId());
		Anuncio a = getAnuncio(id);
		verificarPublicador(a, r.utilizadorId());
		if (r.tipo() != AnuncioMapper.tipoDe(a)) {
			throw erro(HttpStatus.BAD_REQUEST, "Não é possível mudar o tipo do anúncio");
		}

		a.setTitulo(r.titulo().trim());
		a.setCategoria(r.categoria());
		a.setCor(r.cor().trim());
		a.setDescricao(r.descricao().trim());

		if (a instanceof AnuncioEncontrado e) {
			e.setLocalizacao(exigirLocalizacao(r));
		} else if (a instanceof AnuncioPerdido p) {
			p.setDataPerda(exigirDataPerda(r));
		}
		return AnuncioMapper.toDTO(repo.save(a));
	}

	/** Apagar = eliminação lógica (estados APAGADO_*). */
	@Transactional
	public void apagar(int id, int utilizadorId) {
		utilizadorService.getAtivo(utilizadorId);
		Anuncio a = getAnuncio(id);
		verificarPublicador(a, utilizadorId);
		a.setEstado(a.getEstado() == Estado.RESOLVIDO ? Estado.APAGADO_RESOLVIDO : Estado.APAGADO_PENDENTE);
		repo.save(a);
	}

	/** Apaga logicamente todos os anúncios de um utilizador quando este é banido. */
    @Transactional
    public void apagarAnunciosDoUtilizador(int utilizadorId) {
        List<Anuncio> anuncios = repo.findByUtilizador_IdUtilizador(utilizadorId);
        for (Anuncio a : anuncios) {
            if (a.getEstado() == Estado.PENDENTE) {
                a.setEstado(Estado.APAGADO_PENDENTE);
            } else if (a.getEstado() == Estado.RESOLVIDO) {
                a.setEstado(Estado.APAGADO_RESOLVIDO);
            }
        }
    }
    
    private boolean isApagado(Anuncio a) {
    	return a.getEstado()==Estado.APAGADO_PENDENTE || a.getEstado()==Estado.APAGADO_RESOLVIDO;
    }

	private void verificarPublicador(Anuncio a, Integer utilizadorId) {
		if (utilizadorId == null || a.getUtilizador().getIdUtilizador() != utilizadorId) {
			throw erro(HttpStatus.FORBIDDEN, "Só o publicador pode alterar o anúncio");
		}
	}

	private String exigirLocalizacao(Request r) {
		if (r.localizacao() == null || r.localizacao().isBlank()) {
			throw erro(HttpStatus.BAD_REQUEST, "A localização é obrigatória num anúncio de objeto encontrado");
		}
		return r.localizacao().trim();
	}

	private LocalDate exigirDataPerda(Request r) {
		if (r.dataPerda() == null) {
			throw erro(HttpStatus.BAD_REQUEST, "A data da perda é obrigatória num anúncio de objeto perdido");
		}
		if (r.dataPerda().isAfter(LocalDate.now())) {
			throw erro(HttpStatus.BAD_REQUEST, "A data da perda não pode ser futura");
		}
		return r.dataPerda();
	}

	private ResponseStatusException erro(HttpStatus status, String msg) {
		return new ResponseStatusException(status, msg);
	}

}
