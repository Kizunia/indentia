package com.indentia.backend.indent.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.indentia.backend.indent.entity.Stock;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByItemCode(String itemCode);

    List<Stock> findAllByItemCodeIn(Collection<String> itemCodes);
}
