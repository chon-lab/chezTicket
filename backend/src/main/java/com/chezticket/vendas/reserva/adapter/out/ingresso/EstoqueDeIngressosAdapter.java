package com.chezticket.vendas.reserva.adapter.out.ingresso;

import com.chezticket.catalogo.evento.application.port.out.EventoRepositorio;
import com.chezticket.catalogo.evento.domain.StatusEvento;
import com.chezticket.catalogo.ingresso.application.port.out.TipoIngressoRepositorio;
import com.chezticket.catalogo.ingresso.domain.TipoIngresso;
import com.chezticket.catalogo.ingresso.domain.exception.TipoIngressoNaoEncontradoException;
import com.chezticket.catalogo.sessao.application.port.out.SessaoRepositorio;
import com.chezticket.catalogo.sessao.domain.Sessao;
import com.chezticket.vendas.reserva.application.port.out.GerenciarEstoqueDeIngressosPort;
import com.chezticket.vendas.reserva.domain.exception.ReservaInvalidaException;
import org.springframework.stereotype.Component;

/**
 * Adaptador de saída que liga o módulo de reserva ao módulo de tipo de ingresso, reusando a porta
 * pública {@link TipoIngressoRepositorio}. Também confere, via {@link SessaoRepositorio} e
 * {@link EventoRepositorio}, que o evento da sessão ainda está aberto para venda antes de
 * reservar unidades.
 */
@Component
class EstoqueDeIngressosAdapter implements GerenciarEstoqueDeIngressosPort {

    private final TipoIngressoRepositorio tiposIngresso;
    private final SessaoRepositorio sessoes;
    private final EventoRepositorio eventos;

    EstoqueDeIngressosAdapter(TipoIngressoRepositorio tiposIngresso, SessaoRepositorio sessoes,
            EventoRepositorio eventos) {
        this.tiposIngresso = tiposIngresso;
        this.sessoes = sessoes;
        this.eventos = eventos;
    }

    @Override
    public void reservarUnidades(Long tipoIngressoId, int quantidade) {
        TipoIngresso tipoIngresso = carregar(tipoIngressoId);
        exigirEventoDisponivelParaVenda(tipoIngresso.sessaoId());
        tipoIngresso.reservarUnidades(quantidade);
        tiposIngresso.salvar(tipoIngresso);
    }

    @Override
    public void liberarUnidades(Long tipoIngressoId, int quantidade) {
        TipoIngresso tipoIngresso = carregar(tipoIngressoId);
        tipoIngresso.liberarUnidades(quantidade);
        tiposIngresso.salvar(tipoIngresso);
    }

    private TipoIngresso carregar(Long tipoIngressoId) {
        return tiposIngresso.buscarPorId(tipoIngressoId)
                .orElseThrow(() -> new TipoIngressoNaoEncontradoException(tipoIngressoId));
    }

    private void exigirEventoDisponivelParaVenda(Long sessaoId) {
        Sessao sessao = sessoes.buscarPorId(sessaoId)
                .orElseThrow(() -> new ReservaInvalidaException("Sessão inexistente: " + sessaoId + "."));
        StatusEvento status = eventos.buscarPorId(sessao.eventoId())
                .orElseThrow(() -> new ReservaInvalidaException("Evento inexistente: " + sessao.eventoId() + "."))
                .status();
        if (status != StatusEvento.PUBLICADO && status != StatusEvento.ESGOTADO) {
            throw new ReservaInvalidaException("O evento não está mais disponível para venda de ingressos.");
        }
    }
}
