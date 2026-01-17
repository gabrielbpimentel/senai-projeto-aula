package com.example.demo.handler;

import com.example.demo.exception.ProdutoNaoEncontradoException;
import com.example.demo.model.ErroDTO;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ProdutoNaoEncontradoException.class)
    public ResponseEntity<ErroDTO> handleProdutoNaoEncontrado(ProdutoNaoEncontradoException ex) {
        // Loga a exceção (importante para debug)
        System.err.println("Exceção de Negócio (404): " + ex.getMessage());

        // Cria o DTO de erro
        ErroDTO erro = new ErroDTO();
        erro.setStatus(HttpStatus.NOT_FOUND.value()); // 404
        erro.setErro("Not Found");
        erro.setMensagem(ex.getMessage());

        // Retorna a resposta com o DTO e o status HTTP correto
        return new ResponseEntity<>(erro, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroDTO> handleValidationException(MethodArgumentNotValidException ex) {
        List<String> erros = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();

        ErroDTO erro = new ErroDTO();
        erro.setStatus(HttpStatus.BAD_REQUEST.value()); // 400
        erro.setErro("Bad Request");
        erro.setMensagem("Falha na validação: " + String.join(", ", erros));

        return new ResponseEntity<>(erro, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroDTO> handleGenericError(Exception ex) {
        // CRUCIAL: Loga o Stack Trace COMPLETO no servidor.
        ex.printStackTrace();

        // Prepara a resposta 500
        ErroDTO erro = new ErroDTO();
        erro.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value()); // 500
        erro.setErro("Internal Server Error");
        // Mensaggem genérica para o cliente - NUNCA exponha detalhes internos
        erro.setMensagem("Ocorreu um erro inesperado no servidor.");

        return new ResponseEntity<>(erro, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
