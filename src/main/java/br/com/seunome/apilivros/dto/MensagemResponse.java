package br.com.seunome.apilivros.dto;

/**
 * Resposta simples de confirmação (usada no DELETE).
 */
public record MensagemResponse(String mensagem, Long id) {
}
