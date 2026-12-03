package br.com.ung.chamados.service;

import br.com.ung.chamados.domain.Chamado;
import br.com.ung.chamados.domain.StatusChamado;
import br.com.ung.chamados.dto.ChamadoRequest;
import br.com.ung.chamados.dto.ChamadoResponse;
import br.com.ung.chamados.repository.ChamadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChamadoService {

    private final ChamadoRepository repository;

    public ChamadoService(ChamadoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> listar() {
        return repository.findAll().stream().map(ChamadoResponse::from).toList();
    }

    @Transactional
    public ChamadoResponse criar(ChamadoRequest request) {
        // Todo chamado novo nasce como ABERTO.
        Chamado chamado = new Chamado(request.titulo(), request.descricao(), StatusChamado.ABERTO, request.prioridade());
        return ChamadoResponse.from(repository.save(chamado));
    }
}
