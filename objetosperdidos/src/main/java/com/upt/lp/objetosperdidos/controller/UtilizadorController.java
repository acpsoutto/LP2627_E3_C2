package com.upt.lp.objetosperdidos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.upt.lp.objetosperdidos.dto.UtilizadorDTO;
import com.upt.lp.objetosperdidos.dto.UtilizadorDadosDTO;
import com.upt.lp.objetosperdidos.dto.UtilizadorLoginDTO;
import com.upt.lp.objetosperdidos.entity.Utilizador;
import com.upt.lp.objetosperdidos.mapper.UtilizadorMapper;
import com.upt.lp.objetosperdidos.service.UtilizadorService;

@RestController
@RequestMapping("/api/utilizadores")
@Tag(name = "Utilizadores", description = "Registo, autenticação e gestão de utilizadores")
public class UtilizadorController {

    private final UtilizadorService utilizadorService;

    public UtilizadorController(UtilizadorService utilizadorService) {
        this.utilizadorService = utilizadorService;
    }
    
    @Operation(summary = "Lista todos os utilizadores")
    @GetMapping
    public List<UtilizadorDTO> getAll() {
        return utilizadorService.getAllUtilizadores()
                .stream()
                .map(UtilizadorMapper::toDTO)
                .toList();
    }

    @Operation(summary = "Obtém um utilizador pelo ID")
    @GetMapping("/{id}")
    public UtilizadorDTO getById(@Parameter(description = "ID do utilizador") @PathVariable Integer id) {
        return UtilizadorMapper.toDTO(utilizadorService.getUtilizador(id));
    }
    @Operation(summary = "Regista um novo utilizador",
            description = "O tipo é sempre NORMAL. Devolve 409 se o email já existir.")
 
    @PostMapping
    public ResponseEntity<UtilizadorDTO> registrar(@RequestBody UtilizadorDadosDTO dados) {
        Utilizador criado = utilizadorService.registrar(dados);
        URI location = URI.create("/api/utilizadores/" + criado.getIdUtilizador());
        return ResponseEntity.created(location).body(UtilizadorMapper.toDTO(criado));
    }
    
    @Operation(summary = "Autentica um utilizador",
            description = "Devolve 401 se as credenciais forem inválidas e 403 se a conta estiver banida.")
 
    @PostMapping("/login")
    public UtilizadorDTO login(@RequestBody UtilizadorLoginDTO credenciais) {
        return UtilizadorMapper.toDTO(
                utilizadorService.autenticar(credenciais.email(), credenciais.password()));
    }
    
    @Operation(summary = "Atualiza os dados pessoais",
            description = "Os campos vazios não são alterados.")
    @PutMapping("/{id}")
    public UtilizadorDTO atualizar(@PathVariable Integer id,
                                   @RequestBody UtilizadorDadosDTO dados) {
        return UtilizadorMapper.toDTO(utilizadorService.atualizarDadosPessoais(id, dados));
    }
    
    @Operation(summary = "Apaga um utilizador",
            description = "Devolve 409 se tiver anúncios ou chats associados.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    
    public void delete(
            @Parameter(description = "ID do utilizador") @PathVariable Integer id) {
        utilizadorService.deleteUtilizador(id);
    }
}