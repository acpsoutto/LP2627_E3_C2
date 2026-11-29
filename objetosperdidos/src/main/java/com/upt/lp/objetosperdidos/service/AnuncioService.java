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
import com.upt.lp.objetosperdidos.entity.Anuncio;
import com.upt.lp.objetosperdidos.entity.AnuncioEncontrado;
import com.upt.lp.objetosperdidos.entity.AnuncioPerdido;
import com.upt.lp.objetosperdidos.entity.Categoria;
import com.upt.lp.objetosperdidos.entity.Estado;
import com.upt.lp.objetosperdidos.entity.Utilizador;
import com.upt.lp.objetosperdidos.repository.AnuncioRepository;
import com.upt.lp.objetosperdidos.repository.UtilizadorRepository;

@Service
public class AnuncioService {

	private final AnuncioRepository repo;
	private final UtilizadorRepository utilizadorRepo;

	public AnuncioService(AnuncioRepository repo, UtilizadorRepository utilizadorRepo) {
		this.repo = repo;
		this.utilizadorRepo = utilizadorRepo;
	}

	@Transactional(readOnly = true)
	public List<Response> listar(Tipo tipo, Categoria categoria, String cor, String titulo) {
		String t = (titulo == null || titulo.isBlank()) ? null : titulo.trim();
		String c = (cor == null || cor.isBlank()) ? null : cor.trim();
		if (t != null && t.length() < 3) {
			throw erro(HttpStatus.BAD_REQUEST, "A pesquisa por título exige pelo menos 3 letras");
		}
		return repo.filtrar(Estado.PENDENTE, categoria, c, t).stream()
				.filter(a -> tipo == null || tipoDe(a) == tipo)
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public Response obter(int id) {
		return toResponse(buscar(id));
	}

	@Transactional
	public Response criar(Request r) {
		Utilizador u = utilizadorRepo.findById(r.utilizadorId())
				.orElseThrow(() -> erro(HttpStatus.BAD_REQUEST, "Utilizador não existe"));

		String titulo = r.titulo().trim();
		String descricao = r.descricao().trim();
		String cor = r.cor().trim();

		// O construtor da entidade define estado PENDENTE e dataPublicacao = hoje
		Anuncio a = switch (r.tipo()) {
			case ENCONTRADO -> new AnuncioEncontrado(u, titulo, r.categoria(), descricao, cor,
					exigirLocalizacao(r));
			case PERDIDO -> new AnuncioPerdido(u, titulo, r.categoria(), descricao, cor,
					exigirDataPerda(r));
		};
		return toResponse(repo.save(a));
	}

	@Transactional
	public Response atualizar(int id, Request r) {
		Anuncio a = buscar(id);
		verificarPublicador(a, r.utilizadorId());
		if (r.tipo() != tipoDe(a)) {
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
		return toResponse(repo.save(a));
	}

	/** Apagar = eliminação lógica (estados APAGADO_*). */
	@Transactional
	public void apagar(int id, int utilizadorId) {
		Anuncio a = buscar(id);
		verificarPublicador(a, utilizadorId);
		a.setEstado(a.getEstado() == Estado.RESOLVIDO ? Estado.APAGADO_RESOLVIDO : Estado.APAGADO_PENDENTE);
		repo.save(a);
	}

	// ---------- auxiliares ----------

	private Anuncio buscar(int id) {
		Anuncio a = repo.findById(id)
				.orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Anúncio não encontrado"));
		if (a.getEstado() == Estado.APAGADO_PENDENTE || a.getEstado() == Estado.APAGADO_RESOLVIDO) {
			throw erro(HttpStatus.NOT_FOUND, "Anúncio não encontrado");
		}
		return a;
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

	private Tipo tipoDe(Anuncio a) {
		return a instanceof AnuncioEncontrado ? Tipo.ENCONTRADO : Tipo.PERDIDO;
	}

	private ResponseStatusException erro(HttpStatus status, String msg) {
		return new ResponseStatusException(status, msg);
	}

	private Response toResponse(Anuncio a) {
		String localizacao = null;
		LocalDate dataPerda = null;
		if (a instanceof AnuncioEncontrado e) {
			localizacao = e.getLocalizacao();
		} else if (a instanceof AnuncioPerdido p) {
			dataPerda = p.getDataPerda();
		}
		return new Response(a.getIdAnuncio(), tipoDe(a), a.getTitulo(), a.getCategoria(), a.getCor(),
				a.getDescricao(), localizacao, dataPerda, a.getDataPublicacao(), a.getEstado(),
				a.getUtilizador().getIdUtilizador(), a.getUtilizador().getNome());
	}
}
