package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.NoSuchElementException;

@Service
public class AvaliacaoMissaoService {

    private final MissaoService missaoService;

    public AvaliacaoMissaoService(MissaoService missaoService) {
        this.missaoService = missaoService;
    }

    public AvaliacaoMissaoResponse avaliar(Long missaoId) {
        if (missaoId == null || missaoId <= 0) {
            throw new IllegalArgumentException("O ID da missão deve ser positivo");
        }

        // Nos testes unitários deste service, buscarPeloId deve ser mockado com Mockito.
        Missao missao = missaoService.buscarPeloId(missaoId);
        if (missao == null) {
            throw new NoSuchElementException("Missão não encontrada");
        }

        if (missao.getStatus() != StatusMissao.PLANEJADA) {
            return resposta(missaoId, false, "A missão precisa estar planejada");
        }
        if (missao.getTripulantes() == null || missao.getTripulantes().isEmpty()) {
            return resposta(missaoId, false, "A missão precisa ter ao menos um tripulante");
        }
        if (missao.getAnoLancamento() == null
                || missao.getAnoLancamento() < Year.now().getValue()) {
            return resposta(missaoId, false, "O ano de lançamento não pode estar no passado");
        }

        return resposta(missaoId, true, "Missão pronta para lançamento");
    }

    private AvaliacaoMissaoResponse resposta(Long missaoId, boolean pronta, String mensagem) {
        return new AvaliacaoMissaoResponse(missaoId, pronta, mensagem);
    }
}
