package com.chezticket.catalogo.evento.application.port.out;

/**
 * Porta de saída: ao cancelar ou encerrar um evento, suas sessões agendadas/em andamento
 * precisam deixar de estar disponíveis para venda. A implementação faz a ponte com o
 * módulo de sessão.
 */
public interface SincronizarSessoesDoEventoPort {

    void cancelarSessoesDoEvento(Long eventoId);
}
