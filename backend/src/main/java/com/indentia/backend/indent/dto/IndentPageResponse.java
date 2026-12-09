package com.indentia.backend.indent.dto;

import java.util.List;

public record IndentPageResponse(List<IndentSummaryResponse> items, long total, int page, int pageSize) {}
