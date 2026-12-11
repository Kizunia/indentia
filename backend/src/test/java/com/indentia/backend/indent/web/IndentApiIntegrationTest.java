package com.indentia.backend.indent.web;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.indentia.backend.common.exception.ErrorCode;
import com.jayway.jsonpath.JsonPath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Route-level tests of every indent, item, stock and meta endpoint (docs/plan/contracts/api.md). */
class IndentApiIntegrationTest extends ApiIntegrationTest {

    static String emp1;
    static String emp2;
    static String head;
    static String purchase;
    static String admin;

    static long typeId;
    static long productionId;
    static String unit;
    static String today;
    static List<Long> itemIds = new ArrayList<>();

    @BeforeAll
    static void noop() {}

    private void signIn() throws Exception {
        if (emp1 != null) {
            return;
        }
        emp1 = login("amit.patil@ex.com", "Emp1@1234");
        emp2 = login("neha.kulkarni@ex.com", "Emp2@1234");
        head = login("sneha.joshi@ex.com", "Head1@1234");
        purchase = login("soham.kale@ex.com", "Purchase@1234");
        admin = login("rohit.deshmukh@ex.com", "Admin@1234");
        String meta = body(call(HttpMethod.GET, "/api/meta", admin, null).andReturn());
        typeId = ((Number) JsonPath.read(meta, "$.indentTypes[0].id")).longValue();
        List<Number> dep = JsonPath.read(meta, "$.departments[?(@.code=='PRODUCTION')].id");
        productionId = dep.get(0).longValue();
        unit = JsonPath.read(meta, "$.units[0]");
        today = JsonPath.read(meta, "$.settings.today");
        String items = body(call(HttpMethod.GET, "/api/items", admin, null).andReturn());
        List<Number> ids = JsonPath.read(items, "$.items[*].id");
        ids.stream().limit(8).forEach(n -> itemIds.add(n.longValue()));
    }

    // ---- helpers

