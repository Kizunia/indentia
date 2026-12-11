package com.indentia.backend.indent.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.entity.Stock;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.repository.StockRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StockServiceTest {

    private final ItemRepository items = mock(ItemRepository.class);
    private final StockRepository stock = mock(StockRepository.class);
    private final StockService service = new StockService(stock, items);

    private static Item item(long id, String code) {
        Item item = new Item(code, "Item " + code, null, null, "NOS");
        org.springframework.test.util.ReflectionTestUtils.setField(item, "id", id);
        return item;
    }

    @Test
    void everyRequestedIdGetsAnEntryAndAMissingRowIsNullNotZero() {
        when(items.findAllById(anyCollection())).thenReturn(List.of(item(1, "A"), item(2, "B")));
        when(stock.findAllByItemCodeIn(anyCollection())).thenReturn(List.of(new Stock("A", new BigDecimal("3.500"))));

        Map<Long, StockEntry> result = service.getStock(List.of(1L, 2L, 3L));

        assertThat(result.keySet()).containsExactly(1L, 2L, 3L);
        assertThat(result.get(1L).quantity()).isEqualByComparingTo("3.5");
        assertThat(result.get(2L).quantity()).isNull();
        assertThat(result.get(3L).quantity()).isNull();
        assertThat(result.get(2L).snapshotQuantity()).isEqualByComparingTo("0");
    }

    @Test
    void aDatabaseFailureIsStockUnavailable() {
        when(items.findAllById(anyCollection())).thenThrow(new DataAccessResourceFailureException("down"));

        assertThatThrownBy(() -> service.getStock(List.of(1L)))
                .isInstanceOfSatisfying(
                        AppException.class, e -> assertThat(e.code()).isEqualTo(ErrorCode.STOCK_UNAVAILABLE));
    }

    @Test
    void noIdsMeansNoQueries() {
        assertThat(service.getStock(List.of())).isEmpty();
    }
}
