package com.atlas.atlas.service;

import com.atlas.atlas.dto.MovimentacaoEstoqueRequest;
import com.atlas.atlas.dto.ProdutoResponse;
import com.atlas.atlas.model.Movimentacao;
import com.atlas.atlas.model.Produto;
import com.atlas.atlas.model.TipoMovimentacao;
import com.atlas.atlas.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.atlas.atlas.repository.MovimentacaoRepository;
import java.math.BigDecimal;
import java.util.Optional;
import com.atlas.atlas.repository.CategoriaRepository;
import com.atlas.atlas.dto.PaginaResponse;
import com.atlas.atlas.dto.ProdutoAtualizacaoRequest;
import com.atlas.atlas.dto.ProdutoRequest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private MovimentacaoRepository movimentacaoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProdutoService produtoService;

    private Produto produto;

    @BeforeEach
    void setUp() {
        produto = new Produto(1L, "Dipirona", new BigDecimal("3.49"), 20);
    }

    @Test
    void registrarEntradaDeveSomarAoEstoque() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProdutoResponse resposta = produtoService.registrarEntrada(1L, new MovimentacaoEstoqueRequest(10));

        assertEquals(30, resposta.estoque());

        ArgumentCaptor<Movimentacao> captor = ArgumentCaptor.forClass(Movimentacao.class);
        verify(movimentacaoRepository).save(captor.capture());
        Movimentacao movimentacao = captor.getValue();
        assertEquals(TipoMovimentacao.ENTRADA, movimentacao.getTipo());
        assertEquals(10, movimentacao.getQuantidade());
        assertEquals(produto, movimentacao.getProduto());
        assertNotNull(movimentacao.getDataHora());
    }

    @Test
    void registrarSaidaDeveSubtrairDoEstoque() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProdutoResponse resposta = produtoService.registrarSaida(1L, new MovimentacaoEstoqueRequest(5));

        assertEquals(15, resposta.estoque());

        ArgumentCaptor<Movimentacao> captor = ArgumentCaptor.forClass(Movimentacao.class);
        verify(movimentacaoRepository).save(captor.capture());
        Movimentacao movimentacao = captor.getValue();
        assertEquals(TipoMovimentacao.SAIDA, movimentacao.getTipo());
        assertEquals(5, movimentacao.getQuantidade());
        assertEquals(produto, movimentacao.getProduto());
        assertNotNull(movimentacao.getDataHora());
    }

    @Test
    void registrarSaidaComEstoqueInsuficienteDeveLancarConflito() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> produtoService.registrarSaida(1L, new MovimentacaoEstoqueRequest(100)));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(produtoRepository, never()).save(any());
        verify(movimentacaoRepository, never()).save(any());
    }

    @Test
    void listarMovimentacoesDeProdutoInexistenteDeveLancarNaoEncontrado() {
        when(produtoRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> produtoService.listarMovimentacoes(999L));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
        verify(movimentacaoRepository, never()).findByProdutoIdOrderByDataHoraDesc(any());
    }

    @Test
    void buscarProdutoInexistenteDeveLancarNaoEncontrado() {
        when(produtoRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> produtoService.buscarProduto(999L));

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
    }
    @Test
    void atualizarProdutoNaoDeveAlterarEstoque() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProdutoResponse resposta = produtoService.atualizarProduto(1L,
                new ProdutoAtualizacaoRequest("Dipirona 1g", new BigDecimal("5.00"), null, null));

        assertEquals("Dipirona 1g", resposta.nome());
        assertEquals(20, resposta.estoque());
        verify(movimentacaoRepository, never()).save(any());
    }

    @Test
    void cadastrarProdutoComEstoqueInicialDeveRegistrarEntrada() {
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        produtoService.cadastrarProduto(
                new ProdutoRequest("Sabonete", new BigDecimal("2.50"), 50, null, null));

        ArgumentCaptor<Movimentacao> captor = ArgumentCaptor.forClass(Movimentacao.class);
        verify(movimentacaoRepository).save(captor.capture());
        assertEquals(TipoMovimentacao.ENTRADA, captor.getValue().getTipo());
        assertEquals(50, captor.getValue().getQuantidade());
    }

    @Test
    void cadastrarProdutoSemEstoqueNaoDeveRegistrarMovimentacao() {
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        produtoService.cadastrarProduto(
                new ProdutoRequest("Sabonete", new BigDecimal("2.50"), 0, null, null));

        verify(movimentacaoRepository, never()).save(any());
    }

    @Test
    void listarProdutosSemCategoriaDeveBuscarTodosPaginadoPorNome() {
        when(produtoRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(produto), PageRequest.of(0, 10), 1));

        PaginaResponse<ProdutoResponse> resposta = produtoService.listarProdutos(null, 0, 10);

        assertEquals(1, resposta.conteudo().size());
        assertEquals("Dipirona", resposta.conteudo().get(0).nome());
        assertEquals(1, resposta.totalElementos());
        assertEquals(1, resposta.totalPaginas());
        assertTrue(resposta.ultima());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(produtoRepository).findAll(captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(10, captor.getValue().getPageSize());
        assertEquals(Sort.Direction.ASC, captor.getValue().getSort().getOrderFor("nome").getDirection());
    }

    @Test
    void listarProdutosComCategoriaDeveFiltrarPelaCategoria() {
        when(produtoRepository.findByCategoriaId(eq(2L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(produto), PageRequest.of(1, 5), 6));

        PaginaResponse<ProdutoResponse> resposta = produtoService.listarProdutos(2L, 1, 5);

        assertEquals(1, resposta.pagina());
        assertEquals(6, resposta.totalElementos());
        assertEquals(2, resposta.totalPaginas());
        verify(produtoRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void listarProdutosComPaginaNegativaDeveLancarBadRequest() {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> produtoService.listarProdutos(null, -1, 10));

        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
        verify(produtoRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void listarProdutosComTamanhoForaDoLimiteDeveLancarBadRequest() {
        assertThrows(ResponseStatusException.class, () -> produtoService.listarProdutos(null, 0, 0));
        assertThrows(ResponseStatusException.class, () -> produtoService.listarProdutos(null, 0, 101));
        verify(produtoRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void produtoAbaixoDoMinimoDeveIndicarEstoqueBaixo() {
        produto.setEstoqueMinimo(25);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        ProdutoResponse resposta = produtoService.buscarProduto(1L);

        assertEquals(25, resposta.estoqueMinimo());
        assertTrue(resposta.estoqueBaixo());
    }

    @Test
    void produtoIgualAoMinimoNaoDeveIndicarEstoqueBaixo() {
        produto.setEstoqueMinimo(20);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        ProdutoResponse resposta = produtoService.buscarProduto(1L);

        assertFalse(resposta.estoqueBaixo());
    }

    @Test
    void cadastrarProdutoSemEstoqueMinimoDeveUsarZero() {
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProdutoResponse resposta = produtoService.cadastrarProduto(
                new ProdutoRequest("Sabonete", new BigDecimal("2.50"), 50, null, null));

        assertEquals(0, resposta.estoqueMinimo());
        assertFalse(resposta.estoqueBaixo());
    }

    @Test
    void atualizarProdutoSemEstoqueMinimoDeveManterOValorAtual() {
        produto.setEstoqueMinimo(15);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProdutoResponse resposta = produtoService.atualizarProduto(1L,
                new ProdutoAtualizacaoRequest("Dipirona", new BigDecimal("3.49"), null, null));

        assertEquals(15, resposta.estoqueMinimo());
    }

    @Test
    void atualizarProdutoComEstoqueMinimoDeveAlterarOValor() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProdutoResponse resposta = produtoService.atualizarProduto(1L,
                new ProdutoAtualizacaoRequest("Dipirona", new BigDecimal("3.49"), 30, null));

        assertEquals(30, resposta.estoqueMinimo());
        assertTrue(resposta.estoqueBaixo());
    }
}