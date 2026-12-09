package com.indentia.backend.indent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.indentia.backend.indent.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findAllByActiveTrueOrderByItemNameAsc();

    Optional<Item> findByItemCode(String itemCode);

    boolean existsByItemCode(String itemCode);
}
