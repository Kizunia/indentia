package com.indentia.backend.indent.dto;

import java.util.List;

public record UpdateIndentCommand(List<DraftDetailUpdate> details) {}
