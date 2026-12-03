package br.com.ung.chamados.service;

import br.com.ung.chamados.domain.Chamado;
import br.com.ung.chamados.domain.PrioridadeChamado;
import br.com.ung.chamados.domain.StatusChamado;
import br.com.ung.chamados.dto.ChamadoRequest;
import br.com.ung.chamados.dto.ChamadoResponse;
import br.com.ung.chamados.dto.PageResponse;
import br.com.ung.chamados.exception.ChamadoNaoEncontradoException;
import br.com.ung.chamados.repository.ChamadoRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChamadoService {

    private final ChamadoRepository repository;

    public ChamadoService(ChamadoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ChamadoResponse> listar(StatusChamado status, PrioridadeChamado prioridade, Pageable pageable) {
        Specification<Chamado> filtro = (raiz, consulta, cb) -> cb.conjunction();
        if (status != null) {
            filtro = filtro.and((raiz, consulta, cb) -> cb.equal(raiz.get("status"), status));
        }
        if (prioridade != null) {
            filtro = filtro.and((raiz, consulta, cb) -> cb.equal(raiz.get("prioridade"), prioridade));
        }
        return PageResponse.from(repository.findAll(filtro, pageable).map(ChamadoResponse::from));
    }

    @Transactional(readOnly = true)
    public ChamadoResponse buscarPorId(Long id) {
        return ChamadoResponse.from(buscarEntidade(id));
    }

    @Transactional
    public ChamadoResponse criar(ChamadoRequest request) {
        // Todo chamado novo nasce como ABERTO; o status não vem do cliente.
        Chamado chamado = new Chamado(request.titulo(), request.descricao(), StatusChamado.ABERTO, request.prioridade());
        return ChamadoResponse.from(repository.save(chamado));
    }

    @Transactional
    public ChamadoResponse atualizar(Long id, ChamadoRequest request) {
        // O status não é alterado pelo PUT; ele tem seu próprio fluxo.
        Chamado chamado = buscarEntidade(id);
        chamado.setTitulo(request.titulo());
        chamado.setDescricao(request.descricao());
        chamado.setPrioridade(request.prioridade());
        return ChamadoResponse.from(chamado);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    private Chamado buscarEntidade(Long id) {
        return repository.findById(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));
    }
}
