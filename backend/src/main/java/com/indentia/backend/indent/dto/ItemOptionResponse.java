package com.indentia.backend.indent.dto;

/** An item as the picker shows it. {@code defaultUnit} is the item's own unit. */
public record ItemOptionResponse(
        Long id, String itemCode, String itemName, String specification, String drawingNumber, String defaultUnit) {}
