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

/**
 * Serviço com a lógica de negócio dos anúncios (encontrados e perdidos).
 * <p>
 * Responsável por listar e filtrar, consultar, criar e eliminar logicamente
 * anúncios, aplicando as regras de validação (campos obrigatórios por tipo,
 * pesquisa mínima de 3 letras, permissões do publicador, etc.). Os erros são
 * comunicados através de {@link ResponseStatusException}.
 * </p>
 */
@Service
public class AnuncioService {

	private final AnuncioRepository repo;
	private final UtilizadorService utilizadorService;

	/**
	 * Construtor com injeção de dependências.
	 *
	 * @param repo              repositório de anúncios
	 * @param utilizadorService serviço usado para validar e obter utilizadores
	 */
	public AnuncioService(AnuncioRepository repo, UtilizadorService utilizadorService) {
		this.repo = repo;
		this.utilizadorService = utilizadorService;
	}

	/**
	 * Lista os anúncios pendentes, do mais recente para o mais antigo,
	 * aplicando os filtros opcionais. Textos em branco são tratados como "sem filtro".
	 *
	 * @param tipo      tipo de anúncio; null para ambos
	 * @param categoria categoria do objeto; null para todas
	 * @param cor       texto contido na cor; null/em branco para não filtrar
	 * @param titulo    texto contido no título (mínimo 3 letras); null/em branco para não filtrar
	 * @return lista de anúncios em formato DTO
	 * @throws ResponseStatusException 400 se o título tiver menos de 3 letras
	 */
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

	/**
	 * Lista os anúncios (não apagados) de um utilizador.
	 *
	 * @param utilizadorId identificador do utilizador
	 * @return lista de anúncios do utilizador em formato DTO
	 * @throws ResponseStatusException 404 se o utilizador não existir
	 */
	@Transactional(readOnly = true)
    public List<Response> listarPorUtilizador(int utilizadorId) {
        utilizadorService.getUtilizador(utilizadorId);
        return repo.findByUtilizador_IdUtilizador(utilizadorId).stream()
                .filter(a -> !isApagado(a))
                .map(AnuncioMapper::toDTO)
                .toList();
    }

	/**
	 * Obtém um anúncio pelo id, em formato DTO.
	 *
	 * @param id identificador do anúncio
	 * @return DTO do anúncio
	 * @throws ResponseStatusException 404 se não existir ou estiver apagado
	 * @see #getAnuncio(int)
	 */
	@Transactional(readOnly = true)
	public Response obter(int id) {
		return AnuncioMapper.toDTO(getAnuncio(id));
	}

	/**
	 * Obtém a entidade {@link Anuncio} pelo id. Anúncios eliminados logicamente
	 * são tratados como inexistentes. Útil para outros serviços.
	 *
	 * @param id identificador do anúncio
	 * @return a entidade encontrada
	 * @throws ResponseStatusException 404 se não existir ou estiver apagado
	 */
    @Transactional(readOnly = true)
    public Anuncio getAnuncio(int id) {
        Anuncio a = repo.findById(id)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Anúncio não encontrado"));
        if (isApagado(a)) {
            throw erro(HttpStatus.NOT_FOUND, "Anúncio não encontrado");
        }
        return a;
    }

	/**
	 * Cria um anúncio encontrado ou perdido. O publicador tem de ser um
	 * utilizador ativo. Os textos são limpos com {@code trim()} e a entidade
	 * define o estado inicial {@code PENDENTE} e a data de publicação.
	 *
	 * @param r dados do anúncio a criar
	 * @return DTO do anúncio criado
	 * @throws ResponseStatusException 400 se faltar localização (ENCONTRADO) ou
	 *         data da perda válida (PERDIDO); 403/404 se o utilizador não for ativo/existir
	 */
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

	/**
	 * Apagar = eliminação lógica (estados APAGADO_*).
	 * Um anúncio {@code RESOLVIDO} passa a {@code APAGADO_RESOLVIDO}; os restantes
	 * passam a {@code APAGADO_PENDENTE}.
	 *
	 * @param id           identificador do anúncio
	 * @param utilizadorId identificador do utilizador que pede a eliminação
	 * @throws ResponseStatusException 403 se o utilizador estiver banido ou não for
	 *         o publicador; 404 se o anúncio ou o utilizador não existirem
	 */
	@Transactional
	public void apagar(int id, int utilizadorId) {
		utilizadorService.getAtivo(utilizadorId);
		Anuncio a = getAnuncio(id);
		verificarPublicador(a, utilizadorId);
		a.setEstado(a.getEstado() == Estado.RESOLVIDO ? Estado.APAGADO_RESOLVIDO : Estado.APAGADO_PENDENTE);
		repo.save(a);
	}

	/**
	 * Apaga logicamente todos os anúncios de um utilizador quando este é banido.
	 * Mantém a distinção entre anúncios pendentes e resolvidos.
	 *
	 * @param utilizadorId identificador do utilizador banido
	 */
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

    /**
     * Indica se o anúncio foi eliminado logicamente.
     *
     * @param a anúncio a verificar
     * @return {@code true} se o estado for {@code APAGADO_PENDENTE} ou {@code APAGADO_RESOLVIDO}
     */
    private boolean isApagado(Anuncio a) {
    	return a.getEstado()==Estado.APAGADO_PENDENTE || a.getEstado()==Estado.APAGADO_RESOLVIDO;
    }

	/**
	 * Garante que o utilizador indicado é o publicador do anúncio.
	 *
	 * @param a            anúncio a verificar
	 * @param utilizadorId identificador do utilizador a validar
	 * @throws ResponseStatusException 403 se o id for null ou não corresponder ao publicador
	 */
	private void verificarPublicador(Anuncio a, Integer utilizadorId) {
		if (utilizadorId == null || a.getUtilizador().getIdUtilizador() != utilizadorId) {
			throw erro(HttpStatus.FORBIDDEN, "Só o publicador pode alterar o anúncio");
		}
	}

	/**
	 * Valida e devolve a localização de um anúncio ENCONTRADO.
	 *
	 * @param r pedido de criação
	 * @return localização sem espaços nas extremidades
	 * @throws ResponseStatusException 400 se a localização for null ou estiver em branco
	 */
	private String exigirLocalizacao(Request r) {
		if (r.localizacao() == null || r.localizacao().isBlank()) {
			throw erro(HttpStatus.BAD_REQUEST, "A localização é obrigatória num anúncio de objeto encontrado");
		}
		return r.localizacao().trim();
	}

	/**
	 * Valida e devolve a data da perda de um anúncio PERDIDO.
	 *
	 * @param r pedido de criação
	 * @return data da perda
	 * @throws ResponseStatusException 400 se a data for null ou estiver no futuro
	 */
	private LocalDate exigirDataPerda(Request r) {
		if (r.dataPerda() == null) {
			throw erro(HttpStatus.BAD_REQUEST, "A data da perda é obrigatória num anúncio de objeto perdido");
		}
		if (r.dataPerda().isAfter(LocalDate.now())) {
			throw erro(HttpStatus.BAD_REQUEST, "A data da perda não pode ser futura");
		}
		return r.dataPerda();
	}

	/**
	 * Cria uma {@link ResponseStatusException} com o estado e a mensagem dados.
	 *
	 * @param status código HTTP a devolver
	 * @param msg    mensagem de erro
	 * @return a exceção, pronta a ser lançada com {@code throw}
	 */
	private ResponseStatusException erro(HttpStatus status, String msg) {
		return new ResponseStatusException(status, msg);
	}

}
