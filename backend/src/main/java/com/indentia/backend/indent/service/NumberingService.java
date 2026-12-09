package com.indentia.backend.indent.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.config.IndentProperties;

/**
 * Generates concurrency-safe business codes backed by PostgreSQL sequences and counter tables.
 * An indent number is {@code <prefix>YYYYMMDD-####} with a counter per day; the prefix is
 * {@code app.indent.indent-number-prefix} (PROVISIONAL, DEC-010).
 */
@Service
public class NumberingService {

    private static final DateTimeFormatter INDENT_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    private final EntityManager entityManager;
    private final IndentProperties properties;

    public NumberingService(EntityManager entityManager, IndentProperties properties) {
        this.entityManager = entityManager;
        this.properties = properties;
    }

    @Transactional
    public String nextItemCode() {
        Number seq = (Number) entityManager
                .createNativeQuery("SELECT nextval('seq_item_code')")
                .getSingleResult();
        return String.format("ITM-%06d", seq.longValue());
    }

    /** Allocates the next number of the day. Call it inside the transaction that saves the indent, so a rollback gives the number back. */
    @Transactional(propagation = Propagation.MANDATORY)
    public String nextIndentNumber(LocalDate indentDate) {
        Number seq = (Number)
                entityManager.createNativeQuery("""
                        INSERT INTO indent_number_counter (counter_date, last_value)
                        VALUES (?1, 1)
                        ON CONFLICT (counter_date)
                        DO UPDATE SET last_value = indent_number_counter.last_value + 1
                        RETURNING last_value
                        """).setParameter(1, indentDate).getSingleResult();
        return format(indentDate, seq.longValue());
    }

    /** What {@link #nextIndentNumber} would return now for {@code indentDate}. Reads only; reserves nothing. */
    @Transactional(readOnly = true)
    public String previewIndentNumber(LocalDate indentDate) {
        List<?> rows = entityManager
                .createNativeQuery("SELECT last_value FROM indent_number_counter WHERE counter_date = ?1")
                .setParameter(1, indentDate)
                .getResultList();
        long last = rows.isEmpty() ? 0 : ((Number) rows.get(0)).longValue();
        return format(indentDate, last + 1);
    }

    private String format(LocalDate indentDate, long sequence) {
        return String.format(
                "%s%s-%04d", properties.indentNumberPrefix(), indentDate.format(INDENT_DATE_FORMAT), sequence);
    }
}
