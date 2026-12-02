package com.upt.lp.objetosperdidos.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.objetosperdidos.dto.ChatDTO;
import com.upt.lp.objetosperdidos.dto.CriarDenunciaDTO;
import com.upt.lp.objetosperdidos.dto.DenunciaDTO;
import com.upt.lp.objetosperdidos.dto.UtilizadorDTO;
import com.upt.lp.objetosperdidos.entity.Chat;
import com.upt.lp.objetosperdidos.entity.Denuncia;
import com.upt.lp.objetosperdidos.entity.Estado;
import com.upt.lp.objetosperdidos.entity.TipoUtilizador;
import com.upt.lp.objetosperdidos.entity.Utilizador;
import com.upt.lp.objetosperdidos.mapper.ChatMapper;
import com.upt.lp.objetosperdidos.mapper.DenunciaMapper;
import com.upt.lp.objetosperdidos.mapper.UtilizadorMapper;
import com.upt.lp.objetosperdidos.repository.ChatRepository;
import com.upt.lp.objetosperdidos.repository.DenunciaRepository;
import com.upt.lp.objetosperdidos.repository.UtilizadorRepository;

/**
 * Serviço de negócio responsável pela criação, consulta e resolução de denúncias,
 * bem como pela aplicação de sanções de banimento a utilizadores.
 */
@Service
public class DenunciaService {

	/**
     * Número de denúncias aceites a partir do qual o utilizador denunciado é banido automaticamente.
     */
    private static final int LIMITE_DENUNCIAS_BAN = 5;

    private final DenunciaRepository denunciaRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final ChatRepository chatRepository;
    private final UtilizadorService utilizadorService;
    private final AnuncioService anuncioService;
    
    /**
     * Constrói uma instância de {@code DenunciaService} com as dependências necessárias.
     *
     * @param denunciaRepository repositório de acesso a denúncias
     * @param utilizadorRepository repositório de acesso a utilizadores
     * @param chatRepository repositório de acesso a chats
     * @param utilizadorService serviço de validação e consulta de utilizadores
     * @param anuncioService serviço de gestão de anúncios para remoção lógica em caso de banimento
     */
    public DenunciaService(
            DenunciaRepository denunciaRepository,
            UtilizadorRepository utilizadorRepository,
            ChatRepository chatRepository,
            UtilizadorService utilizadorService,
            AnuncioService anuncioService) {
        this.denunciaRepository = denunciaRepository;
        this.utilizadorRepository = utilizadorRepository;
        this.chatRepository = chatRepository;
        this.utilizadorService = utilizadorService;
        this.anuncioService = anuncioService;
    }

    /**
     * Cria uma nova denúncia num chat após validar que o denunciante está ativo, pertence ao chat,
     * não denuncia o mesmo chat mais do que uma vez e identifica o outro participante como denunciado.
     *
     * @param dto dados da denúncia a registar
     * @return representação {@link DenunciaDTO} da denúncia guardada
     */
    @Transactional
    public DenunciaDTO criarDenuncia(CriarDenunciaDTO dto) {
     	
        Utilizador denunciante = utilizadorService.getAtivo(dto.idDenunciante());       
        Chat chat = chatRepository.findById(dto.idChat())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat não encontrado."));
        
        if(!chat.pertenceAoChat(denunciante)) {
        	throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não pertences a este chat.");
        }
        
        if (denunciaRepository.existsByDenunciante_IdUtilizadorAndChat_IdChat(dto.idDenunciante(), dto.idChat())) {
        	throw new ResponseStatusException(HttpStatus.CONFLICT,"Já existe uma denúncia deste utilizador neste chat.");
        }
      
        Utilizador denunciado = chat.getUtilizador().stream()
        		.filter(u -> u.getIdUtilizador() != denunciante.getIdUtilizador())
        		.findFirst()
        		.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não podes denunciar-te a ti próprio."));

        Denuncia guardada = denunciaRepository.save(DenunciaMapper.toEntity(dto, denunciante, denunciado, chat));
        return DenunciaMapper.toDTO(guardada);
    }
    
    /**
     * Consulta uma denúncia pelo seu identificador, exigindo privilégios de gestor.
     *
     * @param idDenuncia identificador da denúncia
     * @param gestorId identificador do gestor que efetua a consulta
     * @return representação {@link DenunciaDTO} da denúncia encontrada
     */
    @Transactional(readOnly = true)
    public DenunciaDTO obterPorId(int idDenuncia, int gestorId) {
        utilizadorService.exigirGestor(gestorId);
        Denuncia d = denunciaRepository.findById(idDenuncia)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Denúncia não encontrada."));
        return DenunciaMapper.toDTO(d);
    }
    
