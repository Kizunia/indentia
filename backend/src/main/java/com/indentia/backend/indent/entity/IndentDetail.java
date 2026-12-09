package com.indentia.backend.indent.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.Hibernate;

@Entity
@Table(name = "indent_details_master")
public class IndentDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "indent_id", nullable = false)
    private Indent indent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(name = "item_code", nullable = false, length = 30)
    private String itemCode;

    @Column(name = "item_name", nullable = false, length = 150)
    private String itemName;

    @Column(name = "specification", columnDefinition = "TEXT")
    private String specification;

    @Column(name = "drawing_number", length = 100)
    private String drawingNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(name = "purpose", columnDefinition = "TEXT")
    private String purpose;

    @Column(name = "current_stock_at_entry", nullable = false, precision = 15, scale = 3)
    private BigDecimal currentStockAtEntry;

    @Column(name = "required_quantity", nullable = false, precision = 15, scale = 3)
    private BigDecimal requiredQuantity;

    @Column(name = "required_date", nullable = false)
    private LocalDate requiredDate;

    @Column(name = "unit", nullable = false, length = 30)
    private String unit;

    protected IndentDetail() {
        // for JPA
    }

    public IndentDetail(
            Item item,
            Department department,
            String purpose,
            BigDecimal currentStockAtEntry,
            BigDecimal requiredQuantity,
            LocalDate requiredDate) {
        this.item = item;
        this.itemCode = item.getItemCode();
        this.itemName = item.getItemName();
        this.specification = item.getSpecification();
        this.drawingNumber = item.getDrawingNumber();
        this.unit = item.getUnit();
        this.department = department;
        this.purpose = purpose;
        this.currentStockAtEntry = currentStockAtEntry;
        this.requiredQuantity = requiredQuantity;
        this.requiredDate = requiredDate;
    }

    public Long getId() {
        return id;
    }

    public Indent getIndent() {
        return indent;
    }

    void setIndent(Indent indent) {
        this.indent = indent;
    }

    public Item getItem() {
        return item;
    }

    public String getItemCode() {
        return itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public String getSpecification() {
        return specification;
    }

    public String getDrawingNumber() {
        return drawingNumber;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public BigDecimal getCurrentStockAtEntry() {
        return currentStockAtEntry;
    }

    /** Submit stores the stock as it is at that moment (domain rules: submit). */
    public void setCurrentStockAtEntry(BigDecimal currentStockAtEntry) {
        this.currentStockAtEntry = currentStockAtEntry;
    }

    public BigDecimal getRequiredQuantity() {
        return requiredQuantity;
    }

    public void setRequiredQuantity(BigDecimal requiredQuantity) {
        this.requiredQuantity = requiredQuantity;
    }

    public LocalDate getRequiredDate() {
        return requiredDate;
    }

    public void setRequiredDate(LocalDate requiredDate) {
        this.requiredDate = requiredDate;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) {
            return false;
        }
        IndentDetail other = (IndentDetail) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
