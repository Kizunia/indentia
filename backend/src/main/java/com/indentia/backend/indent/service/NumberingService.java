package com.indentia.backend.indent.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.config.IndentProperties;

/**
 * Generates concurrency-safe business codes backed by PostgreSQL sequences and counter tables.
 * An indent number is {@code <prefix>YYYYMMDD-####} with a counter per day; the prefix is
 * {@code app.indent.indent-number-prefix} (PROVISIONAL, DEC-010).
 */
@Service
public class CodeGeneratorService {

    private static final DateTimeFormatter INDENT_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    private final EntityManager entityManager;
    private final IndentProperties properties;

    public CodeGeneratorService(EntityManager entityManager, IndentProperties properties) {
        this.entityManager = entityManager;
        this.properties = properties;
    }

    @Transactional
    public String generateItemCode() {
        Number seq = (Number) entityManager
                .createNativeQuery("SELECT nextval('seq_item_code')")
                .getSingleResult();
        return String.format("ITM-%06d", seq.longValue());
    }

    @Transactional
    public String generateIndentNumber(LocalDate indentDate) {
        Number seq = (Number)
                entityManager.createNativeQuery("""
                        INSERT INTO indent_number_counter (counter_date, last_value)
                        VALUES (?1, 1)
                        ON CONFLICT (counter_date)
                        DO UPDATE SET last_value = indent_number_counter.last_value + 1
                        RETURNING last_value
                        """).setParameter(1, indentDate).getSingleResult();
        return String.format(
                "%s%s-%04d", properties.indentNumberPrefix(), indentDate.format(INDENT_DATE_FORMAT), seq.longValue());
    }
}
