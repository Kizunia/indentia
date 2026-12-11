package com.indentia.backend.indent.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.indentia.backend.indent.dto.ItemSearchField;
import com.indentia.backend.indent.dto.ItemSearchResponse;
import com.indentia.backend.indent.dto.StockEntryResponse;
import com.indentia.backend.indent.service.ItemService;
import com.indentia.backend.security.CurrentUser;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Items and stock", description = "Item picker and live stock (read-only)")
@RestController
@RequestMapping("/api")
@ApiErrors
class ItemController {

    private final ItemService itemService;

    ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @Operation(
            summary = "Search items",
            description = "Active items, names or codes that start with the text first. At most 20, plus hasMore.")
    @GetMapping("/items")
    ItemSearchResponse search(
            @Parameter(hidden = true) CurrentUser user,
            @Parameter(description = "Search text (max 100). Empty returns the first items.")
                    @RequestParam(name = "q", required = false, defaultValue = "")
                    String q,
            @Parameter(description = "name or code: which input is searching; omit for both")
                    @RequestParam(name = "field", required = false)
                    String field) {
        return itemService.search(user, q, ItemSearchField.fromParam(field));
    }

    @Operation(
            summary = "Current stock",
            description = "One entry per requested id, in order. quantity is null for \"Not available\", never 0.")
    @GetMapping("/stock")
    StockResponse stock(
            @Parameter(hidden = true) CurrentUser user,
            @Parameter(description = "Comma-separated item ids (1 to 200)") @RequestParam(name = "itemIds")
                    List<Long> itemIds) {
        return new StockResponse(itemService.stock(user, itemIds));
    }

    /** The {@code stock} array of the response. */
    record StockResponse(List<StockEntryResponse> stock) {}
}
