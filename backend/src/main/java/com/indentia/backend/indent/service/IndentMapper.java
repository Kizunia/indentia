package com.indentia.backend.indent.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import org.springframework.stereotype.Component;

import com.indentia.backend.indent.access.AccessPolicy;
import com.indentia.backend.indent.access.AuthorizableIndent;
import com.indentia.backend.indent.dto.CreatorResponse;
import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.dto.IndentLineResponse;
import com.indentia.backend.indent.dto.IndentSummaryResponse;
import com.indentia.backend.indent.dto.RefResponse;
import com.indentia.backend.indent.dto.StatusResponse;
import com.indentia.backend.indent.entity.Department;
import com.indentia.backend.indent.entity.Indent;
import com.indentia.backend.indent.entity.IndentDetail;
import com.indentia.backend.indent.entity.IndentType;
import com.indentia.backend.indent.enums.IndentStatus;
import com.indentia.backend.security.CurrentUser;
import com.indentia.backend.user.UserService;

/**
 * Entity to response DTOs. Call it inside a transaction: it reads lazy associations. Creator names are looked up
 * in one batched query per call, and the derived fields follow docs/plan/reference/schema-mapping.md:
 * line numbers are positions, {@code submittedAt} is {@code updated_at} of a Submitted indent, the stock check
 * time of a line is the submission time.
 */
@Component
public class IndentMapper {

    private static final int QUANTITY_SCALE = 3;

    private final AccessPolicy policy;
    private final UserService users;

    public IndentMapper(AccessPolicy policy, UserService users) {
        this.policy = policy;
        this.users = users;
    }

    public IndentDetailResponse toDetail(CurrentUser user, Indent indent) {
        return toDetails(user, List.of(indent)).get(0);
    }

    /** Full responses for several indents, with one batched lookup of the creators' names. */
    public List<IndentDetailResponse> toDetails(CurrentUser user, Collection<Indent> indents) {
        List<Indent> ordered = List.copyOf(indents);
        List<IndentSummaryResponse> summaries = toSummaries(user, ordered);
        List<IndentDetailResponse> result = new ArrayList<>();
        for (int n = 0; n < ordered.size(); n++) {
            Indent indent = ordered.get(n);
            IndentSummaryResponse summary = summaries.get(n);
            List<IndentDetail> details = indent.getDetails();
            List<IndentLineResponse> lines = IntStream.range(0, details.size())
                    .mapToObj(i -> toLine(indent, details.get(i), i + 1))
                    .toList();
            result.add(new IndentDetailResponse(
                    summary.indentNumber(),
                    summary.version(),
                    summary.indentType(),
                    summary.department(),
                    summary.status(),
                    summary.indentDate(),
                    summary.indentTime(),
                    summary.createdBy(),
                    summary.remark(),
                    summary.itemCount(),
                    summary.createdAt(),
                    summary.submittedAt(),
                    summary.permissions(),
                    lines));
        }
        return result;
    }

    public List<IndentSummaryResponse> toSummaries(CurrentUser user, Collection<Indent> indents) {
        Map<String, String> names = users.namesByEmail(
                indents.stream().map(Indent::getCreatedBy).distinct().toList());
        List<IndentSummaryResponse> result = new ArrayList<>();
        for (Indent indent : indents) {
            result.add(toSummary(user, indent, names));
        }
        return result;
    }

    /** The access-policy view of an indent: its creator and every department it touches. */
    public static AuthorizableIndent authorizable(Indent indent) {
        Set<Long> departments = new HashSet<>();
        departments.add(indent.getDepartment().getId());
        indent.getDetails().forEach(d -> departments.add(d.getDepartment().getId()));
        return new AuthorizableIndent(indent.getCreatedBy(), departments);
    }

    /** The name shown for a creator: the user's full name, or the email when there is none. */
    public static CreatorResponse creator(String email, Map<String, String> names) {
        return new CreatorResponse(email, names.getOrDefault(email.toLowerCase(Locale.ROOT), email));
    }

    private IndentSummaryResponse toSummary(CurrentUser user, Indent indent, Map<String, String> names) {
        IndentStatus status = indent.getStatus();
        boolean submitted = status == IndentStatus.SUBMITTED;
        return new IndentSummaryResponse(
                indent.getIndentNumber(),
                VersionToken.of(indent),
                ref(indent.getIndentType()),
                ref(indent.getDepartment()),
                new StatusResponse(status.name(), status.label(), status.isEditable()),
                indent.getIndentDate(),
                indent.getIndentTime(),
                creator(indent.getCreatedBy(), names),
                indent.getRemark(),
                indent.getDetails().size(),
                indent.getCreatedAt(),
                submitted ? indent.getUpdatedAt() : null,
                policy.permissionsFor(user, authorizable(indent), status));
    }

    private static IndentLineResponse toLine(Indent indent, IndentDetail d, int lineNumber) {
        boolean submitted = indent.getStatus() == IndentStatus.SUBMITTED;
        return new IndentLineResponse(
                d.getId(),
                lineNumber,
                d.getItem().getId(),
                d.getItemCode(),
                d.getItemName(),
                d.getSpecification(),
                d.getDrawingNumber(),
                ref(d.getDepartment()),
                d.getPurpose(),
                quantity(d.getCurrentStockAtEntry()),
                submitted ? indent.getUpdatedAt() : null,
                quantity(d.getRequiredQuantity()),
                d.getUnit(),
                d.getRequiredDate());
    }

    static RefResponse ref(Department department) {
        return new RefResponse(department.getId(), department.getDepartmentCode(), department.getDepartmentName());
    }

    static RefResponse ref(IndentType type) {
        return new RefResponse(type.getId(), type.getName(), type.getName());
    }

    /** Quantities cross the API as strings with three decimals, e.g. {@code "12.500"}. */
    static String quantity(BigDecimal value) {
        return value == null
                ? null
                : value.setScale(QUANTITY_SCALE, java.math.RoundingMode.UNNECESSARY)
                        .toPlainString();
    }
}
