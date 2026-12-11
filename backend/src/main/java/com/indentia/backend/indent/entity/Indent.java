package com.indentia.backend.indent.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import org.hibernate.Hibernate;
import org.hibernate.annotations.CreationTimestamp;

import com.indentia.backend.indent.enums.IndentStatus;

@Entity
@Table(name = "indent_master")
public class Indent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "indent_number", nullable = false, unique = true, length = 30)
    private String indentNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "indent_type_id", nullable = false)
    private IndentType indentType;

    @Column(name = "indent_date", nullable = false)
    private LocalDate indentDate;

    @Column(name = "indent_time", nullable = false)
    private LocalTime indentTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(name = "created_by", nullable = false, length = 150)
    private String createdBy;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IndentStatus status = IndentStatus.DRAFT;

    @OneToMany(mappedBy = "indent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<IndentDetail> details = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Also the optimistic-lock version token (ADR 0010); written only through {@link #markUpdated(Instant)}. */
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Indent() {
        // for JPA
    }

    public Indent(
            String indentNumber,
            IndentType indentType,
            LocalDate indentDate,
            LocalTime indentTime,
            Department department,
            String createdBy,
            String remark) {
        this.indentNumber = indentNumber;
        this.indentType = indentType;
        this.indentDate = indentDate;
        this.indentTime = indentTime;
        this.department = department;
        this.createdBy = createdBy;
        this.remark = remark;
        this.status = IndentStatus.DRAFT;
    }

    public Long getId() {
        return id;
    }

    public String getIndentNumber() {
        return indentNumber;
    }

    public IndentType getIndentType() {
        return indentType;
    }

    public void setIndentType(IndentType indentType) {
        this.indentType = indentType;
    }

    public LocalDate getIndentDate() {
        return indentDate;
    }

    public void setIndentDate(LocalDate indentDate) {
        this.indentDate = indentDate;
    }

    public LocalTime getIndentTime() {
        return indentTime;
    }

    public void setIndentTime(LocalTime indentTime) {
        this.indentTime = indentTime;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public IndentStatus getStatus() {
        return status;
    }

    public void submit() {
        this.status = IndentStatus.SUBMITTED;
    }

    public List<IndentDetail> getDetails() {
        return Collections.unmodifiableList(details);
    }

    public void addDetail(IndentDetail detail) {
        details.add(detail);
        detail.setIndent(this);
    }

    public void removeDetail(IndentDetail detail) {
        details.remove(detail);
        detail.setIndent(null);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Touches the header: {@code updated_at} becomes {@code now} cut to microseconds (the column's precision), and
     * is guaranteed to be later than before so the version token changes on every write, even within one tick.
     */
    public void markUpdated(Instant now) {
        Instant candidate = now.truncatedTo(ChronoUnit.MICROS);
        if (updatedAt != null && !candidate.isAfter(updatedAt)) {
            candidate = updatedAt.plus(1, ChronoUnit.MICROS);
        }
        this.updatedAt = candidate;
    }

    /** Safety net for code that saves a new indent without touching it first (for example the seeders). */
    @PrePersist
    void initUpdatedAt() {
        if (updatedAt == null) {
            updatedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) {
            return false;
        }
        Indent other = (Indent) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
