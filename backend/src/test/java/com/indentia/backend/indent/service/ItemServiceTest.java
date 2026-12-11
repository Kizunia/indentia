package com.indentia.backend.indent.service;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.config.IndentProperties;
import com.indentia.backend.indent.access.AccessPolicy;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.entity.Stock;
import com.indentia.backend.indent.repository.ItemRepository;
import com.indentia.backend.indent.repository.StockRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private NumberingService numberingService;

    @Mock
    private StockRepository stockRepository;

    @Mock
    private StockProvider stockProvider;

    @Mock
    private AccessPolicy accessPolicy;

    @Mock
    private IndentProperties properties;

    @InjectMocks
    private ItemService itemService;

    @Test
    void createItemGeneratesCodeAndInitializesZeroStock() {
        when(numberingService.nextItemCode()).thenReturn("ITM-000001");
        when(itemRepository.save(any(Item.class))).thenAnswer(inv -> inv.getArgument(0));

        Item created = itemService.createItem("Steel Bolt", "M10x50", "DRW-100", "NOS");

        assertThat(created.getItemCode()).isEqualTo("ITM-000001");
        assertThat(created.getItemName()).isEqualTo("Steel Bolt");
        assertThat(created.getUnit()).isEqualTo("NOS");
        assertThat(created.isActive()).isTrue();
        verify(stockRepository).save(any(Stock.class));
    }

    @Test
    void createItemRejectsBlankNameOrUnit() {
        assertThatThrownBy(() -> itemService.createItem(" ", "Spec", null, "NOS"))
                .isInstanceOf(AppException.class);
        assertThatThrownBy(() -> itemService.createItem("Bolt", "Spec", null, ""))
                .isInstanceOf(AppException.class);
        verifyNoInteractions(itemRepository, stockRepository);
    }

    @Test
    void deactivateItemMarksItemInactive() {
        Item item = new Item("ITM-000002", "Washer", null, null, "NOS");
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(itemRepository.save(item)).thenReturn(item);

        itemService.deactivateItem(10L);

        assertThat(item.isActive()).isFalse();
        verify(itemRepository).save(item);
    }

    @Test
    void getItemThrowsWhenNotFound() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.getItem(99L)).isInstanceOf(AppException.class);
    }
}
