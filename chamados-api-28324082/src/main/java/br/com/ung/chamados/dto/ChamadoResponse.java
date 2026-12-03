package br.com.ung.chamados.dto;

import br.com.ung.chamados.domain.Chamado;
import br.com.ung.chamados.domain.PrioridadeChamado;
import br.com.ung.chamados.domain.StatusChamado;

import java.time.LocalDateTime;

public record ChamadoResponse(
        Long id,
        String titulo,
        String descricao,
        StatusChamado status,
        PrioridadeChamado prioridade,
        LocalDateTime dataCriacao
) {
    public static ChamadoResponse from(Chamado chamado) {
        return new ChamadoResponse(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getDescricao(),
                chamado.getStatus(),
                chamado.getPrioridade(),
                chamado.getDataCriacao()
        );
    }
}