    private org.springframework.test.web.servlet.ResultActions call(
            HttpMethod method, String path, String token, String json) throws Exception {
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.request(method, path);
        if (token != null) {
            req.header("Authorization", bearer(token));
        }
        if (json != null) {
            req.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(req);
    }

    private static String body(MvcResult r) throws Exception {
        return r.getResponse().getContentAsString();
    }

    private String line(long itemId) {
        return """
                {"itemId":%d,"requiredQuantity":"5","unit":"%s","requiredDate":"%s"}""".formatted(itemId, unit, today);
    }

    private String createBody(boolean submit, long... items) {
        List<String> lines = new ArrayList<>();
        for (long i : items) {
            lines.add(line(i));
        }
        return """
                {"indentTypeId":%d,"departmentId":%d,"remark":"api test","submit":%s,"items":[%s]}""".formatted(typeId, productionId, submit, String.join(",", lines));
    }

    /** Creates an indent as the given user and returns the response JSON. */
    private String create(String token, boolean submit, long... items) throws Exception {
        return body(call(HttpMethod.POST, "/api/indents", token, createBody(submit, items))
                .andExpect(status().isCreated())
                .andReturn());
    }

    private void problem(org.springframework.test.web.servlet.ResultActions r, int status, ErrorCode code)
            throws Exception {
        r.andExpect(status().is(status))
                .andExpect(jsonPath("$.code").value(code.name()))
                .andExpect(jsonPath("$.detail").value(code.message()))
                .andExpect(jsonPath("$.requestId").isNotEmpty())
                .andExpect(jsonPath("$.exception").doesNotExist())
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    // ---- 401: every endpoint needs a token

    @Test
    void everyEndpointRequiresAToken() throws Exception {
        signIn();
        String[][] routes = {
            {"GET", "/api/meta"},
            {"GET", "/api/indents"},
            {"GET", "/api/indents/creators"},
            {"GET", "/api/indents/next-number"},
            {"POST", "/api/indents"},
            {"GET", "/api/indents/IND-X"},
            {"PATCH", "/api/indents/IND-X"},
            {"POST", "/api/indents/IND-X/items"},
            {"PATCH", "/api/indents/IND-X/items/1"},
            {"DELETE", "/api/indents/IND-X/items/1?version=v"},
            {"POST", "/api/indents/IND-X/submit"},
            {"DELETE", "/api/indents/IND-X?version=v"},
            {"GET", "/api/items"},
            {"GET", "/api/stock?itemIds=1"},
            {"POST", "/api/indents/export"},
        };
        for (String[] route : routes) {
            problem(call(HttpMethod.valueOf(route[0]), route[1], null, "{}"), 401, ErrorCode.UNAUTHENTICATED);
        }
    }

    // ---- meta, items, stock

    @Test
    void metaItemsAndStock() throws Exception {
        signIn();
        call(HttpMethod.GET, "/api/meta", emp1, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departments").isNotEmpty())
                .andExpect(jsonPath("$.indentTypes").isNotEmpty())
                .andExpect(jsonPath("$.units").isNotEmpty())
                .andExpect(jsonPath("$.statuses.length()").value(2))
                .andExpect(jsonPath("$.settings.appTimezone").isNotEmpty())
                .andExpect(jsonPath("$.settings.today").isNotEmpty());

        call(HttpMethod.GET, "/api/items?q=bolt&field=name", emp1, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.hasMore").isBoolean());
        call(HttpMethod.GET, "/api/items?field=CODE", emp1, null).andExpect(status().isOk());
        call(HttpMethod.GET, "/api/items?q=x&field=colour", emp1, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.field").exists());
        // Purchase cannot create or edit, so it has no use for the picker.
        problem(call(HttpMethod.GET, "/api/items", purchase, null), 403, ErrorCode.FORBIDDEN);
        problem(call(HttpMethod.GET, "/api/stock?itemIds=1", purchase, null), 403, ErrorCode.FORBIDDEN);

        String ids = itemIds.get(0) + "," + itemIds.get(1);
        call(HttpMethod.GET, "/api/stock?itemIds=" + ids, emp1, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock.length()").value(2))
                .andExpect(jsonPath("$.stock[0].itemId").value(itemIds.get(0)));
        call(HttpMethod.GET, "/api/stock", emp1, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        call(HttpMethod.GET, "/api/stock?itemIds=abc", emp1, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    // ---- create and read

    @Test
    void createReturns201WithLocationAndTheServerOwnedFields() throws Exception {
        signIn();
        MvcResult res = call(HttpMethod.POST, "/api/indents", emp1, createBody(false, itemIds.get(0)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/indents/")))
                .andExpect(jsonPath("$.status.code").value("DRAFT"))
                .andExpect(jsonPath("$.createdBy.id").value("amit.patil@ex.com"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].lineNumber").value(1))
                .andExpect(jsonPath("$.permissions.canEdit").value(true))
                .andReturn();
        String number = JsonPath.read(body(res), "$.indentNumber");
        assertThat(res.getResponse().getHeader("Location")).isEqualTo("/api/indents/" + number);
        call(HttpMethod.GET, "/api/indents/" + number, emp1, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.indentNumber").value(number));

        String submitted = create(emp1, true, itemIds.get(1));
        assertThat((String) JsonPath.read(submitted, "$.status.code")).isEqualTo("SUBMITTED");
    }

    @Test
    void createRejectsBadBodiesAndForbiddenRoles() throws Exception {
        signIn();
        problem(
                call(HttpMethod.POST, "/api/indents", purchase, createBody(false, itemIds.get(0))),
                403,
                ErrorCode.FORBIDDEN);
        // INDENT_EMPTY: no lines.
        call(
                        HttpMethod.POST,
                        "/api/indents",
                        emp1,
                        "{\"indentTypeId\":%d,\"departmentId\":%d,\"items\":[]}".formatted(typeId, productionId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INDENT_EMPTY"))
                .andExpect(jsonPath("$.detail").value(ErrorCode.INDENT_EMPTY.message()));
        // Invalid body: missing type, bad quantity.
        call(
                        HttpMethod.POST,
                        "/api/indents",
                        emp1,
                        "{\"departmentId\":%d,\"items\":[{\"itemId\":%d,\"requiredQuantity\":\"abc\",\"unit\":\"%s\",\"requiredDate\":\"%s\"}]}"
                                .formatted(productionId, itemIds.get(0), unit, today))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.indentTypeId").exists())
                .andExpect(jsonPath("$.fieldErrors['items.0.requiredQuantity']").exists());
        // Unknown fields: the client cannot set the status, the author or the number.
        for (String field : new String[] {"status", "createdBy", "indentNumber"}) {
            String forged = createBody(false, itemIds.get(0)).replaceFirst("\\{", "{\"" + field + "\":\"x\",");
            problem(call(HttpMethod.POST, "/api/indents", emp1, forged), 400, ErrorCode.VALIDATION_FAILED);
        }
        problem(call(HttpMethod.POST, "/api/indents", emp1, "not json"), 400, ErrorCode.VALIDATION_FAILED);
        // DUPLICATE_ITEM inside one request (the duplicate rule is on by default).
        problem(
                call(HttpMethod.POST, "/api/indents", emp1, createBody(false, itemIds.get(0), itemIds.get(0))),
                409,
                ErrorCode.DUPLICATE_ITEM);
    }

    @Test
    void readsAreScoped() throws Exception {
        signIn();
        String number = JsonPath.read(create(emp1, false, itemIds.get(2)), "$.indentNumber");
        // Another employee: outside the own scope, so it does not exist for them.
        problem(call(HttpMethod.GET, "/api/indents/" + number, emp2, null), 404, ErrorCode.NOT_FOUND);
        problem(
                call(HttpMethod.PATCH, "/api/indents/" + number, emp2, "{\"version\":\"v\",\"remark\":\"x\"}"),
                404,
                ErrorCode.NOT_FOUND);
        problem(call(HttpMethod.GET, "/api/indents/NO-SUCH-NUMBER", emp1, null), 404, ErrorCode.NOT_FOUND);
        // The department head and Purchase can read it; Purchase cannot change it.
        call(HttpMethod.GET, "/api/indents/" + number, head, null).andExpect(status().isOk());
        call(HttpMethod.GET, "/api/indents/" + number, purchase, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.permissions.canEdit").value(false));
        // The list and the creators are scoped the same way.
        call(HttpMethod.GET, "/api/indents?search=" + number, emp2, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
        call(HttpMethod.GET, "/api/indents?search=" + number, emp1, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].indentNumber").value(number))
                .andExpect(jsonPath("$.pageSize").value(10));
        call(HttpMethod.GET, "/api/indents/creators", emp2, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creators[?(@.id=='amit.patil@ex.com')]").isEmpty());
        call(HttpMethod.GET, "/api/indents/creators", admin, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creators[?(@.id=='amit.patil@ex.com')]").isNotEmpty());
        call(HttpMethod.GET, "/api/indents/next-number", emp1, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expectedNumber").isNotEmpty())
                .andExpect(jsonPath("$.indentDate").value(today));
    }

    @Test
    void listFiltersAndRejectsBadParameters() throws Exception {
        signIn();
        create(emp1, true, itemIds.get(3));
        call(
                        HttpMethod.GET,
                        "/api/indents?status=SUBMITTED&createdBy=amit.patil@ex.com&dateFrom=" + today + "&dateTo="
                                + today + "&departmentId=" + productionId + "&indentTypeId=" + typeId + "&page=1",
                        emp1,
                        null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].status.code").value("SUBMITTED"));
        problem(call(HttpMethod.GET, "/api/indents?page=0", emp1, null), 400, ErrorCode.VALIDATION_FAILED);
        call(HttpMethod.GET, "/api/indents?size=20", emp1, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageSize").value(20));
        problem(call(HttpMethod.GET, "/api/indents?size=25", emp1, null), 400, ErrorCode.VALIDATION_FAILED);
        problem(call(HttpMethod.GET, "/api/indents?size=abc", emp1, null), 400, ErrorCode.VALIDATION_FAILED);
        problem(call(HttpMethod.GET, "/api/indents?status=BOGUS", emp1, null), 400, ErrorCode.VALIDATION_FAILED);
        problem(call(HttpMethod.GET, "/api/indents?date=notadate", emp1, null), 400, ErrorCode.VALIDATION_FAILED);
    }

    // ---- edits

    @Test
    void draftEditFlow() throws Exception {
        signIn();
        String created = create(emp1, false, itemIds.get(4));
        String number = JsonPath.read(created, "$.indentNumber");
        String v1 = JsonPath.read(created, "$.version");
        String base = "/api/indents/" + number;

        // remark
        String r = body(call(HttpMethod.PATCH, base, emp1, "{\"version\":\"%s\",\"remark\":\"changed\"}".formatted(v1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.remark").value("changed"))
                .andReturn());
        String v2 = JsonPath.read(r, "$.version");
        assertThat(v2).isNotEqualTo(v1);
        // a stale version is a conflict
        problem(
                call(HttpMethod.PATCH, base, emp1, "{\"version\":\"%s\",\"remark\":\"late\"}".formatted(v1)),
                409,
                ErrorCode.VERSION_CONFLICT);
        // unknown and invalid fields
        problem(
                call(HttpMethod.PATCH, base, emp1, "{\"version\":\"%s\",\"status\":\"SUBMITTED\"}".formatted(v2)),
                400,
                ErrorCode.VALIDATION_FAILED);
        call(HttpMethod.PATCH, base, emp1, "{\"remark\":\"x\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.version").exists());

        // add a line, then add the same item again
        String added = body(call(
                        HttpMethod.POST,
                        base + "/items",
                        emp1,
                        "{\"version\":\"%s\",\"line\":%s}".formatted(v2, line(itemIds.get(5))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andReturn());
        String v3 = JsonPath.read(added, "$.version");
        problem(
                call(
                        HttpMethod.POST,
                        base + "/items",
                        emp1,
                        "{\"version\":\"%s\",\"line\":%s}".formatted(v3, line(itemIds.get(5)))),
                409,
                ErrorCode.DUPLICATE_ITEM);
        call(HttpMethod.POST, base + "/items", emp1, "{\"version\":\"%s\"}".formatted(v3))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.line").exists());

        // change a line
        long lineId = ((Number) JsonPath.read(added, "$.items[1].id")).longValue();
        String upd = body(call(
                        HttpMethod.PATCH,
                        base + "/items/" + lineId,
                        emp1,
                        "{\"version\":\"%s\",\"requiredQuantity\":\"7.5\",\"purpose\":\"spares\"}".formatted(v3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[1].requiredQuantity").value("7.500"))
                .andExpect(jsonPath("$.items[1].purpose").value("spares"))
                .andReturn());
        String v4 = JsonPath.read(upd, "$.version");
        call(HttpMethod.PATCH, base + "/items/" + lineId, emp1, "{\"version\":\"%s\"}".formatted(v4))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        problem(
                call(
                        HttpMethod.PATCH,
                        base + "/items/" + lineId,
                        emp1,
                        "{\"version\":\"%s\",\"itemId\":1}".formatted(v4)),
                400,
                ErrorCode.VALIDATION_FAILED);
        problem(
                call(
                        HttpMethod.PATCH,
                        base + "/items/999999999",
                        emp1,
                        "{\"version\":\"%s\",\"purpose\":\"x\"}".formatted(v4)),
                404,
                ErrorCode.NOT_FOUND);

        // delete a line; the last one cannot be removed
        problem(
                call(HttpMethod.DELETE, base + "/items/" + lineId + "?version=" + v3, emp1, null),
                409,
                ErrorCode.VERSION_CONFLICT);
        String del = body(call(HttpMethod.DELETE, base + "/items/" + lineId + "?version=" + v4, emp1, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andReturn());
        String v5 = JsonPath.read(del, "$.version");
        long lastLine = ((Number) JsonPath.read(del, "$.items[0].id")).longValue();
        call(HttpMethod.DELETE, base + "/items/" + lastLine + "?version=" + v5, emp1, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INDENT_EMPTY"));
        call(HttpMethod.DELETE, base + "/items/" + lastLine, emp1, null).andExpect(status().isBadRequest());

        // roles that may not edit
        problem(
                call(HttpMethod.PATCH, base, purchase, "{\"version\":\"%s\",\"remark\":\"x\"}".formatted(v5)),
                403,
                ErrorCode.FORBIDDEN);
        problem(
                call(
                        HttpMethod.POST,
                        base + "/items",
                        purchase,
                        "{\"version\":\"%s\",\"line\":%s}".formatted(v5, line(itemIds.get(6)))),
                403,
                ErrorCode.FORBIDDEN);
        problem(
                call(
                        HttpMethod.PATCH,
                        base + "/items/" + lastLine,
                        purchase,
                        "{\"version\":\"%s\",\"purpose\":\"x\"}".formatted(v5)),
                403,
                ErrorCode.FORBIDDEN);
        problem(
                call(HttpMethod.DELETE, base + "/items/" + lastLine + "?version=" + v5, purchase, null),
                403,
                ErrorCode.FORBIDDEN);
        problem(
                call(HttpMethod.POST, base + "/submit", purchase, "{\"version\":\"%s\"}".formatted(v5)),
                403,
                ErrorCode.FORBIDDEN);
        problem(call(HttpMethod.DELETE, base + "?version=" + v5, purchase, null), 403, ErrorCode.FORBIDDEN);

        // submit: stale version, bad body, then success
        problem(
                call(HttpMethod.POST, base + "/submit", emp1, "{\"version\":\"%s\"}".formatted(v1)),
                409,
                ErrorCode.VERSION_CONFLICT);
        problem(
                call(HttpMethod.POST, base + "/submit", emp1, "{\"version\":\"%s\",\"status\":\"X\"}".formatted(v5)),
                400,
                ErrorCode.VALIDATION_FAILED);
        call(HttpMethod.POST, base + "/submit", emp1, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        String sub = body(call(HttpMethod.POST, base + "/submit", emp1, "{\"version\":\"%s\"}".formatted(v5))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.code").value("SUBMITTED"))
                .andExpect(jsonPath("$.submittedAt").isNotEmpty())
                .andExpect(jsonPath("$.permissions.canEdit").value(false))
                .andReturn());
        String v6 = JsonPath.read(sub, "$.version");

        // a Submitted indent is no longer editable
        problem(
                call(HttpMethod.PATCH, base, emp1, "{\"version\":\"%s\",\"remark\":\"x\"}".formatted(v6)),
                409,
                ErrorCode.NOT_EDITABLE);
        problem(
                call(
                        HttpMethod.POST,
                        base + "/items",
                        emp1,
                        "{\"version\":\"%s\",\"line\":%s}".formatted(v6, line(itemIds.get(6)))),
                409,
                ErrorCode.NOT_EDITABLE);
        problem(
                call(
                        HttpMethod.PATCH,
                        base + "/items/" + lastLine,
                        emp1,
                        "{\"version\":\"%s\",\"purpose\":\"x\"}".formatted(v6)),
                409,
                ErrorCode.NOT_EDITABLE);
        problem(
                call(HttpMethod.DELETE, base + "/items/" + lastLine + "?version=" + v6, emp1, null),
                409,
                ErrorCode.NOT_EDITABLE);
        problem(
                call(HttpMethod.POST, base + "/submit", emp1, "{\"version\":\"%s\"}".formatted(v6)),
                409,
                ErrorCode.NOT_EDITABLE);
        problem(call(HttpMethod.DELETE, base + "?version=" + v6, emp1, null), 409, ErrorCode.NOT_EDITABLE);
    }

    @Test
    void deleteDraftReturns204AndThenItIsGone() throws Exception {
        signIn();
        String created = create(emp1, false, itemIds.get(7));
        String number = JsonPath.read(created, "$.indentNumber");
        String version = JsonPath.read(created, "$.version");
        problem(
                call(HttpMethod.DELETE, "/api/indents/" + number + "?version=" + version, emp2, null),
                404,
                ErrorCode.NOT_FOUND);
        call(HttpMethod.DELETE, "/api/indents/" + number, emp1, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        call(HttpMethod.DELETE, "/api/indents/" + number + "?version=" + version, emp1, null)
                .andExpect(status().isNoContent());
        problem(call(HttpMethod.GET, "/api/indents/" + number, emp1, null), 404, ErrorCode.NOT_FOUND);
    }

    @Test
    void anUnknownRouteStaysAProblem() throws Exception {
        signIn();
        problem(call(HttpMethod.GET, "/api/indents/IND-1/unknown", emp1, null), 404, ErrorCode.NOT_FOUND);
    }
}
