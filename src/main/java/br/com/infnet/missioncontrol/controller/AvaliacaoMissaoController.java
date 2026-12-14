package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.ErrorResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/avaliacoes/missoes")
public class AvaliacaoMissaoController {

    private final AvaliacaoMissaoService avaliacaoMissaoService;

    public AvaliacaoMissaoController(AvaliacaoMissaoService avaliacaoMissaoService) {
        this.avaliacaoMissaoService = avaliacaoMissaoService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AvaliacaoMissaoResponse> avaliar(@PathVariable Long id) {
        return ResponseEntity.ok(avaliacaoMissaoService.avaliar(id));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> tratarIdInvalido(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorResponse> tratarMissaoNaoEncontrada(NoSuchElementException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(exception.getMessage()));
    }
}
