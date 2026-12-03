package br.com.ung.chamados.dto;

import br.com.ung.chamados.domain.PrioridadeChamado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChamadoRequest(
        @NotBlank(message = "titulo é obrigatório")
        @Size(max = 120, message = "titulo deve ter no máximo 120 caracteres")
        String titulo,

        @Size(max = 1000, message = "descricao deve ter no máximo 1000 caracteres")
        String descricao,

        @NotNull(message = "prioridade é obrigatória")
        PrioridadeChamado prioridade
) {
}
