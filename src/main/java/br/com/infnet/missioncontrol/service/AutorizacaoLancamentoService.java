package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.CondicoesClimaticas;
import org.springframework.stereotype.Service;

@Service
public class AutorizacaoLancamentoService {
    private ClimaClient client;
    public AutorizacaoLancamentoService(ClimaClient client) {
        this.client = client;
    }

    public boolean podeAutorizar() {
        CondicoesClimaticas condicoesClimaticas = client.consultarClima();
        return condicoesClimaticas.velocidadeDoVento() < 35 && condicoesClimaticas.precipitacao() == 0;
    }
}
/*
 TEr Duas classes : 1 Fake que só será usada em TESTE
                    1 Real

    OpenMEteoClient -> Real
    FakeClient -> Falsa

 */
