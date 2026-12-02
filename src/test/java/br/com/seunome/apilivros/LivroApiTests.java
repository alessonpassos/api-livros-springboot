package br.com.seunome.apilivros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.seunome.apilivros.config.DadosIniciais;
import br.com.seunome.apilivros.repository.LivroRepository;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Executa, em ordem, os 10 testes obrigatórios da atividade contra um H2 em memória
 * (para não alterar o banco em arquivo usado na execução normal).
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LivroApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LivroRepository repository;

    @Autowired
    private DadosIniciais dadosIniciais;

    @Test
    @Order(1)
    void teste01_getRetornaTresLivrosIniciais() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(3))
                .andExpect(jsonPath("$.livros.length()").value(3))
                .andExpect(jsonPath("$.livros[?(@.titulo=='Harry Potter e a Pedra Filosofal')]").exists())
                .andExpect(jsonPath("$.livros[?(@.titulo=='O Hobbit')]").exists())
                .andExpect(jsonPath("$.livros[?(@.titulo=='Dom Casmurro')]").exists());
    }

    @Test
    @Order(2)
    void teste02_postCadastraLivroComStatus201() throws Exception {
        String json = """
                {"titulo": "A Sociedade do Anel", "autor": "J. R. R. Tolkien", "ano": 1954, "genero": "Fantasia"}
                """;
        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("A Sociedade do Anel"));
    }

    @Test
    @Order(3)
    void teste03_getMostraLivroCadastrado() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(4))
                .andExpect(jsonPath("$.livros[?(@.titulo=='A Sociedade do Anel')]").exists());
    }

    @Test
    @Order(4)
    void teste04_putAtualizaLivro() throws Exception {
        String json = """
                {"titulo": "O Hobbit — Edição revisada", "autor": "J. R. R. Tolkien", "ano": 1937, "genero": "Fantasia"}
                """;
        mockMvc.perform(put("/livros/2").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.titulo").value("O Hobbit — Edição revisada"));
    }

    @Test
    @Order(5)
    void teste05_getMostraDadosAtualizados() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.livros[?(@.titulo=='O Hobbit — Edição revisada')]").exists())
                .andExpect(jsonPath("$.livros[?(@.titulo=='O Hobbit')]").doesNotExist());
    }

    @Test
    @Order(6)
    void teste06_deleteExcluiLivro() throws Exception {
        mockMvc.perform(delete("/livros/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Livro excluído com sucesso."))
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    @Order(7)
    void teste07_getNaoMostraLivroExcluido() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(3))
                .andExpect(jsonPath("$.livros[?(@.id==3)]").doesNotExist());
    }

    @Test
    @Order(8)
    void teste08_putComIdInexistenteRetorna404() throws Exception {
        String json = """
                {"titulo": "Qualquer", "autor": "Autor", "ano": 2000, "genero": "Teste"}
                """;
        mockMvc.perform(put("/livros/9999").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
    }

    @Test
    @Order(9)
    void teste09_deleteComIdInexistenteRetorna404() throws Exception {
        mockMvc.perform(delete("/livros/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
    }

    @Test
    @Order(10)
    void teste10_postComCampoObrigatorioAusenteRetorna400() throws Exception {
        String json = """
                {"autor": "Autor", "ano": 2000, "genero": "Teste"}
                """;
        mockMvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.detalhes[0]").value("O campo 'titulo' é obrigatório."));
    }

    @Test
    @Order(11)
    void testeExtra_reiniciarNaoDuplicaCargaInicial() throws Exception {
        long antes = repository.count();
        dadosIniciais.run(); // simula uma nova inicialização
        assertEquals(antes, repository.count());
    }
}
