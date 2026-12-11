package com.indentia.backend.indent.repository;

import java.util.Collection;

import org.springframework.data.jpa.domain.Specification;

import com.indentia.backend.common.persistence.LikePatterns;
import com.indentia.backend.indent.dto.ItemSearchField;
import com.indentia.backend.indent.entity.Item;

/** Query conditions of the item picker (domain rules: item search). */
public final class ItemSpecs {

    private ItemSpecs() {}

    public static Specification<Item> active() {
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    /** Name and/or code starts with {@code term}, depending on {@code field}. */
    public static Specification<Item> startsWith(ItemSearchField field, String term) {
        return matching(field, LikePatterns.startsWith(term));
    }

    /** Name and/or code contains {@code term}, depending on {@code field}. */
    public static Specification<Item> contains(ItemSearchField field, String term) {
        return matching(field, LikePatterns.contains(term));
    }

    public static Specification<Item> idNotIn(Collection<Long> ids) {
        return ids.isEmpty()
                ? (root, query, cb) -> cb.conjunction()
                : (root, query, cb) -> cb.not(root.get("id").in(ids));
    }

    private static Specification<Item> matching(ItemSearchField field, String pattern) {
        return (root, query, cb) -> {
            var name = cb.like(cb.lower(root.get("itemName")), pattern, LikePatterns.ESCAPE);
            var code = cb.like(cb.lower(root.get("itemCode")), pattern, LikePatterns.ESCAPE);
            return field == ItemSearchField.NAME ? name : field == ItemSearchField.CODE ? code : cb.or(name, code);
        };
    }
}
