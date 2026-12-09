package com.indentia.backend.indent.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record UpdateIndentCommand(
        Long indentTypeId,
        LocalDate indentDate,
        LocalTime indentTime,
        Long departmentId,
        String createdBy,
        String remark,
        List<IndentDetailInput> details) {}
