package com.atlas.atlas.repository;

import com.atlas.atlas.model.Categoria;
import com.atlas.atlas.model.Produto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class ProdutoRepositoryTest {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Test
    void findComEstoqueBaixoDeveTrazerSoOsProdutosAbaixoDoMinimoOrdenadosPeloEstoque() {
        salvar("Abaixo do mínimo", 3, 10, null);
        salvar("Muito abaixo do mínimo", 1, 10, null);
        salvar("Igual ao mínimo", 10, 10, null);
        salvar("Acima do mínimo", 50, 10, null);
        salvar("Sem mínimo definido", 0, 0, null);

        List<Produto> resultado = produtoRepository.findComEstoqueBaixo();

        assertEquals(2, resultado.size());
        assertEquals("Muito abaixo do mínimo", resultado.get(0).getNome());
        assertEquals("Abaixo do mínimo", resultado.get(1).getNome());
    }

    @Test
    void findByCategoriaIdDeveFiltrarEPaginarOrdenandoPeloNome() {
        Categoria higiene = categoriaRepository.save(new Categoria("Higiene"));
        Categoria medicamentos = categoriaRepository.save(new Categoria("Medicamentos"));
        salvar("Shampoo", 5, 0, higiene);
        salvar("Creme dental", 5, 0, higiene);
        salvar("Sabonete", 5, 0, higiene);
        salvar("Dipirona", 5, 0, medicamentos);

        PageRequest segundaPagina = PageRequest.of(1, 2, Sort.by("nome"));
        Page<Produto> resultado = produtoRepository.findByCategoriaId(higiene.getId(), segundaPagina);

        assertEquals(3, resultado.getTotalElements());
        assertEquals(2, resultado.getTotalPages());
        assertEquals(1, resultado.getContent().size());
        assertEquals("Shampoo", resultado.getContent().get(0).getNome());
    }

    private void salvar(String nome, int estoque, int estoqueMinimo, Categoria categoria) {
        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setPreco(new BigDecimal("1.00"));
        produto.setEstoque(estoque);
        produto.setEstoqueMinimo(estoqueMinimo);
        produto.setCategoria(categoria);
        produtoRepository.save(produto);
    }
}
