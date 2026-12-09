package com.indentia.backend.indent.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.common.time.BusinessClock;
import com.indentia.backend.common.validation.BeanValidator;
import com.indentia.backend.config.IndentProperties;
import com.indentia.backend.indent.access.AccessPolicy;
import com.indentia.backend.indent.access.Action;
import com.indentia.backend.indent.access.AuthorizableIndent;
import com.indentia.backend.indent.access.IndentScopeSpecs;
import com.indentia.backend.indent.dto.AddLineRequest;
import com.indentia.backend.indent.dto.CreateIndentRequest;
import com.indentia.backend.indent.dto.CreateLineRequest;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.dto.UpdateLineRequest;
import com.indentia.backend.indent.dto.UpdateRemarkRequest;
import com.indentia.backend.indent.entity.Department;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.entity.IndentDetail;
import com.indentia.backend.indent.enums.IndentStatus;
import com.indentia.backend.indent.repository.IndentFilterSpecs;
import com.indentia.backend.indent.repository.IndentRepository;
import com.indentia.backend.security.CurrentUser;

/**
 * Every write on an indent (docs/plan/contracts/domain-rules.md). The order of a write is always: load inside the
 * view scope ({@code NOT_FOUND}) → authorize the action ({@code FORBIDDEN}) → lock the row → status
 * ({@code NOT_EDITABLE}) → version ({@code VERSION_CONFLICT}) → change → touch the header.
 *
 * <p>The client never sends status, creator, number, date, time, stock or item snapshots (R10).
 */
@Service
public class IndentCommandService {

    private static final Logger log = LoggerFactory.getLogger(IndentCommandService.class);

    private static final String DATE_BEFORE_INDENT = "Required date cannot be before the indent date.";

    private final IndentRepository indents;
    private final AccessPolicy policy;
    private final BeanValidator validator;
    private final MasterLookup masters;
    private final IndentLineFactory lines;
    private final IndentLock lock;
    private final NumberingService numbering;
    private final StockProvider stockProvider;
    private final IndentMapper mapper;
    private final BusinessClock businessClock;
    private final Clock clock;
    private final IndentProperties properties;
    private final TransactionTemplate transaction;

    public IndentCommandService(
            IndentRepository indents,
            AccessPolicy policy,
            BeanValidator validator,
            MasterLookup masters,
            IndentLineFactory lines,
            IndentLock lock,
            NumberingService numbering,
            StockProvider stockProvider,
            IndentMapper mapper,
            BusinessClock businessClock,
            Clock clock,
            IndentProperties properties,
            PlatformTransactionManager transactionManager) {
        this.indents = indents;
        this.policy = policy;
        this.validator = validator;
        this.masters = masters;
        this.lines = lines;
        this.lock = lock;
        this.numbering = numbering;
        this.stockProvider = stockProvider;
        this.mapper = mapper;
        this.businessClock = businessClock;
        this.clock = clock;
        this.properties = properties;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    // ------------------------------------------------------------------ create

    /**
     * Creates a Draft, or a Draft submitted in the same transaction when {@code submit} is set (which needs both the
     * create and the submit permission). Stock is read before the transaction; the number is allocated last.
     */
    public IndentDetailResponse create(CurrentUser user, CreateIndentRequest request) {
        policy.authorize(user, Action.VIEW);
        policy.authorize(user, Action.CREATE);
        if (request.items() == null || request.items().isEmpty()) {
            throw new AppException(ErrorCode.INDENT_EMPTY);
        }
        validator.validate(request);
        if (request.submitRequested()) {
            requireSubmitPermission(user, request);
        }

        ZonedDateTime now = businessClock.now();
        LocalDate indentDate = now.toLocalDate();
        Map<String, String> dateErrors = requiredDateErrors(request.items(), indentDate);
        if (!dateErrors.isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_FAILED, dateErrors);
        }
        assertNoDuplicates(request.items(), Set.of(), "items");

        Map<Long, StockEntry> stock = stockProvider.getStock(
                request.items().stream().map(CreateLineRequest::itemId).toList());

        try {
            return transaction.execute(status -> createInTransaction(user, request, stock, now));
        } catch (DataIntegrityViolationException ex) {
            // A duplicate number is the only race here; try the whole create once more (domain rules: create).
            log.warn(
                    "Create hit a constraint violation, retrying once: {}",
                    ex.getMostSpecificCause().getMessage());
            return transaction.execute(status -> createInTransaction(user, request, stock, now));
        }
    }

