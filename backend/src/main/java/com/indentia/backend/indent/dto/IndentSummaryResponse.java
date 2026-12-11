package com.indentia.backend.indent.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import com.indentia.backend.indent.access.IndentPermissions;

public record IndentSummaryResponse(
        String indentNumber,
        String version,
        RefResponse indentType,
        RefResponse department,
        StatusResponse status,
        LocalDate indentDate,
        LocalTime indentTime,
        CreatorResponse createdBy,
        String remark,
        int itemCount,
        Instant createdAt,
        Instant submittedAt,
        IndentPermissions permissions) {}
