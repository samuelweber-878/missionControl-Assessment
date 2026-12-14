package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.service.AutorizacaoLancamentoService;
import br.com.infnet.missioncontrol.service.MissaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MissaoController.class)
public class MissaoControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AutorizacaoLancamentoService service;
    @MockitoBean
    private MissaoService missaoService;

    @Test
    void deveAutorizarLancamento() throws Exception {
        //Arrange
        when(service.podeAutorizar()).thenReturn(true);

        //Act e Assert
        mockMvc.perform(get("/missoes/autorizar"))
                .andDo(print())
                .andExpect(header().exists("Content-Type"))
                .andExpect(status().isOk());

        verify(service).podeAutorizar();

    }
    @Test
    void deveAutorizarLancamentoViaPost() throws Exception {
        when(service.podeAutorizar()).thenReturn(false);
        String json = """
                {
                  "missaoId" : 5
                }
                """;
        mockMvc.perform(post("/missoes/autorizar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        ).andDo(print())
                .andExpect(jsonPath("$.missaoId").value(5))
                .andExpect(jsonPath("$.autorizado").value(true))
                .andExpect(jsonPath("$.mensagem").value("Lançamento autorizado"))
                .andExpect(status().isOk());

    }

}
//JSONPATH
/*
$.autorizado == true
$.astronauta.nome ==
{
  "missaoId": 10,
  "autorizado": true,
  "mensagem": "Lançamento autorizado",
  "astronautas": {"nome": "Leonardo", "sobrenome: "gloria"}

}
 */

