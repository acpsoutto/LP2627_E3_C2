package com.upt.lp.objetosperdidos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Request;
import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Response;
import com.upt.lp.objetosperdidos.dto.AnuncioDTO.Tipo;
import com.upt.lp.objetosperdidos.entity.Categoria;
import com.upt.lp.objetosperdidos.service.AnuncioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/anuncios")
public class AnuncioController {

	private final AnuncioService service;

	public AnuncioController(AnuncioService service) {
		this.service = service;
	}

	// GET /api/anuncios?tipo=ENCONTRADO&categoria=LIVROS&cor=azul&titulo=cad
	@GetMapping
	public List<Response> listar(@RequestParam(required = false) Tipo tipo,
			@RequestParam(required = false) Categoria categoria,
			@RequestParam(required = false) String cor,
			@RequestParam(required = false) String titulo) {
		return service.listar(tipo, categoria, cor, titulo);
	}

	@GetMapping("/{id}")
	public Response obter(@PathVariable int id) {
		return service.obter(id);
	}

	@PostMapping
	public ResponseEntity<Response> criar(@Valid @RequestBody Request r) {
		Response criado = service.criar(r);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(criado.id()).toUri();
		return ResponseEntity.created(location).body(criado);
	}

	@PutMapping("/{id}")
	public Response atualizar(@PathVariable int id, @Valid @RequestBody Request r) {
		return service.atualizar(id, r);
	}

	// DELETE /api/anuncios/5?utilizadorId=1
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void apagar(@PathVariable int id, @RequestParam int utilizadorId) {
		service.apagar(id, utilizadorId);
	}
}
