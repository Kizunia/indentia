package com.indentia.backend.indent.dto;

import java.util.List;

public record ItemSearchResponse(List<ItemOptionResponse> items, boolean hasMore) {}
