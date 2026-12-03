package br.com.ung.chamados.service;

import br.com.ung.chamados.domain.Chamado;
import br.com.ung.chamados.domain.PrioridadeChamado;
import br.com.ung.chamados.domain.StatusChamado;
import br.com.ung.chamados.dto.ChamadoRequest;
import br.com.ung.chamados.dto.ChamadoResponse;
import br.com.ung.chamados.exception.ChamadoNaoEncontradoException;
import br.com.ung.chamados.repository.ChamadoRepository;
import br.com.ung.chamados.dto.PageResponse;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChamadoServiceTest {

    @Mock
    private ChamadoRepository repository;

    @InjectMocks
    private ChamadoService service;

    // ---------- listar ----------

    @Test
    @SuppressWarnings("unchecked")
    void listar_retornaPaginaConvertidaParaResponse() {
        Chamado chamado = chamado(1L, StatusChamado.ABERTO);
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(chamado), PageRequest.of(0, 10), 1));

        PageResponse<ChamadoResponse> resultado = service.listar(null, null, PageRequest.of(0, 10));

        assertThat(resultado.content()).hasSize(1);
        assertThat(resultado.content().get(0).titulo()).isEqualTo("Impressora");
        assertThat(resultado.totalElements()).isEqualTo(1);
    }

    @Test
    @SuppressWarnings("unchecked")
    void listar_quandoNaoHaChamados_retornaPaginaVazia() {
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(Page.empty());

        assertThat(service.listar(null, null, PageRequest.of(0, 10)).content()).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    void listar_comFiltros_consultaORepositorioComAPaginaSolicitada() {
        Pageable pageable = PageRequest.of(0, 5);
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(Page.empty());

        service.listar(StatusChamado.ABERTO, PrioridadeChamado.ALTA, pageable);

        verify(repository).findAll(any(Specification.class), eq(pageable));
    }

    // ---------- buscarPorId ----------

    @Test
    void buscarPorId_quandoExiste_retornaChamadoComTodosOsCampos() {
        when(repository.findById(1L)).thenReturn(Optional.of(chamado(1L, StatusChamado.EM_ANDAMENTO)));

        ChamadoResponse resposta = service.buscarPorId(1L);

        assertThat(resposta.id()).isEqualTo(1L);
        assertThat(resposta.titulo()).isEqualTo("Impressora");
        assertThat(resposta.descricao()).isEqualTo("Setor financeiro");
        assertThat(resposta.prioridade()).isEqualTo(PrioridadeChamado.MEDIA);
        assertThat(resposta.status()).isEqualTo(StatusChamado.EM_ANDAMENTO);
        assertThat(resposta.dataCriacao()).isNotNull();
    }

    @Test
    void buscarPorId_quandoNaoExiste_lancaExcecao() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(ChamadoNaoEncontradoException.class)
                .hasMessage("Chamado não encontrado: id 99");
    }

    // ---------- criar (regra: todo chamado novo nasce ABERTO) ----------

    @Test
    void criar_sempreDefineStatusAbertoIndependentementeDaEntrada() {
        when(repository.save(any(Chamado.class))).thenAnswer(inv -> inv.getArgument(0));

        ChamadoResponse resposta = service.criar(
                new ChamadoRequest("Impressora", "Sem conexão", PrioridadeChamado.ALTA));

        ArgumentCaptor<Chamado> captor = ArgumentCaptor.forClass(Chamado.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(StatusChamado.ABERTO);
        assertThat(captor.getValue().getDataCriacao()).isNotNull();
        assertThat(resposta.status()).isEqualTo(StatusChamado.ABERTO);
        assertThat(resposta.prioridade()).isEqualTo(PrioridadeChamado.ALTA);
    }

    @Test
    void criar_aceitaDescricaoNula() {
        when(repository.save(any(Chamado.class))).thenAnswer(inv -> inv.getArgument(0));

        ChamadoResponse resposta = service.criar(
                new ChamadoRequest("Mouse quebrado", null, PrioridadeChamado.BAIXA));

        assertThat(resposta.descricao()).isNull();
        assertThat(resposta.titulo()).isEqualTo("Mouse quebrado");
    }

    // ---------- atualizar (regra: PUT nunca altera o status) ----------

    @Test
    void atualizar_alteraCamposMasNaoOStatus() {
        Chamado existente = chamado(1L, StatusChamado.EM_ANDAMENTO);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        ChamadoResponse resposta = service.atualizar(1L,
                new ChamadoRequest("Novo titulo", "Nova descricao", PrioridadeChamado.BAIXA));

        assertThat(resposta.titulo()).isEqualTo("Novo titulo");
        assertThat(resposta.descricao()).isEqualTo("Nova descricao");
        assertThat(resposta.prioridade()).isEqualTo(PrioridadeChamado.BAIXA);
        assertThat(resposta.status()).isEqualTo(StatusChamado.EM_ANDAMENTO);
    }

    @Test
    void atualizar_preservaDataCriacao() {
        Chamado existente = chamado(1L, StatusChamado.ABERTO);
        var dataOriginal = existente.getDataCriacao();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        ChamadoResponse resposta = service.atualizar(1L,
                new ChamadoRequest("T", "D", PrioridadeChamado.ALTA));

        assertThat(resposta.dataCriacao()).isEqualTo(dataOriginal);
    }

    @Test
    void atualizar_quandoNaoExiste_lancaExcecaoSemSalvar() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.atualizar(5L,
                new ChamadoRequest("T", null, PrioridadeChamado.MEDIA)))
                .isInstanceOf(ChamadoNaoEncontradoException.class);
        verify(repository, never()).save(any());
    }

    // ---------- excluir ----------

    @Test
    void excluir_quandoExiste_removeORegistro() {
        Chamado existente = chamado(1L, StatusChamado.FECHADO);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.excluir(1L);

        verify(repository).delete(existente);
    }

    @Test
    void excluir_quandoNaoExiste_lancaExcecao() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.excluir(7L))
                .isInstanceOf(ChamadoNaoEncontradoException.class);
        verify(repository, never()).delete(any(Chamado.class));
    }

    // ---------- auxiliar ----------

    private static Chamado chamado(Long id, StatusChamado status) {
        Chamado chamado = new Chamado("Impressora", "Setor financeiro", status, PrioridadeChamado.MEDIA);
        try {
            var campoId = Chamado.class.getDeclaredField("id");
            campoId.setAccessible(true);
            campoId.set(chamado, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return chamado;
    }
}
