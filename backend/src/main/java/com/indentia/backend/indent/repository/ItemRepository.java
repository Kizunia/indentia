package com.indentia.backend.indent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.indentia.backend.indent.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findAllByActiveTrueOrderByItemNameAsc();

    Optional<Item> findByItemCode(String itemCode);

    boolean existsByItemCode(String itemCode);

    /** Item names are not unique in the schema; the sample-data seeder matches on the first one. */
    Optional<Item> findFirstByItemName(String itemName);
}
