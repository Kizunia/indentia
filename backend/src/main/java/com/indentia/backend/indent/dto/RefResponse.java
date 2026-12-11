package com.indentia.backend.indent.dto;

/** A department or an indent type. For an indent type the code is its name (it has no code column). */
public record RefResponse(Long id, String code, String name) {}
