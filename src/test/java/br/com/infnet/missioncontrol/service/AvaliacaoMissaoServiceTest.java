package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AvaliacaoMissaoServiceTest {

    @Mock
    private MissaoService missaoService;

    @InjectMocks
    private AvaliacaoMissaoService service;

    @Test
    @DisplayName("Deve aprovar missão que possui status planejada, pelo menos um tripulante e ano igual ou posterior ao atual")
    void deveAprovarMissaoValida() {
        when(missaoService.buscarPeloId(1L)).
                thenReturn(criarMissao(anoAtual, StatusMissao.PLANEJADA, new ArrayList<>(List.of("Samuel"))));

        AvaliacaoMissaoResponse resposta = service.avaliar(1L);

        assertTrue(resposta.prontaParaLancamento());
        assertEquals("Missão pronta para lançamento", resposta.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @ParameterizedTest(name = "Status {0} não deve ser autorizado")
    @EnumSource(value = StatusMissao.class, names = "PLANEJADA", mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("Não deve autorizar missão que não possui status planejada")
    void naoDeveAutorizarMissaoNaoPlanejada(StatusMissao status) {
        when(missaoService.buscarPeloId(1L)).
                thenReturn(criarMissao(anoAtual, status, new ArrayList<>(List.of("Samuel"))));

        AvaliacaoMissaoResponse resposta = service.avaliar(1L);

        assertFalse(resposta.prontaParaLancamento());
        assertEquals("A missão precisa estar planejada", resposta.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("Não deve autorizar missão sem pelo menos um tripulante")
    void naoDeveAutorizarMissaoSemTripulante(List<String> tripulantes){
        when(missaoService.buscarPeloId(1L)).
                thenReturn(criarMissao(anoAtual, StatusMissao.PLANEJADA, tripulantes));

        AvaliacaoMissaoResponse resposta = service.avaliar(1L);

        assertFalse(resposta.prontaParaLancamento());
        assertEquals("A missão precisa ter ao menos um tripulante", resposta.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("Não deve autorizar missão com ano inferior ao atual")
    void naoDeveAutorizarMissaoComAnoInferiorAoAtual(){
        when(missaoService.buscarPeloId(1L)).
                thenReturn(criarMissao(anoAtual - 1, StatusMissao.PLANEJADA, new ArrayList<>(List.of("Samuel"))));

        AvaliacaoMissaoResponse resposta = service.avaliar(1L);

        assertFalse(resposta.prontaParaLancamento());
        assertEquals("O ano de lançamento não pode estar no passado", resposta.mensagem());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("Deve rejeitar missão inexistente")
    void deveRejeitarMissaoInexistente(){
        when(missaoService.buscarPeloId(99L)).
                thenReturn(null);

        assertThrows(NoSuchElementException.class, () -> service.avaliar(99L));
        verify(missaoService, times(1)).buscarPeloId(99L);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    @DisplayName("Deve rejeitar missão com id nulo, igual a zero ou negativo")
    void deveRejeitarMissaoComIdInvalido(Long id){
        assertThrows(IllegalArgumentException.class, () -> service.avaliar(id));
        verify(missaoService, never()).buscarPeloId(any());
    }

    private Missao criarMissao(Integer ano,
                               StatusMissao status,
                               List<String> tripulantes) {
        Missao missao = new Missao();
        missao.setAnoLancamento(ano);
        missao.setStatus(status);
        missao.setTripulantes(tripulantes);
        return missao;
    }

    private final int anoAtual = Year.now().getValue();
}
