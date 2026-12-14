package br.com.infnet.missioncontrol.model;

public record AutorizacaoLancamentoResponse(
        Long missaoId,
        boolean autorizado,
        String mensagem
) {
}
