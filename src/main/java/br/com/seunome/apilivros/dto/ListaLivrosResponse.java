package br.com.seunome.apilivros.dto;

import br.com.seunome.apilivros.model.Livro;
import java.util.List;

/**
 * Resposta do GET /livros: quantidade de resultados + lista de livros.
 */
public record ListaLivrosResponse(int quantidade, List<Livro> livros) {
}
