package com.indentia.backend.indent.domain;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.service.StockProvider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

/** The stock source is replaceable, and its failure is {@code STOCK_UNAVAILABLE} with nothing written. */
class StockProviderSeamIntegrationTest extends DomainIntegrationTest {

    @MockitoBean
    StockProvider stockProvider;

    @Test
    void aFailingStockSourceStopsTheCreateWithoutConsumingANumber() {
        when(stockProvider.getStock(anyCollection())).thenThrow(new AppException(ErrorCode.STOCK_UNAVAILABLE));
        String expected = queries.expectedNumber(employee1()).expectedNumber();

        assertFails(() -> commands.create(employee1(), request(false, line(nextItem()))), ErrorCode.STOCK_UNAVAILABLE);

        assertThat(queries.expectedNumber(employee1()).expectedNumber()).isEqualTo(expected);
    }

    @Test
    void aFailingStockSourceStopsASubmitAndLeavesTheDraftUntouched() {
        // Create with a working source first.
        when(stockProvider.getStock(anyCollection())).thenAnswer(inv -> java.util.Map.of());
        IndentDetailResponse draft = draft(employee1());

        when(stockProvider.getStock(anyCollection())).thenThrow(new AppException(ErrorCode.STOCK_UNAVAILABLE));
        assertFails(
                () -> commands.submit(employee1(), draft.indentNumber(), draft.version()), ErrorCode.STOCK_UNAVAILABLE);

        IndentDetailResponse after = queries.get(employee1(), draft.indentNumber());
        assertThat(after.status().code()).isEqualTo("DRAFT");
        assertThat(after.version()).isEqualTo(draft.version());
    }

    @Test
    void anAnswerFromTheSourceIsWhatIsSnapshotted() {
        var item = nextItem();
        when(stockProvider.getStock(anyCollection()))
                .thenAnswer(inv -> java.util.Map.of(
                        item.getId(),
                        new com.indentia.backend.indent.service.StockEntry(
                                item.getId(), new java.math.BigDecimal("42.125"), null)));

        IndentDetailResponse created = commands.create(employee1(), request(false, line(item)));

        assertThat(created.items().getFirst().currentStock()).isEqualTo("42.125");
    }
}