    private IndentDetailResponse createInTransaction(
            CurrentUser user, CreateIndentRequest request, Map<Long, StockEntry> stock, ZonedDateTime now) {
        var indentType = masters.indentType(request.indentTypeId(), "indentTypeId");
        Department department = masters.department(request.departmentId(), "departmentId");
        List<IndentDetail> details = new ArrayList<>();
        for (int i = 0; i < request.items().size(); i++) {
            details.add(lines.build(request.items().get(i), "items." + i, department, stock));
        }

        LocalDate indentDate = now.toLocalDate();
        // Allocated last, so the counter row is locked for as short a time as possible.
        String number = numbering.nextIndentNumber(indentDate);
        Indent indent = new Indent(
                number,
                indentType,
                indentDate,
                now.toLocalTime().truncatedTo(ChronoUnit.SECONDS),
                department,
                user.email().toLowerCase(),
                TextCleaner.clean(request.remark()));
        details.forEach(indent::addDetail);
        indent.markUpdated(clock.instant());
        logTransition(indent, null, IndentStatus.DRAFT, user);
        if (request.submitRequested()) {
            indent.submit();
            logTransition(indent, IndentStatus.DRAFT, IndentStatus.SUBMITTED, user);
        }
        indents.saveAndFlush(indent);
        return mapper.toDetail(user, indent);
    }

    // ------------------------------------------------------------------ edit

    @Transactional
    public IndentDetailResponse updateRemark(CurrentUser user, String indentNumber, UpdateRemarkRequest request) {
        validator.validate(request);
        Indent indent = loadForEdit(user, indentNumber);
        indent = lock.lockForWrite(indent, request.version());
        indent.setRemark(TextCleaner.clean(request.remark()));
        touch(indent);
        return mapper.toDetail(user, indent);
    }

    @Transactional
    public IndentDetailResponse addLine(CurrentUser user, String indentNumber, AddLineRequest request) {
        validator.validate(request);
        Indent indent = loadForEdit(user, indentNumber);
        CreateLineRequest line = request.line();
        // Stock is read before the row lock is taken.
        Map<Long, StockEntry> stock = stockProvider.getStock(List.of(line.itemId()));
        indent = lock.lockForWrite(indent, request.version());

        if (line.requiredDate().isBefore(indent.getIndentDate())) {
            throw AppException.validation("line.requiredDate", DATE_BEFORE_INDENT);
        }
        assertNoDuplicates(List.of(line), existingItemIds(indent), "line");
        indent.addDetail(lines.build(line, "line", indent.getDepartment(), stock));
        touch(indent);
        indents.flush();
        return mapper.toDetail(user, indent);
    }

    @Transactional
    public IndentDetailResponse updateLine(
            CurrentUser user, String indentNumber, Long lineId, UpdateLineRequest request) {
        validator.validate(request);
        if (!request.hasChange()) {
            throw AppException.validation("purpose", "Provide at least one field to change.");
        }
        Indent indent = loadForEdit(user, indentNumber);
        indent = lock.lockForWrite(indent, request.version());
        IndentDetail line = findLine(indent, lineId);

        if (request.requiredDate() != null && request.requiredDate().isBefore(indent.getIndentDate())) {
            throw AppException.validation("requiredDate", DATE_BEFORE_INDENT);
        }
        if (request.departmentId() != null) {
            line.setDepartment(masters.department(request.departmentId(), "departmentId"));
        }
        if (request.unit() != null) {
            line.setUnit(masters.unit(request.unit(), "unit"));
        }
        if (request.purpose() != null) {
            line.setPurpose(TextCleaner.clean(request.purpose()));
        }
        if (request.requiredQuantity() != null) {
            line.setRequiredQuantity(IndentLineFactory.quantity(request.requiredQuantity()));
        }
        if (request.requiredDate() != null) {
            line.setRequiredDate(request.requiredDate());
        }
        touch(indent);
        indents.flush();
        return mapper.toDetail(user, indent);
    }

    /** Removes a line, but never the last one ({@code INDENT_EMPTY}, checked after the row lock). */
    @Transactional
    public IndentDetailResponse deleteLine(CurrentUser user, String indentNumber, Long lineId, String version) {
        requireVersion(version);
        Indent indent = loadForEdit(user, indentNumber);
        indent = lock.lockForWrite(indent, version);
        IndentDetail line = findLine(indent, lineId);
        if (indent.getDetails().size() <= 1) {
            throw new AppException(ErrorCode.INDENT_EMPTY);
        }
        indent.removeDetail(line);
        touch(indent);
        indents.flush();
        return mapper.toDetail(user, indent);
    }

    // ------------------------------------------------------------------ submit / delete

