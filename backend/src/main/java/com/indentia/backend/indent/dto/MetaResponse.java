package com.indentia.backend.indent.dto;

import java.time.LocalDate;
import java.util.List;

/** Active masters and settings the screens need. */
public record MetaResponse(
        List<RefResponse> departments,
        List<RefResponse> indentTypes,
        List<String> units,
        List<StatusResponse> statuses,
        Settings settings) {

    /** @param today today's date in the business time zone */
    public record Settings(String appTimezone, boolean allowDuplicateItems, LocalDate today) {}
}
