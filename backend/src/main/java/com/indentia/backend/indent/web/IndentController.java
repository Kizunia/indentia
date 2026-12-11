package com.indentia.backend.indent.web;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.indentia.backend.indent.dto.AddLineRequest;
import com.indentia.backend.indent.dto.CreateIndentRequest;
import com.indentia.backend.indent.dto.CreatorsResponse;
import com.indentia.backend.indent.dto.ExpectedNumberResponse;
import com.indentia.backend.indent.dto.ExportRequest;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.dto.IndentListQuery;
import com.indentia.backend.indent.dto.IndentPageResponse;
import com.indentia.backend.indent.dto.UpdateLineRequest;
import com.indentia.backend.indent.dto.UpdateRemarkRequest;
import com.indentia.backend.indent.export.ExportFile;
import com.indentia.backend.indent.export.ExportService;
import com.indentia.backend.indent.service.IndentCommandService;
import com.indentia.backend.indent.service.IndentQueryService;
import com.indentia.backend.security.CurrentUser;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * The indent API (docs/plan/contracts/api.md). Thin on purpose: it resolves the user, calls one service method and
 * returns its DTO. Validation, authorization and every business rule live in the services.
 */
@Tag(name = "Indents", description = "Create, read, edit, submit, delete and export indents")
@RestController
@RequestMapping("/api/indents")
@ApiErrors
class IndentController {

    private final IndentCommandService commands;
    private final IndentQueryService queries;
    private final ExportService exports;

    IndentController(IndentCommandService commands, IndentQueryService queries, ExportService exports) {
        this.commands = commands;
        this.queries = queries;
        this.exports = exports;
    }

    // ---- reads

    @Operation(
            summary = "List indents",
            description =
                    "Filtered, searched and paged (size 10, 20 or 50), newest first. An exact number match is listed first on page 1.")
    @GetMapping
    IndentPageResponse list(
            @Parameter(hidden = true) CurrentUser user, @ParameterObject @ModelAttribute IndentListQuery query) {
        return queries.list(user, query);
    }

    @Operation(summary = "Creators", description = "Distinct creators within the user's view scope, sorted by name.")
    @GetMapping("/creators")
    CreatorsResponse creators(@Parameter(hidden = true) CurrentUser user) {
        return queries.creators(user);
    }

    @Operation(
            summary = "Expected number",
            description = "A preview of the next number with the server's date and time. Reserves nothing.")
    @GetMapping("/next-number")
    ExpectedNumberResponse nextNumber(@Parameter(hidden = true) CurrentUser user) {
        return queries.expectedNumber(user);
    }

    @Operation(
            summary = "Get an indent",
            description = "Header, lines and the permission flags for the signed-in user.")
    @GetMapping("/{indentNumber}")
    IndentDetailResponse get(@Parameter(hidden = true) CurrentUser user, @PathVariable String indentNumber) {
        return queries.get(user, indentNumber);
    }

    // ---- writes

    @Operation(
            summary = "Create an indent",
            description = "Creates a Draft, or a Draft submitted in the same transaction when submit is true.")
    @ApiResponse(responseCode = "201", description = "Created; Location points at the new indent")
    @PostMapping
    ResponseEntity<IndentDetailResponse> create(
            @Parameter(hidden = true) CurrentUser user, @RequestBody CreateIndentRequest request) {
        IndentDetailResponse created = commands.create(user, request);
        return ResponseEntity.created(URI.create("/api/indents/" + created.indentNumber()))
                .body(created);
    }

    @Operation(summary = "Change the remark of a Draft")
    @PatchMapping("/{indentNumber}")
    IndentDetailResponse updateRemark(
            @Parameter(hidden = true) CurrentUser user,
            @PathVariable String indentNumber,
            @RequestBody UpdateRemarkRequest request) {
        return commands.updateRemark(user, indentNumber, request);
    }

    @Operation(summary = "Add a line to a Draft")
    @PostMapping("/{indentNumber}/items")
    IndentDetailResponse addLine(
            @Parameter(hidden = true) CurrentUser user,
            @PathVariable String indentNumber,
            @RequestBody AddLineRequest request) {
        return commands.addLine(user, indentNumber, request);
    }

    @Operation(summary = "Change a line of a Draft", description = "Send at least one field besides version.")
    @PatchMapping("/{indentNumber}/items/{lineId}")
    IndentDetailResponse updateLine(
            @Parameter(hidden = true) CurrentUser user,
            @PathVariable String indentNumber,
            @PathVariable Long lineId,
            @RequestBody UpdateLineRequest request) {
        return commands.updateLine(user, indentNumber, lineId, request);
    }

    @Operation(summary = "Remove a line of a Draft", description = "The last line cannot be removed (INDENT_EMPTY).")
    @DeleteMapping("/{indentNumber}/items/{lineId}")
    IndentDetailResponse deleteLine(
            @Parameter(hidden = true) CurrentUser user,
            @PathVariable String indentNumber,
            @PathVariable Long lineId,
            @Parameter(description = "The version token from the last response") @RequestParam String version) {
        return commands.deleteLine(user, indentNumber, lineId, version);
    }

    @Operation(summary = "Submit a Draft", description = "Re-reads and stores the current stock on every line.")
    @PostMapping("/{indentNumber}/submit")
    IndentDetailResponse submit(
            @Parameter(hidden = true) CurrentUser user,
            @PathVariable String indentNumber,
            @RequestBody VersionRequest request) {
        return commands.submit(user, indentNumber, request.version());
    }

    @Operation(summary = "Delete a Draft", description = "A Submitted indent cannot be deleted (NOT_EDITABLE).")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @DeleteMapping("/{indentNumber}")
    ResponseEntity<Void> delete(
            @Parameter(hidden = true) CurrentUser user,
            @PathVariable String indentNumber,
            @Parameter(description = "The version token from the last response") @RequestParam String version) {
        commands.delete(user, indentNumber, version);
        return ResponseEntity.noContent().build();
    }

    // ---- export

    @Operation(
            summary = "Export to Excel",
            description =
                    "An explicit selection (indentNumbers) or everything the filters match (mode filtered). Scope applies.")
    @ApiResponse(
            responseCode = "200",
            description = "The .xlsx file",
            content = @Content(mediaType = ExportFile.CONTENT_TYPE))
    @PostMapping("/export")
    ResponseEntity<StreamingResponseBody> export(
            @Parameter(hidden = true) CurrentUser user, @RequestBody ExportRequest request) throws java.io.IOException {
        ExportFile file = exports.export(user, request); // fails here, before streaming, so no partial file is offered
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(
                ContentDisposition.attachment().filename(file.fileName()).build());
        headers.setContentLength(file.size());
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType(ExportFile.CONTENT_TYPE))
                .body(file::writeTo);
    }

    /** Body of the submit request. */
    record VersionRequest(
            @io.swagger.v3.oas.annotations.media.Schema(example = "2026-12-09T10:15:30.123456Z")
            String version) {}
}
