package br.com.seunome.apilivros.dto;

import java.time.Instant;
import java.util.List;

/**
 * Corpo padrão das respostas de erro (400, 404 e 500).
 */
public record ErroResponse(
        int status,
        String erro,
        String mensagem,
        List<String> detalhes,
        Instant timestamp) {

    public ErroResponse(int status, String erro, String mensagem, List<String> detalhes) {
        this(status, erro, mensagem, detalhes, Instant.now());
    }
}