    /**
     * Lista todas as denúncias registadas, exigindo privilégios de gestor.
     *
     * @param gestorId identificador do gestor que efetua a listagem
     * @return lista de todas as denúncias em formato {@link DenunciaDTO}
     */
    @Transactional
    public List<DenunciaDTO> listarTodas(int gestorId) {
        utilizadorService.exigirGestor(gestorId);
    	return denunciaRepository.findAll().stream().map(DenunciaMapper::toDTO).toList();
    }

    /**
     * Lista todas as denúncias no estado {@code PENDENTE}, exigindo privilégios de gestor.
     *
     * @param gestorId identificador do gestor que efetua a consulta
     * @return lista de denúncias pendentes em formato {@link DenunciaDTO}
     */
    @Transactional
    public List<DenunciaDTO> listarPendentes(int gestorId) {
        utilizadorService.exigirGestor(gestorId);
    	return denunciaRepository.findByEstado(Estado.PENDENTE).stream().map(DenunciaMapper::toDTO).toList();
    }

    /**
     * Lista os chats com denúncias pendentes elegíveis para análise do gestor.
     *
     * @param gestorId identificador do gestor que efetua a consulta
     * @return lista de chats em formato {@link ChatDTO}
     */
    @Transactional(readOnly = true)
    public List<ChatDTO> listarChatsDenunciadosPendentesDTO(int gestorId){
    	utilizadorService.exigirGestor(gestorId);
    	return denunciaRepository.findChatsComDenunciasElegiveisParaGestor(Estado.PENDENTE).stream().map(ChatMapper::toDTO).toList();
    }

    /**
     * Resolve uma denúncia pendente para {@code ACEITE} ou {@code DESCARTADO} e, caso o estado seja
     * {@code ACEITE} e o denunciado atinja o limite de denúncias aceites, executa o banimento automático.
     *
     * @param idDenuncia identificador da denúncia a resolver
     * @param gestorId identificador do gestor que resolve a denúncia
     * @param novoEstado novo estado a atribuir à denúncia
     * @return representação atualizada da denúncia em formato {@link DenunciaDTO}
     */
    @Transactional
    public DenunciaDTO resolverDenunciaDTO(int idDenuncia, int gestorId, Estado novoEstado) {
        utilizadorService.exigirGestor(gestorId);
        if (novoEstado != Estado.ACEITE && novoEstado != Estado.DESCARTADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O estado tem de ser ACEITE ou DESCARTADO.");
        }

        Denuncia denuncia = denunciaRepository.findById(idDenuncia)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Denúncia não encontrada."));
        if (denuncia.getEstado() != Estado.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta denúncia já foi resolvida.");
        }

        denuncia.setEstado(novoEstado);
        Denuncia guardada = denunciaRepository.saveAndFlush(denuncia);

        if (novoEstado == Estado.ACEITE) {
            Utilizador denunciado = denuncia.getDenunciado();
            long totalAceites = denunciaRepository.countByDenunciado_IdUtilizadorAndEstado(
                    denunciado.getIdUtilizador(), Estado.ACEITE);
            if (totalAceites >= LIMITE_DENUNCIAS_BAN && denunciado.getTipo() != TipoUtilizador.BANIDO) {
                executarBanimento(denunciado);
            }
        }
        return DenunciaMapper.toDTO(guardada);
    }

    /**
     * Bane diretamente um utilizador ativo (não gestor e ainda não banido), exigindo privilégios de gestor.
     *
     * @param idUtilizador identificador do utilizador a banir
     * @param gestorId identificador do gestor que executa o banimento
     * @return dados atualizados do utilizador banido em formato {@link UtilizadorDTO}
     */
    @Transactional
    public UtilizadorDTO banirUtilizadorDiretamenteDTO(int idUtilizador, int gestorId) {
        utilizadorService.exigirGestor(gestorId);
    	Utilizador utilizador = utilizadorRepository.findById(idUtilizador)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilizador não encontrado."));

        if (utilizador.getTipo() == TipoUtilizador.BANIDO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este utilizador já se encontra banido.");
        }
        
        if (utilizador.getTipo() == TipoUtilizador.GESTOR) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível banir um gestor.");
        }
        executarBanimento(utilizador);
        return UtilizadorMapper.toDTO(utilizador);
    }
    
    /**
     * Marca o utilizador como {@code BANIDO}, aceita as suas denúncias pendentes e apaga logicamente
     * os anúncios associados ao mesmo.
     *
     * @param utilizador entidade {@link Utilizador} a banir
     */
    @Transactional
    private void executarBanimento(Utilizador utilizador) {
        utilizador.setTipo(TipoUtilizador.BANIDO);
        utilizadorRepository.save(utilizador);

        List<Denuncia> pendentes = denunciaRepository.findByDenunciado_IdUtilizadorAndEstado(
                utilizador.getIdUtilizador(), Estado.PENDENTE);
        for (Denuncia d : pendentes) {
            d.setEstado(Estado.ACEITE);
        }

        anuncioService.apagarAnunciosDoUtilizador(utilizador.getIdUtilizador());
    }
}