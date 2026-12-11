package com.indentia.backend.indent.export;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.common.time.BusinessClock;
import com.indentia.backend.common.validation.BeanValidator;
import com.indentia.backend.config.IndentProperties;
import com.indentia.backend.indent.access.AccessPolicy;
import com.indentia.backend.indent.access.Action;
import com.indentia.backend.indent.access.IndentScopeSpecs;
import com.indentia.backend.indent.dto.ExportRequest;
import com.indentia.backend.indent.dto.IndentListQuery;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.repository.IndentFilterSpecs;
import com.indentia.backend.indent.repository.IndentRepository;
import com.indentia.backend.indent.service.IndentMapper;
import com.indentia.backend.indent.service.IndentQueryService;
import com.indentia.backend.security.CurrentUser;

/**
 * Builds the Excel export (docs/plan/contracts/export.md). Only the ids are selected up front; the indents are
 * loaded in batches of {@code app.indent.export-batch-size}, written, and dropped from the persistence context, so
 * memory stays flat. The workbook goes to a temp file first: if anything fails before streaming starts the caller
 * gets {@code EXPORT_FAILED} and no partial file.
 */
@Service
public class ExportService {

    private static final Logger log = LoggerFactory.getLogger(ExportService.class);

    private final IndentRepository indents;
    private final IndentQueryService queries;
    private final IndentMapper mapper;
    private final AccessPolicy policy;
    private final BeanValidator validator;
    private final BusinessClock businessClock;
    private final IndentProperties properties;
    private final EntityManager entityManager;

    public ExportService(
            IndentRepository indents,
            IndentQueryService queries,
            IndentMapper mapper,
            AccessPolicy policy,
            BeanValidator validator,
            BusinessClock businessClock,
            IndentProperties properties,
            EntityManager entityManager) {
        this.indents = indents;
        this.queries = queries;
        this.mapper = mapper;
        this.policy = policy;
        this.validator = validator;
        this.businessClock = businessClock;
        this.properties = properties;
        this.entityManager = entityManager;
    }

    /**
     * @throws AppException {@code FORBIDDEN} without the export permission, {@code VALIDATION_FAILED} for a bad
     *     request, {@code NOT_FOUND} when an explicit selection resolves to no visible indent,
     *     {@code EXPORT_FAILED} when the file cannot be built
     */
    @Transactional(readOnly = true)
    public ExportFile export(CurrentUser user, ExportRequest request) {
        policy.authorize(user, Action.VIEW);
        policy.authorize(user, Action.EXPORT);
        Specification<Indent> spec = specification(user, request);

        List<Long> ids = indents.findIdsNewestFirst(spec);
        if (ids.isEmpty() && !request.isFiltered()) {
            throw new AppException(ErrorCode.NOT_FOUND);
        }

        Path file = null;
        try {
            file = Files.createTempFile("indents-", ".xlsx");
            try (IndentWorkbookWriter writer = new IndentWorkbookWriter(properties.zoneId());
                    OutputStream out = Files.newOutputStream(file)) {
                int batchSize = properties.exportBatchSize();
                for (int from = 0; from < ids.size(); from += batchSize) {
                    List<Long> batch = ids.subList(from, Math.min(from + batchSize, ids.size()));
                    mapper.toDetails(user, load(batch)).forEach(writer::add);
                    entityManager.clear();
                }
                writer.writeTo(out);
            }
            return new ExportFile(file, "indents-" + businessClock.fileStamp() + ".xlsx");
        } catch (IOException | RuntimeException ex) {
            if (file != null) {
                new ExportFile(file, "").discard();
            }
            if (ex instanceof AppException app) {
                throw app;
            }
            log.error("Export failed", ex);
            throw new AppException(ErrorCode.EXPORT_FAILED);
        }
    }

    /** Scope of the export action plus the selection, never more than the user may export. */
    private Specification<Indent> specification(CurrentUser user, ExportRequest request) {
        validate(request);
        if (request.isFiltered()) {
            return queries.listSpecification(
                    user, Action.EXPORT, request.filters() == null ? IndentListQuery.none() : request.filters());
        }
        List<String> numbers =
                request.indentNumbers().stream().map(String::trim).toList();
        return IndentScopeSpecs.forScope(policy.scopeFor(user, Action.EXPORT), user)
                .and(IndentFilterSpecs.numberIn(numbers));
    }

    private void validate(ExportRequest request) {
        if (request.isFiltered()) {
            if (request.indentNumbers() != null) {
                throw AppException.validation("indentNumbers", "Use either a selection or filters, not both.");
            }
            IndentListQuery filters = request.filters() == null ? IndentListQuery.none() : request.filters();
            validator.validate(filters);
            return;
        }
        if (request.mode() != null || request.filters() != null) {
            throw AppException.validation("mode", "Use mode \"filtered\" with filters.");
        }
        if (request.indentNumbers() == null || request.indentNumbers().isEmpty()) {
            throw AppException.validation("indentNumbers", "Select at least one indent to export.");
        }
        if (request.indentNumbers().stream().anyMatch(n -> n == null || n.isBlank() || n.length() > 30)) {
            throw AppException.validation("indentNumbers", "Select at least one indent to export.");
        }
    }

    private List<Indent> load(List<Long> batch) {
        Map<Long, Indent> byId = new HashMap<>();
        indents.findAllByIdIn(batch).forEach(i -> byId.put(i.getId(), i));
        return batch.stream().map(byId::get).filter(java.util.Objects::nonNull).toList();
    }
}
