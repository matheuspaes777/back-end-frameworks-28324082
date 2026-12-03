package br.com.ung.chamados.controller;

import br.com.ung.chamados.domain.PrioridadeChamado;
import br.com.ung.chamados.domain.StatusChamado;
import br.com.ung.chamados.dto.ChamadoRequest;
import br.com.ung.chamados.dto.ChamadoResponse;
import br.com.ung.chamados.dto.PageResponse;
import br.com.ung.chamados.service.ChamadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Chamados", description = "Gestão de chamados – API v1")
@RestController
@RequestMapping("/api/v1/chamados")
public class ChamadoController {

    private final ChamadoService service;

    public ChamadoController(ChamadoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista chamados",
            description = "Filtros opcionais por status e prioridade. Paginação: page (começa em 0), size (máx. 100), sort (ex.: dataCriacao,desc).")
    public PageResponse<ChamadoResponse> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) PrioridadeChamado prioridade,
            Pageable pageable) {
        return service.listar(status, prioridade, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um chamado pelo id", description = "Retorna 404 se não existir.")
    public ChamadoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um chamado", description = "O status inicial é sempre ABERTO. Retorna 201 ou 400.")
    public ChamadoResponse criar(@Valid @RequestBody ChamadoRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza título, descrição e prioridade", description = "O status não é alterado. Retorna 200, 400 ou 404.")
    public ChamadoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ChamadoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um chamado", description = "Retorna 204 ou 404.")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
