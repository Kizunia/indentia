package com.indentia.backend.indent.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.indentia.backend.indent.entity.Stock;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByItemCode(String itemCode);
}
