package com.indentia.backend.indent.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.indentia.backend.indent.dto.MetaResponse;
import com.indentia.backend.indent.service.MetaService;
import com.indentia.backend.security.CurrentUser;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Meta", description = "Active masters and settings for the screens")
@RestController
@RequestMapping("/api/meta")
@ApiErrors
class MetaController {

    private final MetaService metaService;

    MetaController(MetaService metaService) {
        this.metaService = metaService;
    }

    @Operation(
            summary = "Masters and settings",
            description =
                    "Active departments, indent types, units, statuses and the settings (timezone, duplicate rule, today).")
    @GetMapping
    MetaResponse meta(@Parameter(hidden = true) CurrentUser user) {
        return metaService.meta(user);
    }
}
