package com.indentia.backend.indent.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** A preview: nothing is reserved, so the number finally assigned may differ. */
public record ExpectedNumberResponse(String expectedNumber, LocalDate indentDate, LocalTime indentTime) {}
