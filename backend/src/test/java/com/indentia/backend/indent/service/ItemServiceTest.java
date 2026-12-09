package com.indentia.backend.indent.service;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.indentia.backend.common.exception.BusinessRuleException;
import com.indentia.backend.common.exception.ResourceNotFoundException;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.repository.ItemRepository;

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
    private CodeGeneratorService codeGeneratorService;

    @Mock
    private StockService stockService;

    @InjectMocks
    private ItemService itemService;

    @Test
    void createItemGeneratesCodeAndInitializesZeroStock() {
        when(codeGeneratorService.generateItemCode()).thenReturn("ITM-000001");
        when(itemRepository.save(any(Item.class))).thenAnswer(inv -> inv.getArgument(0));

        Item created = itemService.createItem("Steel Bolt", "M10x50", "DRW-100", "NOS");

        assertThat(created.getItemCode()).isEqualTo("ITM-000001");
        assertThat(created.getItemName()).isEqualTo("Steel Bolt");
        assertThat(created.getUnit()).isEqualTo("NOS");
        assertThat(created.isActive()).isTrue();
        verify(stockService).initializeZeroStock("ITM-000001");
    }

    @Test
    void createItemRejectsBlankNameOrUnit() {
        assertThatThrownBy(() -> itemService.createItem(" ", "Spec", null, "NOS"))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> itemService.createItem("Bolt", "Spec", null, ""))
                .isInstanceOf(BusinessRuleException.class);
        verifyNoInteractions(itemRepository, stockService);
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

        assertThatThrownBy(() -> itemService.getItem(99L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
