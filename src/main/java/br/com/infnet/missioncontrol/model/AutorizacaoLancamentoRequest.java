package br.com.infnet.missioncontrol.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AutorizacaoLancamentoRequest(
        @NotNull(message = "A missão deve ser informada")
        @Positive(message = "O identificador deve ser positivo")
        Long missaoId
) {
}
