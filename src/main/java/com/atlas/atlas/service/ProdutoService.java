package com.atlas.atlas.service;

import com.atlas.atlas.dto.MovimentacaoEstoqueRequest;
import com.atlas.atlas.dto.MovimentacaoResponse;
import com.atlas.atlas.dto.ProdutoAtualizacaoRequest;
import com.atlas.atlas.dto.ProdutoRequest;
import com.atlas.atlas.dto.ProdutoResponse;
import com.atlas.atlas.model.Categoria;
import com.atlas.atlas.model.Movimentacao;
import com.atlas.atlas.model.Produto;
import com.atlas.atlas.model.TipoMovimentacao;
import com.atlas.atlas.repository.CategoriaRepository;
import com.atlas.atlas.repository.MovimentacaoRepository;
import com.atlas.atlas.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoService(ProdutoRepository produtoRepository,
                          MovimentacaoRepository movimentacaoRepository,
                          CategoriaRepository categoriaRepository) {
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<ProdutoResponse> listarProdutos(Long categoriaId) {
        List<Produto> produtos = (categoriaId == null)
                ? produtoRepository.findAll()
                : produtoRepository.findByCategoriaId(categoriaId);

        return produtos.stream()
                .map(ProdutoResponse::from)
                .toList();
    }

    public ProdutoResponse buscarProduto(Long id) {
        return ProdutoResponse.from(buscarEntidade(id));
    }

    @Transactional
    public ProdutoResponse cadastrarProduto(ProdutoRequest request) {
        Produto produto = new Produto();
        produto.setNome(request.nome());
        produto.setPreco(request.preco());
        produto.setEstoque(request.estoque());
        produto.setEstoqueMinimo(request.estoqueMinimo() != null ? request.estoqueMinimo() : 0);
        produto.setCategoria(buscarCategoria(request.categoriaId()));
        Produto salvo = produtoRepository.save(produto);

        if (request.estoque() > 0) {
            movimentacaoRepository.save(
                    new Movimentacao(salvo, TipoMovimentacao.ENTRADA, request.estoque()));
        }

        return ProdutoResponse.from(salvo);
    }

    public ProdutoResponse atualizarProduto(Long id, ProdutoAtualizacaoRequest request) {
        Produto produto = buscarEntidade(id);
        produto.setNome(request.nome());
        produto.setPreco(request.preco());
        if (request.estoqueMinimo() != null) {
            produto.setEstoqueMinimo(request.estoqueMinimo());
        }
        produto.setCategoria(buscarCategoria(request.categoriaId()));
        return ProdutoResponse.from(produtoRepository.save(produto));
    }

    public List<ProdutoResponse> listarEstoqueBaixo() {
        return produtoRepository.findComEstoqueBaixo().stream()
                .map(ProdutoResponse::from)
                .toList();
    }

    @Transactional
    public ProdutoResponse registrarEntrada(Long id, MovimentacaoEstoqueRequest request) {
        Produto produto = buscarEntidade(id);
        produto.setEstoque(produto.getEstoque() + request.quantidade());
        Produto salvo = produtoRepository.save(produto);

        movimentacaoRepository.save(
                new Movimentacao(salvo, TipoMovimentacao.ENTRADA, request.quantidade()));

        return ProdutoResponse.from(salvo);
    }

    @Transactional
    public ProdutoResponse registrarSaida(Long id, MovimentacaoEstoqueRequest request) {
        Produto produto = buscarEntidade(id);

        if (produto.getEstoque() < request.quantidade()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Estoque insuficiente. Disponível: " + produto.getEstoque());
        }

        produto.setEstoque(produto.getEstoque() - request.quantidade());
        Produto salvo = produtoRepository.save(produto);

        movimentacaoRepository.save(
                new Movimentacao(salvo, TipoMovimentacao.SAIDA, request.quantidade()));

        return ProdutoResponse.from(salvo);
    }

    public List<MovimentacaoResponse> listarMovimentacoes(Long id) {
        buscarEntidade(id);
        return movimentacaoRepository.findByProdutoIdOrderByDataHoraDesc(id).stream()
                .map(MovimentacaoResponse::from)
                .toList();
    }

    @Transactional
    public void excluirProduto(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Produto não encontrado");
        }
        movimentacaoRepository.deleteByProdutoId(id);
        produtoRepository.deleteById(id);
    }

    private Produto buscarEntidade(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Produto não encontrado"));
    }

    private Categoria buscarCategoria(Long categoriaId) {
        if (categoriaId == null) {
            return null;
        }
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Categoria informada não existe"));
    }
}