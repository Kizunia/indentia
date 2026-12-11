package com.indentia.backend.indent.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.common.exception.AppException;
import com.indentia.backend.common.exception.ErrorCode;
import com.indentia.backend.common.time.BusinessClock;
import com.indentia.backend.common.validation.BeanValidator;
import com.indentia.backend.indent.access.AccessPolicy;
import com.indentia.backend.indent.access.Action;
import com.indentia.backend.indent.access.IndentScopeSpecs;
import com.indentia.backend.indent.dto.CreatorResponse;
import com.indentia.backend.indent.dto.CreatorsResponse;
import com.indentia.backend.indent.dto.ExpectedNumberResponse;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.dto.IndentListQuery;
import com.indentia.backend.indent.dto.IndentPageResponse;
import com.indentia.backend.indent.dto.IndentSummaryResponse;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.repository.IndentFilterSpecs;
import com.indentia.backend.indent.repository.IndentRepository;
import com.indentia.backend.security.CurrentUser;
import com.indentia.backend.user.UserService;

/** Every read of indents. Results are limited to the user's view scope in SQL, so out-of-scope rows are never read. */
@Service
@Transactional(readOnly = true)
public class IndentQueryService {

    private static final Sort LIST_ORDER = Sort.by(Sort.Order.desc("indentDate"), Sort.Order.desc("id"));

    private final IndentRepository indents;
    private final AccessPolicy policy;
    private final BeanValidator validator;
    private final IndentMapper mapper;
    private final NumberingService numbering;
    private final BusinessClock businessClock;
    private final UserService users;

    public IndentQueryService(
            IndentRepository indents,
            AccessPolicy policy,
            BeanValidator validator,
            IndentMapper mapper,
            NumberingService numbering,
            BusinessClock businessClock,
            UserService users) {
        this.indents = indents;
        this.policy = policy;
        this.validator = validator;
        this.mapper = mapper;
        this.numbering = numbering;
        this.businessClock = businessClock;
        this.users = users;
    }

    /** One indent by number. Missing or outside the view scope is {@code NOT_FOUND}. */
    public IndentDetailResponse get(CurrentUser user, String indentNumber) {
        policy.authorize(user, Action.VIEW);
        Specification<Indent> visible =
                scope(user, Action.VIEW).and(IndentFilterSpecs.numberEquals(indentNumber.trim()));
        Indent indent = indents.findOne(visible).orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));
        return mapper.toDetail(user, indent);
    }

    /**
     * Filtered, searched, paged list, newest first. With a search term the indent whose number equals it is listed
     * first on page one, then the partial matches, and the paging counts the combined set.
     */
    public IndentPageResponse list(CurrentUser user, IndentListQuery query) {
        policy.authorize(user, Action.VIEW);
        validateQuery(query);
        int page = query.pageOrFirst();
        Specification<Indent> base = scope(user, Action.VIEW).and(IndentFilterSpecs.filters(query));
        Specification<Indent> matching =
                query.search() == null ? base : base.and(IndentFilterSpecs.numberContains(query.search()));

        Optional<Indent> exact = query.search() == null
                ? Optional.empty()
                : indents.findOne(base.and(IndentFilterSpecs.numberEquals(query.search())));
        Specification<Indent> rest = exact.isPresent()
                ? matching.and(
                        (root, q, cb) -> cb.notEqual(root.get("id"), exact.get().getId()))
                : matching;

        int size = query.sizeOrDefault();
        long offset = (long) (page - 1) * size - (exact.isPresent() ? 1 : 0);
        int take = page == 1 && exact.isPresent() ? size - 1 : size;
        long total = indents.count(matching);
        List<Indent> rows = indents.findAll(rest, new OffsetPageable(Math.max(offset, 0), take, LIST_ORDER))
                .getContent();

        List<Indent> ordered = new java.util.ArrayList<>();
        if (page == 1) {
            exact.ifPresent(ordered::add);
        }
        ordered.addAll(rows);
        List<IndentSummaryResponse> items = mapper.toSummaries(user, ordered);
        return new IndentPageResponse(items, total, page, size);
    }

    /** The distinct creators within the user's view scope, sorted by name, for the Created By filter. */
    public CreatorsResponse creators(CurrentUser user) {
        policy.authorize(user, Action.VIEW);
        List<String> emails = indents.findDistinctCreators(scope(user, Action.VIEW));
        Map<String, String> names = users.namesByEmail(emails);
        Map<String, CreatorResponse> byEmail = new HashMap<>();
        emails.forEach(email -> byEmail.putIfAbsent(email.toLowerCase(), IndentMapper.creator(email, names)));
        List<CreatorResponse> sorted = byEmail.values().stream()
                .sorted(Comparator.comparing((CreatorResponse c) -> c.name().toLowerCase())
                        .thenComparing(CreatorResponse::id))
                .toList();
        return new CreatorsResponse(sorted);
    }

    /** A preview of the next number and the date and time it would carry. It reserves nothing. */
    public ExpectedNumberResponse expectedNumber(CurrentUser user) {
        policy.authorize(user, Action.CREATE);
        var now = businessClock.now();
        LocalDate today = now.toLocalDate();
        return new ExpectedNumberResponse(numbering.previewIndentNumber(today), today, businessClock.nowTime());
    }

    /** The scope-and-filter condition of a list, for callers that read the same rows (the export). */
    public Specification<Indent> listSpecification(CurrentUser user, Action action, IndentListQuery query) {
        Specification<Indent> spec = scope(user, action).and(IndentFilterSpecs.filters(query));
        return query.search() == null ? spec : spec.and(IndentFilterSpecs.numberContains(query.search()));
    }

    private Specification<Indent> scope(CurrentUser user, Action action) {
        return IndentScopeSpecs.forScope(policy.scopeFor(user, action), user);
    }

    private void validateQuery(IndentListQuery query) {
        validator.validate(query);
        LocalDate today = businessClock.today();
        Map<String, String> errors = new java.util.LinkedHashMap<>();
        if (query.dateFrom() != null
                && query.dateTo() != null
                && query.dateFrom().isAfter(query.dateTo())) {
            errors.put("dateTo", "The 'to' date must not be before the 'from' date.");
        }
        String future = "Indent creation date cannot be in the future.";
        if (query.date() != null && query.date().isAfter(today)) {
            errors.put("date", future);
        }
        if (query.dateFrom() != null && query.dateFrom().isAfter(today)) {
            errors.put("dateFrom", future);
        }
        if (query.dateTo() != null && query.dateTo().isAfter(today)) {
            errors.putIfAbsent("dateTo", future);
        }
        if (query.size() != null && !IndentListQuery.PAGE_SIZES.contains(query.size())) {
            errors.put("size", "Page size must be 10, 20 or 50.");
        }
        if (!errors.isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_FAILED, errors);
        }
    }
}
