package com.atlas.atlas.controller;

import com.atlas.atlas.dto.MovimentacaoEstoqueRequest;
import com.atlas.atlas.dto.PaginaResponse;
import com.atlas.atlas.dto.ProdutoRequest;
import com.atlas.atlas.dto.ProdutoResponse;
import com.atlas.atlas.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService produtoService;

    private final ProdutoResponse dipirona =
            new ProdutoResponse(4L, "Dipirona", new BigDecimal("3.49"), 20, 5, false, null);

    private final ProdutoResponse shampoo =
            new ProdutoResponse(7L, "Shampoo", new BigDecimal("12.90"), 2, 10, true, null);

    @Test
    void buscarProdutoDeveRetornar200ComOProduto() throws Exception {
        when(produtoService.buscarProduto(4L)).thenReturn(dipirona);

        mockMvc.perform(get("/produtos/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nome").value("Dipirona"))
                .andExpect(jsonPath("$.estoque").value(20));
    }

    @Test
    void buscarProdutoInexistenteDeveRetornar404ComMensagem() throws Exception {
        when(produtoService.buscarProduto(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));

        mockMvc.perform(get("/produtos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Produto não encontrado"));
    }

    @Test
    void listarProdutosSemParametrosDeveUsarPagina0ETamanho10() throws Exception {
        when(produtoService.listarProdutos(null, 0, 10))
                .thenReturn(new PaginaResponse<>(List.of(dipirona, shampoo), 0, 10, 2, 1, true));

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo.length()").value(2))
                .andExpect(jsonPath("$.conteudo[0].nome").value("Dipirona"))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(10))
                .andExpect(jsonPath("$.totalElementos").value(2))
                .andExpect(jsonPath("$.totalPaginas").value(1))
                .andExpect(jsonPath("$.ultima").value(true));
    }

    @Test
    void listarProdutosDeveRepassarFiltroPaginaETamanho() throws Exception {
        when(produtoService.listarProdutos(2L, 1, 5))
                .thenReturn(new PaginaResponse<>(List.of(dipirona), 1, 5, 6, 2, true));

        mockMvc.perform(get("/produtos")
                        .param("categoriaId", "2")
                        .param("pagina", "1")
                        .param("tamanho", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo[0].nome").value("Dipirona"))
                .andExpect(jsonPath("$.pagina").value(1));

        verify(produtoService).listarProdutos(2L, 1, 5);
    }

    @Test
    void listarProdutosComTamanhoInvalidoDeveRetornar400ComMensagem() throws Exception {
        when(produtoService.listarProdutos(null, 0, 500))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "O tamanho da página deve estar entre 1 e 100"));

        mockMvc.perform(get("/produtos").param("tamanho", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("O tamanho da página deve estar entre 1 e 100"));
    }

    @Test
    void listarProdutosComPaginaNaoNumericaDeveRetornar400ComMensagem() throws Exception {
        mockMvc.perform(get("/produtos").param("pagina", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Parâmetro 'pagina' inválido: 'abc'"));

        verify(produtoService, never()).listarProdutos(any(), anyInt(), anyInt());
    }

    @Test
    void buscarProdutoComIdNaoNumericoDeveRetornar400ComMensagem() throws Exception {
        mockMvc.perform(get("/produtos/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Parâmetro 'id' inválido: 'abc'"));

        verify(produtoService, never()).buscarProduto(any());
    }

    @Test
    void cadastrarProdutoValidoDeveRetornar201() throws Exception {
        when(produtoService.cadastrarProduto(any(ProdutoRequest.class))).thenReturn(dipirona);

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nome": "Dipirona", "preco": 3.49, "estoque": 20 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4));
    }

    @Test
    void cadastrarProdutoSemPrecoDeveRetornar400ComOCampo() throws Exception {
        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nome": "Dipirona", "estoque": 20 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.preco").exists());

        verify(produtoService, never()).cadastrarProduto(any());
    }

    @Test
    void registrarSaidaComQuantidadeZeroDeveRetornar400() throws Exception {
        mockMvc.perform(post("/produtos/4/saida")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "quantidade": 0 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.quantidade").exists());

        verify(produtoService, never()).registrarSaida(any(), any());
    }

    @Test
    void registrarSaidaComEstoqueInsuficienteDeveRetornar409() throws Exception {
        when(produtoService.registrarSaida(eq(4L), any(MovimentacaoEstoqueRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Estoque insuficiente. Disponível: 20"));

        mockMvc.perform(post("/produtos/4/saida")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "quantidade": 100 }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Estoque insuficiente. Disponível: 20"));
    }

    @Test
    void buscarProdutoDeveMostrarEstoqueMinimoEAlerta() throws Exception {
        when(produtoService.buscarProduto(4L)).thenReturn(dipirona);

        mockMvc.perform(get("/produtos/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estoqueMinimo").value(5))
                .andExpect(jsonPath("$.estoqueBaixo").value(false));
    }

    @Test
    void listarEstoqueBaixoDeveRetornarOsProdutosAbaixoDoMinimo() throws Exception {
        when(produtoService.listarEstoqueBaixo()).thenReturn(List.of(shampoo));

        mockMvc.perform(get("/produtos/estoque-baixo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Shampoo"))
                .andExpect(jsonPath("$[0].estoqueBaixo").value(true));
    }

    @Test
    void cadastrarProdutoComEstoqueMinimoNegativoDeveRetornar400() throws Exception {
        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nome": "Dipirona", "preco": 3.49, "estoque": 20, "estoqueMinimo": -1 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estoqueMinimo").exists());

        verify(produtoService, never()).cadastrarProduto(any());
    }

    @Test
    void excluirProdutoDeveRetornar204() throws Exception {
        mockMvc.perform(delete("/produtos/4"))
                .andExpect(status().isNoContent());

        verify(produtoService).excluirProduto(4L);
    }
}
