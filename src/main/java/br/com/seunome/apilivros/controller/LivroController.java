package br.com.seunome.apilivros.controller;

import br.com.seunome.apilivros.dto.ListaLivrosResponse;
import br.com.seunome.apilivros.dto.MensagemResponse;
import br.com.seunome.apilivros.exception.LivroNaoEncontradoException;
import br.com.seunome.apilivros.model.Livro;
import br.com.seunome.apilivros.repository.LivroRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repository;

    public LivroController(LivroRepository repository) {
        this.repository = repository;
    }

    // GET /livros - consulta
    @GetMapping
    public ListaLivrosResponse listar() {
        List<Livro> livros = repository.findAll();
        return new ListaLivrosResponse(livros.size(), livros);
    }

    // POST /livros - cadastro (201 Created)
    @PostMapping
    public ResponseEntity<Livro> cadastrar(@Valid @RequestBody Livro livro) {
        livro.setId(null); // o id é sempre gerado pelo banco
        Livro salvo = repository.save(livro);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // PUT /livros/{id} - atualização (200 OK ou 404 Not Found)
    @PutMapping("/{id}")
    public Livro atualizar(@PathVariable Long id, @Valid @RequestBody Livro dados) {
        Livro existente = repository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException(id));

        existente.setTitulo(dados.getTitulo());
        existente.setAutor(dados.getAutor());
        existente.setAno(dados.getAno());
        existente.setGenero(dados.getGenero());

        return repository.save(existente);
    }

    // DELETE /livros/{id} - exclusão (200 OK com confirmação ou 404 Not Found)
    @DeleteMapping("/{id}")
    public MensagemResponse excluir(@PathVariable Long id) {
        Livro existente = repository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException(id));

        repository.delete(existente);
        return new MensagemResponse("Livro excluído com sucesso.", id);
    }
}
