package com.upt.lp.objetosperdidos.controller;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.upt.lp.objetosperdidos.dto.UtilizadorDTO;
import com.upt.lp.objetosperdidos.dto.UtilizadorDadosDTO;
import com.upt.lp.objetosperdidos.dto.UtilizadorLoginDTO;
import com.upt.lp.objetosperdidos.entity.Utilizador;
import com.upt.lp.objetosperdidos.mapper.UtilizadorMapper;
import com.upt.lp.objetosperdidos.service.UtilizadorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/utilizadores")
@Tag(name = "Utilizadores", description = "Registo, autenticação e gestão de utilizadores")
public class UtilizadorController {
	
    /** Serviço com a lógica de negócio relativa aos utilizadores. */
    private final UtilizadorService utilizadorService;

    /**
     * Construtor com injeção de dependências.
     *
     * @param utilizadorService serviço responsável pela lógica de negócio dos utilizadores
     */
    public UtilizadorController(UtilizadorService utilizadorService) {
        this.utilizadorService = utilizadorService;
    }
    
    /**
     * Devolve a lista de todos os utilizadores registados.
     * 
     * <p>
     * Cada entidade (Utilizador) é convertida para (UtilizadorDTO)
     * através do (UtilizadorMapper), evitando expor dados internos (como a password).
     *
     * @return lista de utilizadores no formato DTO (vazia se não existirem utilizadores)
     */
    @Operation(summary = "Listar todos os utilizadores")
    @ApiResponse(responseCode = "200", description = "Lista de utilizadores",
        content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = UtilizadorDTO.class))))
    @GetMapping
    public List<UtilizadorDTO> getAll() {
        return utilizadorService.getAllUtilizadores()
                .stream()
                .map(UtilizadorMapper::toDTO)
                .toList();
    }

    /**
     * Procura um utilizador pelo seu identificador.
     *
     * @param id identificador único do utilizador
     * @return o utilizador encontrado, no formato DTO
     * @throws RuntimeException se não existir nenhum utilizador com o ID indicado
     *                          (resulta numa resposta HTTP 404)
     */
    @Operation(summary = "Procura um utilizador pelo ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Utilizador encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UtilizadorDTO.class))),
        @ApiResponse(responseCode = "404", description = "Utilizador não encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    @GetMapping("/{id}")
    public UtilizadorDTO getById(@Parameter(description = "ID do utilizador") @PathVariable Integer id) {
        return UtilizadorMapper.toDTO(utilizadorService.getUtilizador(id));
    }
    /**
     * Registra um novo Utilizador com conta do tipo NORMAL.
     * 
     * @param dados dados de registro (nome, email e password)
     * @return reposta HTTP 201 com o utilizador criado no corpo.
     * @throws RuntimeException se os dados forem inválidos (HTTP 400) ou se o email
     * já estiver registado (HTTP 409)
     */
    @Operation(summary = "Registra um novo utilizador",
    		description = "Cria uma conta NORMAL. Exige nome, email válido e único, e password com pelo menos 1 maiúscula e 1 carácter especial (encriptada com BCrypt).")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Utilizador registado com sucesso",
            headers = @Header(name = "Location", description = "URI do utilizador criado", schema = @Schema(type = "string")),
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UtilizadorDTO.class))),
        @ApiResponse(responseCode = "400", description = "Dados em falta, email invalido ou password fraca",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "409", description = "Email já registado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    @PostMapping
    public ResponseEntity<UtilizadorDTO> registrar(@RequestBody UtilizadorDadosDTO dados) {
        Utilizador criado = utilizadorService.registrar(dados);
        URI location = URI.create("/api/utilizadores/" + criado.getIdUtilizador());
        return ResponseEntity.created(location).body(UtilizadorMapper.toDTO(criado));
    }
    
    /**
     * Autentica um utilizador através do email e da password.
     * <p>
     * Contas com estado BANIDO são bloqueadas e as tentativas de login falhadas
     * são registadas (até um máximo de 3).
     *
     * @param credenciais com o email e a password do utilizador
     * @return o utilizador autenticado, no formato DTO
     * @throws RuntimeException se o email ou a password estiverem em falta (HTTP 400),
     *                          se as credenciais forem inválidas (HTTP 401)
     *                          ou se a conta estiver banida (HTTP 403)
     */
    
    
    @Operation(summary = "Login de um utilizador",
    		description = "Valida email e password. Bloqueia contas BANIDO e registra 3 tentativas falhadas.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login efetuado com sucesso",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UtilizadorDTO.class))),
        @ApiResponse(responseCode = "400", description = "Email ou password em falta",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Conta banida",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    @PostMapping("/login")
    public UtilizadorDTO login(@RequestBody UtilizadorLoginDTO credenciais) {
        return UtilizadorMapper.toDTO(
                utilizadorService.autenticar(credenciais.email(), credenciais.password()));
    }
    
    /**
     * Atualiza os dados pessoais de um utilizador ativo.
     * <p>
     * Apenas os campos preenchidos (nome, email e/ou password) são alterados;
     * os restantes mantêm o valor atual.
     *
     * @param id    identificador do utilizador a atualizar
     * @param dados novos dados pessoais (campos não preenchidos são ignorados)
     * @return o utilizador com os dados atualizados, no formato DTO
     * @throws RuntimeException se os dados forem inválidos (HTTP 400), se o utilizador
     *                          estiver banido (HTTP 403), se não existir (HTTP 404)
     *                          ou se o novo email já estiver em uso (HTTP 409)
     */
    @Operation(summary = "Atualiza os dados pessoais do utilizador",
    		description = "Atualiza os campos preenchidos de um utilizador ativo (nome, email e/ou password).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dados atualizados",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UtilizadorDTO.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Utilizador banido",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "404", description = "Utilizador não encontrado",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "409", description = "Novo email já existente no sistema",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })@PutMapping("/{id}")
    public UtilizadorDTO atualizar(@PathVariable Integer id,
                                   @RequestBody UtilizadorDadosDTO dados) {
        return UtilizadorMapper.toDTO(utilizadorService.atualizarDadosPessoais(id, dados));
    }
}