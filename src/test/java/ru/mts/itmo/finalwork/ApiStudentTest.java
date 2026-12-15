package ru.mts.itmo.finalwork;
import java.util.UUID;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("assignment")
class ApiStudentTest {
    @Test @Tag("api") @DisplayName("API01: POST /api/orders от alice: статус 201, поля владельца/суммы/состояния и чтение созданного ID.")
    void API01_createOrderOverHttp() throws Exception {
        try (var t = new TestSupport()) {
            var created = t.request("POST", "/api/orders", "alice", """
                    {"title":" Книга ","quantity":3}
                    """);
            assertEquals(201, created.statusCode());
            var order = App.JSON.readTree(created.body());
            assertEquals("alice", order.required("owner").textValue());
            assertEquals("Книга", order.required("title").textValue());
            assertEquals(3, order.required("quantity").intValue());
            assertEquals(2700, order.required("totalRub").intValue());
            assertEquals("NEW", order.required("status").textValue());
            var id = UUID.fromString(order.required("id").textValue());
            var read = t.request("GET", "/api/orders/" + id, "alice", null);
            assertEquals(200, read.statusCode());
            assertEquals(order, App.JSON.readTree(read.body()));
        }
    }

    @Test @Tag("api") @DisplayName("API02: POST с количеством 6: статус 400, code VALIDATION, новая запись не появилась.")
    void API02_invalidQuantityIsRejected() throws Exception {
        try (var t = new TestSupport()) {
            var result = t.request("POST", "/api/orders", "alice", """
                    {"title":"Книга","quantity":6}
                    """);
            assertEquals(400, result.statusCode());
            assertEquals("VALIDATION", App.JSON.readTree(result.body()).required("code").textValue());
            var list = t.request("GET", "/api/orders", "alice", null);
            assertEquals(200, list.statusCode());
            assertEquals(App.JSON.createArrayNode(), App.JSON.readTree(list.body()));
        }
    }

    @Test @Tag("api") @DisplayName("API03: Создайте заказ alice, прочитайте его от bob: 403, FORBIDDEN, ответ не содержит название заказа.")
    @Tag("smoke")
    void API03_anotherUserCannotRead() throws Exception {
        try (var t = new TestSupport()) {
            var created = t.request("POST", "/api/orders", "alice", """
                    {"title":" Книга ","quantity":3}
                    """);
            assertEquals(201, created.statusCode());
            var order = App.JSON.readTree(created.body());
            var read = t.request("GET", "/api/orders/" + order.required("id").textValue(), "bob", null);
            assertEquals(403, read.statusCode());
            var error = App.JSON.readTree(read.body());
            assertEquals("FORBIDDEN", error.required("code").textValue());
            assertTrue(error.required("message").isTextual());
            assertEquals(2, error.size());
            assertFalse(read.body().contains("Книга"));
        }
    }

}
