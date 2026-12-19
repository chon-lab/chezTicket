package com.chezticket.catalogo.evento.adapter.out.sessao;

import com.chezticket.catalogo.evento.application.port.out.SincronizarSessoesDoEventoPort;
import com.chezticket.catalogo.sessao.application.port.in.FiltroSessoes;
import com.chezticket.catalogo.sessao.application.port.out.SessaoRepositorio;
import com.chezticket.catalogo.sessao.domain.Sessao;
import com.chezticket.catalogo.sessao.domain.StatusSessao;
import org.springframework.stereotype.Component;

/**
 * Adaptador de saída que liga o módulo de eventos ao módulo de sessão, reusando a porta
 * pública {@link SessaoRepositorio}. Único ponto de acoplamento entre os dois módulos.
 */
@Component
class SincronizarSessoesDoEventoAdapter implements SincronizarSessoesDoEventoPort {

    private final SessaoRepositorio sessoes;

    SincronizarSessoesDoEventoAdapter(SessaoRepositorio sessoes) {
        this.sessoes = sessoes;
    }

    @Override
    public void cancelarSessoesDoEvento(Long eventoId) {
        for (Sessao sessao : sessoes.buscar(new FiltroSessoes(eventoId, null))) {
            if (sessao.status() == StatusSessao.AGENDADA || sessao.status() == StatusSessao.EM_ANDAMENTO) {
                sessao.cancelar();
                sessoes.salvar(sessao);
            }
        }
    }
}
