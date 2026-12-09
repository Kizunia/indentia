package com.indentia.backend.indent.export;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import com.indentia.backend.indent.dto.IndentDetailResponse;
import com.indentia.backend.indent.dto.IndentLineResponse;

/**
 * Writes the export workbook (docs/plan/contracts/export.md): one sheet {@code Indents}, one row per line, a bold,
 * frozen header with an autofilter. Backed by {@link SXSSFWorkbook}, which keeps only a small window of rows in
 * memory and spills the rest to disk, so the size of the export does not matter.
 *
 * <p>Text cells that start with {@code = + - @}, a tab or a carriage return get a leading apostrophe so Excel never
 * reads them as a formula. Use in a try-with-resources block; {@link #close()} removes the temporary files POI made.
 */
public class IndentWorkbookWriter implements AutoCloseable {

    /** The 20 columns, in order. */
    public static final List<String> HEADERS = List.of(
            "Indent Number",
            "Indent Type",
            "Date",
            "Time",
            "Department (header)",
            "Created By",
            "Remark",
            "Status",
            "Line No.",
            "Item Code",
            "Item Name",
            "Specification",
            "Drawing Number",
            "Department (line)",
            "Purpose",
            "Current Stock",
            "Stock Checked At",
            "Required Quantity",
            "Unit",
            "Required Date");

    public static final String SHEET_NAME = "Indents";

    private static final int WINDOW = 100;

    private final SXSSFWorkbook workbook = new SXSSFWorkbook(WINDOW);
    private final Sheet sheet;
    private final ZoneId zone;
    private final CellStyle dateStyle;
    private final CellStyle timeStyle;
    private final CellStyle dateTimeStyle;
    private final CellStyle quantityStyle;
    private int nextRow = 1;

    public IndentWorkbookWriter(ZoneId zone) {
        this.zone = zone;
        this.sheet = workbook.createSheet(SHEET_NAME);
        CreationHelper helper = workbook.getCreationHelper();

        CellStyle header = workbook.createCellStyle();
        Font bold = workbook.createFont();
        bold.setBold(true);
        header.setFont(bold);
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < HEADERS.size(); i++) {
            var cell = headerRow.createCell(i);
            cell.setCellValue(HEADERS.get(i));
            cell.setCellStyle(header);
        }
        sheet.createFreezePane(0, 1);
        sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, HEADERS.size() - 1));

        dateStyle = style(helper.createDataFormat().getFormat("yyyy-mm-dd"));
        timeStyle = style(helper.createDataFormat().getFormat("hh:mm:ss"));
        dateTimeStyle = style(helper.createDataFormat().getFormat("yyyy-mm-dd hh:mm"));
        quantityStyle = style(helper.createDataFormat().getFormat("#,##0.000"));
    }

    private CellStyle style(short format) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(format);
        return style;
    }

    /** Adds one row per line of {@code indent}. */
    public void add(IndentDetailResponse indent) {
        for (IndentLineResponse line : indent.items()) {
            Row row = sheet.createRow(nextRow++);
            int c = 0;
            text(row, c++, indent.indentNumber());
            text(row, c++, indent.indentType().name());
            date(row, c++, indent.indentDate());
            time(row, c++, indent.indentTime());
            text(row, c++, indent.department().name());
            text(row, c++, indent.createdBy().name());
            text(row, c++, indent.remark());
            text(row, c++, indent.status().name());
            number(row, c++, BigDecimal.valueOf(line.lineNumber()), null);
            text(row, c++, line.itemCode());
            text(row, c++, line.itemName());
            text(row, c++, line.specification());
            text(row, c++, line.drawingNumber());
            text(row, c++, line.department().name());
            text(row, c++, line.purpose());
            number(row, c++, decimal(line.currentStock()), quantityStyle);
            if (line.stockCheckedAt() != null) {
                var cell = row.createCell(c);
                cell.setCellValue(LocalDateTime.ofInstant(line.stockCheckedAt(), zone));
                cell.setCellStyle(dateTimeStyle);
            }
            c++;
            number(row, c++, decimal(line.requiredQuantity()), quantityStyle);
            text(row, c++, line.unit());
            date(row, c++, line.requiredDate());
        }
    }

    /** Number of data rows written so far. */
    public int rows() {
        return nextRow - 1;
    }

    public void writeTo(OutputStream out) throws IOException {
        workbook.write(out);
    }

    @Override
    public void close() throws IOException {
        workbook.close();
        workbook.dispose();
    }

    /** A text value that cannot be read as a formula by Excel; empty stays an empty cell. */
    static String guard(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        char first = value.charAt(0);
        return first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r'
                ? "'" + value
                : value;
    }

    private static BigDecimal decimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    private static void text(Row row, int column, String value) {
        String guarded = guard(value);
        if (guarded != null) {
            row.createCell(column).setCellValue(guarded);
        }
    }

    private void number(Row row, int column, BigDecimal value, CellStyle style) {
        if (value == null) {
            return;
        }
        var cell = row.createCell(column);
        cell.setCellValue(value.doubleValue());
        if (style != null) {
            cell.setCellStyle(style);
        }
    }

    private void date(Row row, int column, LocalDate value) {
        if (value != null) {
            var cell = row.createCell(column);
            cell.setCellValue(value);
            cell.setCellStyle(dateStyle);
        }
    }

    private void time(Row row, int column, LocalTime value) {
        if (value != null) {
            var cell = row.createCell(column);
            cell.setCellValue(value.toSecondOfDay() / 86_400.0);
            cell.setCellStyle(timeStyle);
        }
    }
}
