package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AvaliacaoMissaoController.class)
public class AvaliacaoMissaoControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @ParameterizedTest
    @CsvSource({
            "true, Missão pronta para lançamento",
            "false, A missão precisa estar planejada"
    })
    @DisplayName("Deve retornar status 200 e avaliar missão")
    void deveRetornar200EAvaliarMissao(boolean pronta, String mensagem) throws Exception {
        when(avaliacaoMissaoService.avaliar(1L))
                .thenReturn(
                        new AvaliacaoMissaoResponse(1L, pronta, mensagem));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", 1L))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(1))
                .andExpect(jsonPath("$.prontaParaLancamento").value(pronta))
                .andExpect(jsonPath("$.mensagem").value(mensagem));
        verify(avaliacaoMissaoService, times(1)).avaliar(1L);
    }

    @ParameterizedTest(name = "ID {0} deve retornar 400")
    @ValueSource(longs = {0L, -1L})
    @DisplayName("Deve retornar 400 quando ID da missão for inválido")
    void deveRetornar400ParaIdInvalido(Long id) throws Exception {
        when(avaliacaoMissaoService.avaliar(id))
                .thenThrow(new IllegalArgumentException("O ID da missão deve ser positivo"));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O ID da missão deve ser positivo"));
        verify(avaliacaoMissaoService, times(1)).avaliar(id);
    }

    @Test
    @DisplayName("Deve retornar 404 quando a missão não for encontrada")
    void deveRetornar404ParaMissaoNaoEncontrada() throws Exception {
        when(avaliacaoMissaoService.avaliar(99L))
                .thenThrow(new NoSuchElementException("Missão não encontrada"));
        mockMvc.perform(get("/avaliacoes/missoes/{id}", 99L))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Missão não encontrada"));
        verify(avaliacaoMissaoService, times(1)).avaliar(99L);
    }
}