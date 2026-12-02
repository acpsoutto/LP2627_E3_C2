package com.upt.lp.objetosperdidos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.upt.lp.objetosperdidos.dto.ChatDTO;
import com.upt.lp.objetosperdidos.dto.CriarDenunciaDTO;
import com.upt.lp.objetosperdidos.dto.DenunciaDTO;
import com.upt.lp.objetosperdidos.dto.UtilizadorDTO;
import com.upt.lp.objetosperdidos.entity.Estado;
import com.upt.lp.objetosperdidos.service.DenunciaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;


/**
 * Controlador REST responsável pela gestão de denúncias, consulta de chats 
 * sinalizados e ban de utilizadores no sistema de objetos perdidos.
 */
@RestController
@RequestMapping("/api/denuncias")
@Tag(name = "Denúncias", description = "Submissão de denúncias, revisão de chats pelo gestor e banimento")
public class DenunciaController {

    private final DenunciaService denunciaService;
    
    
    /**
     * Cria uma nova instância de {@code DenunciaController} com o serviço de denuncias
     * @param denunciaService serviço que implementa as regras de negócio de denuncias
     */
    public DenunciaController(DenunciaService denunciaService) {
        this.denunciaService = denunciaService;
    }
    
    /**
     * Regista uma nova denuncia associada a um chat existente.
     * @param dto dados da denuncia a criar({@code idDenunciante}, {@code idChat} e motivo)
     * @return resposta HTTP {@code 201 Created} com o cabeçalho {@code Location} e os dados da denuncia criada
     */
    @Operation(summary = "Denunciar o outro participante de um chat",
            description = "Exige idDenunciante, idChat e motivo. Cada utilizador só pode denunciar o mesmo chat uma vez.")
        @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Denúncia registada com sucesso",
                headers = @Header(name = "Location", description = "URI da denúncia criada", schema = @Schema(type = "string")),
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = DenunciaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou em falta",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Denunciante não pertence ao chat ou está banido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Chat ou utilizador não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "409", description = "Já denunciou este utilizador neste chat",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    @PostMapping
    public ResponseEntity<DenunciaDTO> criarDenuncia(@Valid @RequestBody CriarDenunciaDTO dto) {
        DenunciaDTO criada = denunciaService.criarDenuncia(dto);
        URI location = URI.create("/api/denuncias/" + criada.idDenuncia());
        return ResponseEntity.created(location).body(criada);
    }
    
    
    /**
     * Obtem os detalhes de uma denuncia específica através do seu identificador
     * @param idDenuncia identificador da denuncia a consultar
     * @param gestorId identificador do gestor que efetua a consulta
     * @return representacao{@link DenunciaDTO} da denuncia encontrada
     */
    @Operation(summary = "Obter denúncia por ID (gestor)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Denúncia encontrada",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DenunciaDTO.class))),
        @ApiResponse(responseCode = "403", description = "Acesso restrito a gestores",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "404", description = "Denúncia ou gestor não encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    @GetMapping("/{idDenuncia}")
    public DenunciaDTO obterPorId(@PathVariable int idDenuncia, @Parameter(description = "ID do gestor") @RequestParam int gestorId) {
    	return denunciaService.obterPorId(idDenuncia, gestorId);
    }
    
    /**
     * Lista todas as denuncias registadas no sistema.
     * 
     * @param gestorId identificador do gestor que efetua a listagem
     * @return lista de todas as denuncias em formato{@link DenunciaDTO}
     */
    @Operation(summary = "Listar todas as denúncias (gestor)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de denúncias",
            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = DenunciaDTO.class)))),
        @ApiResponse(responseCode = "403", description = "Acesso restrito a gestores",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "404", description = "Gestor não encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    @GetMapping
    public List<DenunciaDTO> listarDenuncias(@Parameter(description = "ID do gestor") @RequestParam int gestorId) {
        return denunciaService.listarTodas(gestorId);
    }
    
    /**
     * Lista as denuncias que se encontram no estado{@code PENDENTE}.
     * 
     * @param gestorId identificador do gestor que efetua a consulta
     * @return lista de denuncias pendentes em formato {@link DenunciaDTO}
     */
    @Operation(summary = "Listar denúncias pendentes (gestor)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de denúncias pendentes",
            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = DenunciaDTO.class)))),
        @ApiResponse(responseCode = "403", description = "Acesso restrito a gestores",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "404", description = "Gestor não encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    @GetMapping("/pendentes")
    public List<DenunciaDTO> listarPendentes(@Parameter(description = "ID do gestor") @RequestParam int gestorId) {
        return denunciaService.listarPendentes(gestorId);
    }
    
    
    /**
     * Lista os chats associados a utilizadores que atingiram o limiar de denuncias para analise.
     * @param gestorId gestorId identificador do gestor que consulta os chats
     * @return lista de chats elegiveis em formato {@link ChatDTO}
     */
    @Operation(summary = "Listar chats de utilizadores com 3 ou mais denúncias")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de chats elegíveis para análise do gestor",
            content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ChatDTO.class)))),
        @ApiResponse(responseCode = "403", description = "Acesso restrito a gestores",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "404", description = "Gestor não encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    @GetMapping("/chats-pendentes")
    public List<ChatDTO> listarChatsDenunciadosPendentes(@Parameter(description = "ID do gestor") @RequestParam int gestorId) {
        return denunciaService.listarChatsDenunciadosPendentesDTO(gestorId);
    }

    
    /**
     * Resolve uma denuncia pendente alterando o seu estado para {@code ACEITE} ou {@code DESCARTADO}.
     * 
     * @param idDenuncia idDenuncia identificador do gestor que resolve a denuncia
     * @param gestorId identificador do gestor que resolve a denuncia
     * @param estado novo estado a aplicar à denuncia ({@code ACEITE} ou {@code DESCARTADO})
     * @return representacao atualizada de denuncia em formato {@link DenunciaDTO}
     */
    @Operation(summary = "Resolver uma denúncia pendente",
            description = "Altera o estado para ACEITE ou DESCARTADO. Ao atingir 5 denúncias ACEITE, o denunciado é banido automaticamente e os seus anúncios são apagados logicamente.")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Denúncia resolvida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = DenunciaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Estado inválido (use ACEITE ou DESCARTADO)",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Acesso restrito a gestores",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Denúncia ou gestor não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "409", description = "Denúncia já foi resolvida",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
        })
    @PatchMapping("/{idDenuncia}/resolver")
    public DenunciaDTO resolverDenuncia(
            @PathVariable int idDenuncia,
            @Parameter(description = "ID do gestor") @RequestParam int gestorId,
            @Parameter(description = "ACEITE ou DESCARTADO") @RequestParam Estado estado) {
        return denunciaService.resolverDenunciaDTO(idDenuncia, gestorId, estado);
    }

    /**
     * Bane diretamente um utilizador e aplica as respetivas consequencias nas denuncias.
     * 
     * @param idUtilizador identificador do utilizador a banir
     * @param gestorId identificador do gestor que executa o ban
     * @return dados atualizados de utilizador banido em formato {@link UtilizadorDTO}
     */
    @Operation(summary = "Banir utilizador diretamente",
            description = "Muda o tipo do utilizador para BANIDO, marca as suas denúncias pendentes como ACEITE e apaga logicamente os seus anúncios.")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilizador banido com sucesso",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = UtilizadorDTO.class))),
            @ApiResponse(responseCode = "400", description = "Tentativa de banir um gestor",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Acesso restrito a gestores",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Utilizador ou gestor não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "409", description = "Utilizador já se encontra banido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
        })
    @PatchMapping("/utilizadores/{idUtilizador}/banir")
    public UtilizadorDTO banirUtilizadorDiretamente(@PathVariable int idUtilizador, @Parameter(description = "ID do gestor") @RequestParam int gestorId) {
        return denunciaService.banirUtilizadorDiretamenteDTO(idUtilizador, gestorId);
    }
}