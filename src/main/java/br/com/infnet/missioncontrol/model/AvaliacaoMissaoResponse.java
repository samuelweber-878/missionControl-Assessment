package br.com.infnet.missioncontrol.model;

public record AvaliacaoMissaoResponse(
        Long missaoId,
        boolean prontaParaLancamento,
        String mensagem
) {
}
