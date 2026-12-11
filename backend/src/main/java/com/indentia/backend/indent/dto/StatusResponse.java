package com.indentia.backend.indent.dto;

/** An indent status as the UI needs it. */
public record StatusResponse(String code, String name, boolean isEditable) {}
