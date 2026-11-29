package com.upt.lp.objetosperdidos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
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
import com.upt.lp.objetosperdidos.service.DenunciaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/denuncias")
public class DenunciaController {

    private final DenunciaService denunciaService;

    public DenunciaController(DenunciaService denunciaService) {
        this.denunciaService = denunciaService;
    }

    @PostMapping
    public ResponseEntity<DenunciaDTO> criarDenuncia(@Valid @RequestBody CriarDenunciaDTO dto) {
        DenunciaDTO criada = denunciaService.criarDenuncia(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @GetMapping
    public ResponseEntity<List<DenunciaDTO>> listarDenuncias() {
        return ResponseEntity.ok(denunciaService.listarTodas());
    }

    @GetMapping("/pendentes")
    public ResponseEntity<List<DenunciaDTO>> listarPendentes() {
        return ResponseEntity.ok(denunciaService.listarPendentes());
    }

    @GetMapping("/chats-pendentes")
    public ResponseEntity<List<ChatDTO>> listarChatsDenunciadosPendentes() {
        return ResponseEntity.ok(denunciaService.listarChatsDenunciadosPendentesDTO());
    }

    @PatchMapping("/{idDenuncia}/resolver")
    public ResponseEntity<DenunciaDTO> resolverDenuncia(
            @PathVariable int idDenuncia,
            @RequestParam int opcao) {
        DenunciaDTO resolvida = denunciaService.resolverDenunciaDTO(idDenuncia, opcao);
        return ResponseEntity.ok(resolvida);
    }

    @PatchMapping("/utilizadores/{idUtilizador}/banir")
    public ResponseEntity<UtilizadorDTO> banirUtilizadorDiretamente(@PathVariable int idUtilizador) {
        UtilizadorDTO banido = denunciaService.banirUtilizadorDiretamenteDTO(idUtilizador);
        return ResponseEntity.ok(banido);
    }
}