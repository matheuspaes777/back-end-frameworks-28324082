package br.com.ung.chamados.exception;

public class ChamadoNaoEncontradoException extends RuntimeException {

    public ChamadoNaoEncontradoException(Long id) {
        super("Chamado não encontrado: id " + id);
    }
}
