package br.com.seunome.apilivros.config;

import br.com.seunome.apilivros.model.Livro;
import br.com.seunome.apilivros.repository.LivroRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Carga inicial: insere os três livros somente se a tabela estiver vazia,
 * evitando duplicação quando a aplicação é reiniciada.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    private final LivroRepository repository;

    public DadosIniciais(LivroRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("Carga inicial ignorada: já existem livros cadastrados.");
            return;
        }

        repository.saveAll(List.of(
                new Livro("Harry Potter e a Pedra Filosofal", "J. K. Rowling", 1997, "Fantasia"),
                new Livro("O Hobbit", "J. R. R. Tolkien", 1937, "Fantasia"),
                new Livro("Dom Casmurro", "Machado de Assis", 1899, "Romance")));

        log.info("Carga inicial concluída: 3 livros inseridos.");
    }
}
