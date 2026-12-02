package br.com.seunome.apilivros.exception;

import br.com.seunome.apilivros.dto.ErroResponse;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Centraliza o tratamento de erros da API e padroniza as respostas JSON.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404 - ID inexistente
    @ExceptionHandler(LivroNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(LivroNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
    }

    // 400 - campo obrigatório ausente ou inválido (Bean Validation)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(MethodArgumentNotValidException ex) {
        List<String> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .distinct()
                .sorted()
                .toList();
        return resposta(HttpStatus.BAD_REQUEST,
                "Dados inválidos. Verifique os campos obrigatórios.", detalhes);
    }

    // 400 - JSON malformado, ausente ou com tipo errado (ex.: "ano": "abc")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonInvalido(HttpMessageNotReadableException ex) {
        return resposta(HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido. Envie um JSON válido com os campos "
                        + "titulo (texto), autor (texto), ano (número) e genero (texto).",
                List.of());
    }

    // 400 - id da URL que não é número (ex.: /livros/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarIdInvalido(MethodArgumentTypeMismatchException ex) {
        return resposta(HttpStatus.BAD_REQUEST,
                "O valor '" + ex.getValue() + "' não é válido para o parâmetro '" + ex.getName() + "'.",
                List.of());
    }

    // 500 - falha de persistência (banco indisponível, violação de integridade etc.)
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErroResponse> tratarFalhaPersistencia(DataAccessException ex) {
        log.error("Falha de persistência", ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro ao acessar o banco de dados. Tente novamente mais tarde.", List.of());
    }

    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String mensagem, List<String> detalhes) {
        return ResponseEntity.status(status)
                .body(new ErroResponse(status.value(), status.getReasonPhrase(), mensagem, detalhes));
    }
}
