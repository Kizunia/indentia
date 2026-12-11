package com.indentia.backend.indent.domain;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.indent.dto.ItemOptionResponse;
import com.indentia.backend.indent.dto.ItemSearchField;
import com.indentia.backend.indent.dto.ItemSearchResponse;
import com.indentia.backend.indent.dto.MetaResponse;
import com.indentia.backend.indent.dto.StockEntryResponse;
import com.indentia.backend.indent.entity.Item;
import com.indentia.backend.indent.service.ItemService;
import com.indentia.backend.indent.service.MetaService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Item search, stock lookup, meta and {@code GET /api/me}. */
class ItemMetaMeIntegrationTest extends DomainIntegrationTest {

    @Autowired
    ItemService itemService;

    @Autowired
    MetaService metaService;

    @Autowired
    WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUpItems() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        // Names chosen so starts-with and contains differ; codes are unique per test class run.
        addItem("SRCH-001", "Zq Alpha Bolt");
        addItem("SRCH-002", "Bolt Zq Beta");
        addItem("SRCH-003", "Zq Gamma Nut");
        addItem("SRCH-004", "Zq 100%_pure");
    }

    private void addItem(String code, String name) {
        if (!items.existsByItemCode(code)) {
            items.save(new Item(code, name, null, null, "NOS"));
        }
    }

    private static List<String> names(ItemSearchResponse result) {
        return result.items().stream().map(ItemOptionResponse::itemName).toList();
    }

    // ---- item search

    @Test
    void startsWithComesBeforeContainsAndBothAreCaseInsensitive() {
        assertThat(names(itemService.search(employee1(), "zq", ItemSearchField.NAME)))
                .containsExactly(
                        "Zq 100%_pure", "Zq Alpha Bolt", "Zq Gamma Nut", "Bolt Zq Beta"); // starts with, then contains
        assertThat(names(itemService.search(employee1(), "BOLT", ItemSearchField.NAME)))
                .startsWith("Bolt Zq Beta")
                .contains("Zq Alpha Bolt");
        assertThat(names(itemService.search(employee1(), "bolt", null))).startsWith("Bolt Zq Beta");
    }

    @Test
    void fieldRestrictsTheMatchToNameOrCode() {
        assertThat(names(itemService.search(employee1(), "SRCH-00", ItemSearchField.NAME)))
                .isEmpty();
        assertThat(names(itemService.search(employee1(), "SRCH-00", ItemSearchField.CODE)))
                .containsExactly("Zq Alpha Bolt", "Bolt Zq Beta", "Zq Gamma Nut", "Zq 100%_pure");
        assertThat(itemService
                        .search(employee1(), "SRCH-001", ItemSearchField.CODE)
                        .items()
                        .getFirst()
                        .itemCode())
                .isEqualTo("SRCH-001");
        // No field: both are searched.
        assertThat(names(itemService.search(employee1(), "SRCH-003", null))).containsExactly("Zq Gamma Nut");
    }

    @Test
    void wildcardsMatchLiterallyInTheSearch() {
        assertThat(names(itemService.search(employee1(), "100%_", ItemSearchField.NAME)))
                .containsExactly("Zq 100%_pure");
        assertThat(names(itemService.search(employee1(), "%", ItemSearchField.NAME)))
                .containsExactly("Zq 100%_pure");
        assertThat(names(itemService.search(employee1(), "_", ItemSearchField.NAME)))
                .containsExactly("Zq 100%_pure");
    }

    @Test
    void anEmptyQueryReturnsTheFirstTwentyWithHasMore() {
        ItemSearchResponse result = itemService.search(employee1(), "", null);
        assertThat(result.items()).hasSize(20);
        assertThat(result.hasMore()).isTrue();
        assertThat(names(result)).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER.thenComparing(String::compareTo));
    }

    @Test
    void inactiveItemsAreNeverReturnedAndHasMoreIsFalseForAShortList() {
        Item hidden = items.findByItemCode("SRCH-004").orElseThrow();
        jdbc.update("UPDATE item_master SET is_active = FALSE WHERE id = ?", hidden.getId());
        try {
            ItemSearchResponse result = itemService.search(employee1(), "zq", ItemSearchField.NAME);
            assertThat(names(result)).containsExactly("Zq Alpha Bolt", "Zq Gamma Nut", "Bolt Zq Beta");
            assertThat(result.hasMore()).isFalse();
        } finally {
            jdbc.update("UPDATE item_master SET is_active = TRUE WHERE id = ?", hidden.getId());
        }
    }

    @Test
    void itemOptionsCarryTheDefaultUnit() {
        ItemOptionResponse option = itemService
                .search(employee1(), "SRCH-001", ItemSearchField.CODE)
                .items()
                .getFirst();
        assertThat(option.defaultUnit()).isEqualTo("NOS");
    }

    @Test
    void onlyUsersWhoCanCreateOrEditMaySearch() {
        assertFails(() -> itemService.search(purchase(), "zq", null), ErrorCode.FORBIDDEN);
        assertFails(() -> itemService.search(store(), "zq", null), ErrorCode.FORBIDDEN);
        assertFails(() -> itemService.search(null, "zq", null), ErrorCode.UNAUTHENTICATED);
        assertThat(names(itemService.search(admin(), "SRCH-001", ItemSearchField.CODE)))
                .hasSize(1);
        assertFieldError(
                () -> itemService.search(employee1(), "x".repeat(101), null),
                ErrorCode.VALIDATION_FAILED,
                "q",
                "Search is too long.");
    }

    // ---- stock

    @Test
    void stockReturnsOneEntryPerIdInOrderWithNullForUnknown() {
        Item a = items.findByItemCode("SRCH-001").orElseThrow();
        Item b = items.findByItemCode("SRCH-002").orElseThrow();
        jdbc.update(
                "INSERT INTO stock_master (item_code, current_quantity, updated_at) VALUES (?, 5.5, now()) ON CONFLICT (item_code) DO UPDATE SET current_quantity = 5.5",
                a.getItemCode());
        jdbc.update("DELETE FROM stock_master WHERE item_code = ?", b.getItemCode());

        List<StockEntryResponse> stock = itemService.stock(employee1(), List.of(b.getId(), a.getId(), 999_999L));

        assertThat(stock).extracting(StockEntryResponse::itemId).containsExactly(b.getId(), a.getId(), 999_999L);
        assertThat(stock.get(0).quantity()).isNull(); // Not available, never 0
        assertThat(stock.get(1).quantity()).isEqualTo("5.500");
        assertThat(stock.get(1).updatedAt()).isNotNull();
        assertThat(stock.get(2).quantity()).isNull();
    }

    @Test
    void stockValidatesItsIds() {
        assertFieldError(
                () -> itemService.stock(employee1(), List.of()),
                ErrorCode.VALIDATION_FAILED,
                "itemIds",
                "Select at least one item.");
        assertFieldError(
                () -> itemService.stock(
                        employee1(),
                        java.util.stream.LongStream.rangeClosed(1, 201).boxed().toList()),
                ErrorCode.VALIDATION_FAILED,
                "itemIds",
                "Too many items requested.");
        assertFieldError(
                () -> itemService.stock(employee1(), List.of(0L)),
                ErrorCode.VALIDATION_FAILED,
                "itemIds",
                "Select a valid item.");
        assertThat(itemService.stock(
                        employee1(),
                        java.util.stream.LongStream.rangeClosed(1, 200).boxed().toList()))
                .hasSize(200);
        assertFails(() -> itemService.stock(store(), List.of(1L)), ErrorCode.FORBIDDEN);
    }

    // ---- meta

    @Test
    void metaListsActiveMastersUnitsStatusesAndSettings() {
        MetaResponse meta = metaService.meta(employee1());

        assertThat(meta.departments()).extracting("code").contains("PRODUCTION", "MAINTENANCE");
        assertThat(meta.departments()).extracting("name").isSorted();
        assertThat(meta.indentTypes()).allSatisfy(t -> assertThat(t.code()).isEqualTo(t.name()));
        assertThat(meta.statuses()).extracting("code").containsExactly("DRAFT", "SUBMITTED");
        assertThat(meta.statuses()).extracting("isEditable").containsExactly(true, false);
        assertThat(meta.settings().appTimezone()).isEqualTo("Asia/Kolkata");
        assertThat(meta.settings().allowDuplicateItems()).isFalse();
        assertThat(meta.settings().today()).isEqualTo(TODAY);

        List<String> unitsInDb =
                jdbc.queryForList("SELECT DISTINCT unit FROM item_master WHERE is_active", String.class);
        assertThat(meta.units()).containsExactlyInAnyOrderElementsOf(unitsInDb);
        assertThat(meta.units()).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
    }

    @Test
    void inactiveMastersAreLeftOutOfMeta() {
        Long id = departmentId("STORES");
        jdbc.update("UPDATE department_master SET is_active = FALSE WHERE id = ?", id);
        try {
            assertThat(metaService.meta(employee1()).departments())
                    .extracting("code")
                    .doesNotContain("STORES");
        } finally {
            jdbc.update("UPDATE department_master SET is_active = TRUE WHERE id = ?", id);
        }
    }

    // ---- /api/me

    @Test
    void meReturnsTheUserAndTheirActions() throws Exception {
        mvc.perform(get("/api/me")
                        .with(jwt().jwt(j -> j.subject("amit.patil@ex.com")
                                .claim("role", "DEPARTMENT_EMPLOYEE")
                                .claim("name", "Amit Patil")
                                .claim("dept", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.id").value("amit.patil@ex.com"))
                .andExpect(jsonPath("$.user.name").value("Amit Patil"))
                .andExpect(jsonPath("$.user.roles[0]").value("DEPARTMENT_EMPLOYEE"))
                .andExpect(jsonPath("$.user.departmentId").value(1))
                .andExpect(jsonPath("$.actions")
                        .value(org.hamcrest.Matchers.contains(
                                "indent.view",
                                "indent.create",
                                "indent.edit",
                                "indent.submit",
                                "indent.delete",
                                "indent.export",
                                "indent.print")));
    }

    @Test
    void meForPurchaseHasNoWriteActionsAndNeedsAToken() throws Exception {
        mvc.perform(get("/api/me")
                        .with(jwt().jwt(j -> j.subject("soham.kale@ex.com").claim("role", "PURCHASE_EMPLOYEE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actions")
                        .value(org.hamcrest.Matchers.contains("indent.view", "indent.export", "indent.print")))
                .andExpect(jsonPath("$.user.departmentId").doesNotExist());
        mvc.perform(get("/api/me").accept(MediaType.APPLICATION_JSON)).andExpect(status().isUnauthorized());
    }
}
