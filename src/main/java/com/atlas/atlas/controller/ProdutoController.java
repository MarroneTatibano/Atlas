package com.atlas.atlas.controller;

import com.atlas.atlas.dto.MovimentacaoEstoqueRequest;
import com.atlas.atlas.dto.MovimentacaoResponse;
import com.atlas.atlas.dto.PaginaResponse;
import com.atlas.atlas.dto.ProdutoAtualizacaoRequest;
import com.atlas.atlas.dto.ProdutoRequest;
import com.atlas.atlas.dto.ProdutoResponse;
import com.atlas.atlas.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Produtos", description = "Cadastro de produtos, movimentações de estoque e alerta de estoque baixo")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping("/produtos")
    @Operation(summary = "Lista os produtos de forma paginada",
            description = "Ordenados pelo nome. Pode ser filtrada por categoria.")
    public PaginaResponse<ProdutoResponse> listarProdutos(
            @Parameter(description = "Id da categoria para filtrar (opcional)")
            @RequestParam(required = false) Long categoriaId,
            @Parameter(description = "Número da página, começando em 0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de produtos por página (1 a 100)")
            @RequestParam(defaultValue = "10") int tamanho) {
        return produtoService.listarProdutos(categoriaId, pagina, tamanho);
    }

    @GetMapping("/produtos/estoque-baixo")
    @Operation(summary = "Lista os produtos com estoque abaixo do mínimo",
            description = "Ordenados do menor para o maior estoque.")
    public List<ProdutoResponse> listarEstoqueBaixo() {
        return produtoService.listarEstoqueBaixo();
    }

    @PostMapping("/produtos")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um produto",
            description = "O estoque inicial é registrado como uma entrada no histórico.")
    public ProdutoResponse cadastrarProduto(@Valid @RequestBody ProdutoRequest request) {
        return produtoService.cadastrarProduto(request);
    }

    @GetMapping("/produtos/{id}")
    @Operation(summary = "Busca um produto pelo id")
    public ProdutoResponse buscarProduto(@PathVariable Long id) {
        return produtoService.buscarProduto(id);
    }

    @PutMapping("/produtos/{id}")
    @Operation(summary = "Atualiza um produto",
            description = "Altera nome, preço, estoque mínimo e categoria. "
                    + "O estoque só muda por entrada e saída.")
    public ProdutoResponse atualizarProduto(@PathVariable Long id,
                                            @Valid @RequestBody ProdutoAtualizacaoRequest request) {
        return produtoService.atualizarProduto(id, request);
    }

    @DeleteMapping("/produtos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um produto e o seu histórico")
    public void excluirProduto(@PathVariable Long id) {
        produtoService.excluirProduto(id);
    }

    @PostMapping("/produtos/{id}/entrada")
    @Operation(summary = "Registra uma entrada de estoque")
    public ProdutoResponse registrarEntrada(@PathVariable Long id,
                                            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return produtoService.registrarEntrada(id, request);
    }

    @PostMapping("/produtos/{id}/saida")
    @Operation(summary = "Registra uma saída de estoque",
            description = "Retorna 409 se a quantidade for maior que o estoque disponível.")
    public ProdutoResponse registrarSaida(@PathVariable Long id,
                                          @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return produtoService.registrarSaida(id, request);
    }

    @GetMapping("/produtos/{id}/movimentacoes")
    @Operation(summary = "Lista o histórico de movimentações do produto",
            description = "Das mais recentes para as mais antigas.")
    public List<MovimentacaoResponse> listarMovimentacoes(@PathVariable Long id) {
        return produtoService.listarMovimentacoes(id);
    }
}
