package com.indentia.backend.indent.web;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MvcResult;

import com.indentia.backend.common.exception.ErrorCode;
import com.jayway.jsonpath.JsonPath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** POST /api/indents/export, read back with POI (docs/plan/contracts/export.md). */
class IndentExportIntegrationTest extends ApiIntegrationTest {

    static final List<String> HEADERS = List.of(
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

    @Autowired
    JdbcTemplate jdbc;

    private String emp1;
    private String emp2;
    private String purchase;
    private long typeId;
    private long deptId;
    private String unit;
    private String today;
    private List<Long> items;

    private void setUp() throws Exception {
        emp1 = login("amit.patil@ex.com", "Emp1@1234");
        emp2 = login("neha.kulkarni@ex.com", "Emp2@1234");
        purchase = login("soham.kale@ex.com", "Purchase@1234");
        String meta = mvc.perform(get("/api/meta").header("Authorization", bearer(emp1)))
                .andReturn()
                .getResponse()
                .getContentAsString();
        typeId = ((Number) JsonPath.read(meta, "$.indentTypes[0].id")).longValue();
        deptId = ((Number) JsonPath.read(meta, "$.departments[0].id")).longValue();
        unit = JsonPath.read(meta, "$.units[0]");
        today = JsonPath.read(meta, "$.settings.today");
        items = new ArrayList<>(
                jdbc.queryForList("select id from item_master where is_active order by id", Long.class));
    }

    private String createBody(String remark, boolean submit, List<Long> ids) {
        List<String> lines = new ArrayList<>();
        for (long id : ids) {
            lines.add("{\"itemId\":%d,\"requiredQuantity\":\"1234.5\",\"unit\":\"%s\",\"requiredDate\":\"%s\"}"
                    .formatted(id, unit, today));
        }
        return "{\"indentTypeId\":%d,\"departmentId\":%d,\"remark\":\"%s\",\"submit\":%s,\"items\":[%s]}"
                .formatted(typeId, deptId, remark, submit, String.join(",", lines));
    }

    private String create(String token, String remark, boolean submit, List<Long> ids) throws Exception {
        String res = mvc.perform(post("/api/indents")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody(remark, submit, ids)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(res, "$.indentNumber");
    }

    private MvcResult export(String token, String json) throws Exception {
        // MockMvc shares one non-thread-safe response between the request thread and the
        // streaming thread, so very rarely a header write collides (ConcurrentModificationException).
        // A real servlet container does not have this problem. Export only reads, so retrying is safe.
        for (int attempt = 1; ; attempt++) {
            try {
                return exportOnce(token, json);
            } catch (java.util.ConcurrentModificationException e) {
                if (attempt == 3) throw e;
            }
        }
    }

    private MvcResult exportOnce(String token, String json) throws Exception {
        MvcResult started = mvc.perform(post("/api/indents/export")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andReturn();
        if (started.getRequest().isAsyncStarted()) {
            return mvc.perform(asyncDispatch(started)).andReturn();
        }
        return started;
    }

    private static String numbers(String... n) {
        return "{\"indentNumbers\":["
                + String.join(
                        ",",
                        java.util.Arrays.stream(n).map(x -> "\"" + x + "\"").toList()) + "]}";
    }

    private static Sheet sheet(MvcResult r) throws Exception {
        assertThat(r.getResponse().getStatus()).isEqualTo(200);
        return new XSSFWorkbook(new ByteArrayInputStream(r.getResponse().getContentAsByteArray())).getSheet("Indents");
    }

    @Test
    void workbookHasTheContractLayoutAndTypes() throws Exception {
        setUp();
        String number = create(emp1, "a remark", true, items.subList(0, 3));
        MvcResult r = export(emp1, numbers(number));

        assertThat(r.getResponse().getContentType())
                .isEqualTo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        assertThat(r.getResponse().getHeader("Content-Disposition"))
                .matches("attachment; filename=\"?indents-\\d{8}-\\d{4}\\.xlsx\"?");

        XSSFSheet sheet = (XSSFSheet) sheet(r);
        Row header = sheet.getRow(0);
        List<String> names = new ArrayList<>();
        for (Cell c : header) {
            names.add(c.getStringCellValue());
        }
        assertThat(names).isEqualTo(HEADERS);
        assertThat(sheet.getWorkbook()
                        .getFontAt(header.getCell(0).getCellStyle().getFontIndex())
                        .getBold())
                .isTrue();
        assertThat(sheet.getPaneInformation().isFreezePane()).isTrue();
        assertThat(sheet.getPaneInformation().getHorizontalSplitPosition()).isEqualTo((short) 1);
        assertThat(sheet.getPaneInformation().getVerticalSplitPosition()).isEqualTo((short) 0);
        assertThat(sheet.getCTWorksheet().isSetAutoFilter()).isTrue();

        assertThat(sheet.getLastRowNum()).isEqualTo(3); // header + one row per line
        Row row = sheet.getRow(1);
        assertThat(row.getCell(0).getStringCellValue()).isEqualTo(number);
        assertThat(row.getCell(2).getCellType()).isEqualTo(CellType.NUMERIC); // Date
        assertThat(DateUtil.isCellDateFormatted(row.getCell(2))).isTrue();
        assertThat(DateUtil.isCellDateFormatted(row.getCell(3))).isTrue(); // Time
        assertThat(row.getCell(5).getStringCellValue()).isEqualTo("Amit Patil");
        assertThat(row.getCell(7).getStringCellValue()).isEqualTo("Submitted");
        assertThat(row.getCell(8).getCellType()).isEqualTo(CellType.NUMERIC); // Line No.
        assertThat(row.getCell(8).getNumericCellValue()).isEqualTo(1.0);
        assertThat(sheet.getRow(3).getCell(8).getNumericCellValue()).isEqualTo(3.0);
        assertThat(row.getCell(15).getCellType()).isIn(CellType.NUMERIC, CellType.BLANK); // Current Stock
        assertThat(DateUtil.isCellDateFormatted(row.getCell(16))).isTrue(); // Stock Checked At
        assertThat(row.getCell(17).getCellType()).isEqualTo(CellType.NUMERIC); // Required Quantity
        assertThat(row.getCell(17).getNumericCellValue()).isEqualTo(1234.5);
        assertThat(row.getCell(17).getCellStyle().getDataFormatString()).isEqualTo("#,##0.000");
        assertThat(row.getCell(18).getStringCellValue()).isEqualTo(unit);
        assertThat(DateUtil.isCellDateFormatted(row.getCell(19))).isTrue(); // Required Date
    }

    @Test
    void textThatLooksLikeAFormulaIsDefused() throws Exception {
        setUp();
        String number = create(emp1, "=1+1", false, items.subList(0, 1));
        Sheet sheet = sheet(export(emp1, numbers(number)));
        Cell remark = sheet.getRow(1).getCell(6);
        assertThat(remark.getCellType()).isEqualTo(CellType.STRING);
        assertThat(remark.getStringCellValue()).isEqualTo("'=1+1");
    }

    @Test
    void scopeAndSelectionRules() throws Exception {
        setUp();
        String mine = create(emp1, "mine", false, items.subList(0, 2));
        // Another employee cannot export it: it does not exist for them.
        MvcResult hidden = export(emp2, numbers(mine));
        assertThat(hidden.getResponse().getStatus()).isEqualTo(404);
        assertThat((String) JsonPath.read(hidden.getResponse().getContentAsString(), "$.code"))
                .isEqualTo("NOT_FOUND");
        // A number that does not exist.
        assertThat(export(emp1, numbers("NO-SUCH")).getResponse().getStatus()).isEqualTo(404);
        // Purchase sees everything.
        Sheet all = sheet(export(purchase, numbers(mine)));
        assertThat(all.getLastRowNum()).isEqualTo(2);
        // Filtered export: only what the user may see and what the filters match.
        String filtered =
                "{\"mode\":\"filtered\",\"filters\":{\"createdBy\":\"amit.patil@ex.com\",\"status\":\"DRAFT\"}}";
        Sheet mineOnly = sheet(export(emp1, filtered));
        for (int i = 1; i <= mineOnly.getLastRowNum(); i++) {
            assertThat(mineOnly.getRow(i).getCell(5).getStringCellValue()).isEqualTo("Amit Patil");
            assertThat(mineOnly.getRow(i).getCell(7).getStringCellValue()).isEqualTo("Draft");
        }
        // Filtered with no match: an empty workbook (header only), as in the prototype.
        Sheet none = sheet(export(emp2, "{\"mode\":\"filtered\",\"filters\":{\"search\":\"ZZZ-NO-MATCH\"}}"));
        assertThat(none.getLastRowNum()).isEqualTo(0);
    }

    @Test
    void badRequestsAndAuthentication() throws Exception {
        setUp();
        for (String bad : new String[] {
            "{}",
            "{\"indentNumbers\":[]}",
            "{\"mode\":\"filtered\",\"indentNumbers\":[\"X\"]}",
            "{\"mode\":\"everything\"}",
            "{\"indentNumbers\":[\"X\"],\"status\":\"SUBMITTED\"}",
            "{\"mode\":\"filtered\",\"filters\":{\"page\":0}}",
            "not json"
        }) {
            mvc.perform(post("/api/indents/export")
                            .header("Authorization", bearer(emp1))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(bad))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.detail").value(ErrorCode.VALIDATION_FAILED.message()))
                    .andExpect(jsonPath("$.requestId").isNotEmpty());
        }
        mvc.perform(post("/api/indents/export")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        // Not async: the failures above happen before streaming starts.
        mvc.perform(post("/api/indents/export")
                        .header("Authorization", bearer(emp1))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(request().asyncNotStarted());
    }

    @Test
    void aLargeExportCompletesLineByLine() throws Exception {
        setUp();
        List<Long> twentyFive = items.subList(0, Math.min(25, items.size()));
        int perIndent = twentyFive.size();
        List<String> numbers = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            numbers.add(create(emp1, "bulk", true, twentyFive));
        }
        MvcResult r = export(emp1, numbers(numbers.toArray(String[]::new)));
        Sheet sheet = sheet(r);
        assertThat(sheet.getLastRowNum()).isEqualTo(200 * perIndent);
        // Newest first, then line number within an indent.
        assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).isEqualTo(numbers.get(199));
        assertThat(sheet.getRow(1).getCell(8).getNumericCellValue()).isEqualTo(1.0);
        assertThat(sheet.getRow(perIndent).getCell(8).getNumericCellValue()).isEqualTo((double) perIndent);
    }
}
