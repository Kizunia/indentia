package com.indentia.backend.indent.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.indentia.backend.indent.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    List<Item> findAllByActiveTrueOrderByItemNameAsc();

    Optional<Item> findByItemCode(String itemCode);

    boolean existsByItemCode(String itemCode);

    /** The active item with this id, if any. */
    Optional<Item> findByIdAndActiveTrue(Long id);

    List<Item> findAllByIdInAndActiveTrue(Collection<Long> ids);

    /** The units an indent line may use: the distinct units of the active items. */
    @Query("SELECT DISTINCT i.unit FROM Item i WHERE i.active = true")
    List<String> findDistinctActiveUnits();

    /** Item names are not unique in the schema; the sample-data seeder matches on the first one. */
    Optional<Item> findFirstByItemName(String itemName);
}
