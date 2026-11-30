package com.atlas.atlas.repository;

import com.atlas.atlas.model.Produto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class ProdutoRepositoryTest {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Test
    void findComEstoqueBaixoDeveTrazerSoOsProdutosAbaixoDoMinimoOrdenadosPeloEstoque() {
        salvar("Abaixo do mínimo", 3, 10);
        salvar("Muito abaixo do mínimo", 1, 10);
        salvar("Igual ao mínimo", 10, 10);
        salvar("Acima do mínimo", 50, 10);
        salvar("Sem mínimo definido", 0, 0);

        List<Produto> resultado = produtoRepository.findComEstoqueBaixo();

        assertEquals(2, resultado.size());
        assertEquals("Muito abaixo do mínimo", resultado.get(0).getNome());
        assertEquals("Abaixo do mínimo", resultado.get(1).getNome());
    }

    private void salvar(String nome, int estoque, int estoqueMinimo) {
        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setPreco(new BigDecimal("1.00"));
        produto.setEstoque(estoque);
        produto.setEstoqueMinimo(estoqueMinimo);
        produtoRepository.save(produto);
    }
}
