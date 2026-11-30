package com.atlas.atlas.repository;

import com.atlas.atlas.model.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Page<Produto> findByCategoriaId(Long categoriaId, Pageable pageable);

    boolean existsByCategoriaId(Long categoriaId);

    @Query("SELECT p FROM Produto p WHERE p.estoque < p.estoqueMinimo ORDER BY p.estoque ASC")
    List<Produto> findComEstoqueBaixo();
}