    /** The only way an indent leaves Draft. Re-reads stock for every line and stores it. */
    @Transactional
    public IndentDetailResponse submit(CurrentUser user, String indentNumber, String version) {
        requireVersion(version);
        Indent indent = loadVisible(user, indentNumber);
        policy.authorize(user, Action.SUBMIT, authorizable(indent));
        Map<Long, StockEntry> stock = stockProvider.getStock(
                indent.getDetails().stream().map(d -> d.getItem().getId()).toList());
        indent = lock.lockForWrite(indent, version);

        for (IndentDetail line : indent.getDetails()) {
            StockEntry entry = stock.getOrDefault(
                    line.getItem().getId(),
                    StockEntry.unavailable(line.getItem().getId()));
            line.setCurrentStockAtEntry(entry.snapshotQuantity());
        }
        indent.submit();
        touch(indent);
        logTransition(indent, IndentStatus.DRAFT, IndentStatus.SUBMITTED, user);
        indents.flush();
        return mapper.toDetail(user, indent);
    }

    /** Removes a Draft and its lines for good. Its number is never reused: the counter only moves forward. */
    @Transactional
    public void delete(CurrentUser user, String indentNumber, String version) {
        requireVersion(version);
        Indent indent = loadVisible(user, indentNumber);
        policy.authorize(user, Action.DELETE, authorizable(indent));
        indent = lock.lockForWrite(indent, version);
        indents.delete(indent);
        log.info("indent_deleted number={} actor={}", indent.getIndentNumber(), user.email());
    }

    // ------------------------------------------------------------------ helpers

    /** Loads the indent inside the user's view scope and checks the edit permission. */
    private Indent loadForEdit(CurrentUser user, String indentNumber) {
        Indent indent = loadVisible(user, indentNumber);
        policy.authorize(user, Action.EDIT, authorizable(indent));
        return indent;
    }

    private Indent loadVisible(CurrentUser user, String indentNumber) {
        policy.authorize(user, Action.VIEW);
        Specification<Indent> visible = IndentScopeSpecs.forScope(policy.scopeFor(user, Action.VIEW), user)
                .and(IndentFilterSpecs.numberEquals(indentNumber == null ? "" : indentNumber.trim()));
        return indents.findAll(visible).stream().findFirst().orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));
    }

    private static AuthorizableIndent authorizable(Indent indent) {
        return IndentMapper.authorizable(indent);
    }

    private static IndentDetail findLine(Indent indent, Long lineId) {
        return indent.getDetails().stream()
                .filter(d -> d.getId().equals(lineId))
                .findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));
    }

    private void touch(Indent indent) {
        indent.markUpdated(clock.instant());
    }

    private static Set<Long> existingItemIds(Indent indent) {
        Set<Long> ids = new HashSet<>();
        indent.getDetails().forEach(d -> ids.add(d.getItem().getId()));
        return ids;
    }

    /** A line may not be submitted if the user could not also submit the indent being created. */
    private void requireSubmitPermission(CurrentUser user, CreateIndentRequest request) {
        Set<Long> departments = new HashSet<>();
        departments.add(request.departmentId());
        request.items()
                .forEach(l -> departments.add(l.departmentId() != null ? l.departmentId() : request.departmentId()));
        if (!policy.can(user, Action.SUBMIT, new AuthorizableIndent(user.email(), departments))) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
    }

    private static Map<String, String> requiredDateErrors(List<CreateLineRequest> items, LocalDate indentDate) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).requiredDate().isBefore(indentDate)) {
                errors.put("items." + i + ".requiredDate", DATE_BEFORE_INDENT);
            }
        }
        return errors;
    }

    /** Domain rules: the same item twice is {@code DUPLICATE_ITEM} unless the flag allows it. */
    private void assertNoDuplicates(List<CreateLineRequest> requested, Set<Long> existing, String basePath) {
        if (properties.allowDuplicateItems()) {
            return;
        }
        Set<Long> seen = new HashSet<>(existing);
        for (int i = 0; i < requested.size(); i++) {
            if (!seen.add(requested.get(i).itemId())) {
                String field = "line".equals(basePath) ? "line.itemId" : basePath + "." + i + ".itemId";
                throw new AppException(ErrorCode.DUPLICATE_ITEM, Map.of(field, "This item is already in the indent."));
            }
        }
    }

    private static void logTransition(Indent indent, IndentStatus from, IndentStatus to, CurrentUser user) {
        log.info("indent_status number={} from={} to={} actor={}", indent.getIndentNumber(), from, to, user.email());
    }

    private static void requireVersion(String version) {
        if (version == null || version.isBlank()) {
            throw AppException.validation("version", "Version is required.");
        }
    }
}
