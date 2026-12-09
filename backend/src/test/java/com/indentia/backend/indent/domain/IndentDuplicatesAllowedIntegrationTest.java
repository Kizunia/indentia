package com.indentia.backend.indent.domain;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import com.indentia.backend.indent.dto.AddLineRequest;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.entity.Item;

import static org.assertj.core.api.Assertions.assertThat;

/** With {@code app.indent.allow-duplicate-items=true} the same item may appear more than once (BR-09 is configurable). */
@TestPropertySource(properties = "app.indent.allow-duplicate-items=true")
class IndentDuplicatesAllowedIntegrationTest extends DomainIntegrationTest {

    @Test
    void theSameItemCanBeOnTwoLinesAtCreateAndWhenAddingALine() {
        Item item = nextItem();
        IndentDetailResponse created = commands.create(employee1(), request(false, line(item), line(item)));
        assertThat(created.items()).hasSize(2);

        IndentDetailResponse added = commands.addLine(
                employee1(), created.indentNumber(), new AddLineRequest(created.version(), line(item)));
        assertThat(added.items()).hasSize(3);
        assertThat(added.items()).extracting("itemCode").containsOnly(item.getItemCode());
    }
}
